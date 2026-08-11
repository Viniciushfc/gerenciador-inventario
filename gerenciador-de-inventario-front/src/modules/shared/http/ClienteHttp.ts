import { lerCorpo, serializarCorpo } from './corpo';
import {
  ErroDeCancelamento,
  ErroDeRede,
  ErroDeRequisicao,
  ErroDeTempoEsgotado,
  ErroHttp,
  type ContextoDaRequisicao,
} from './erros';
import { Interceptadores } from './interceptadores';
import { montarQueryString } from './querystring';
import type {
  ConfiguracaoDaRequisicao,
  ImplementacaoDeFetch,
  MetodoHttp,
  OpcoesDaChamada,
  OpcoesDeCacheDoNext,
  OpcoesDoClienteHttp,
  RespostaHttp,
} from './tipos';

const TEMPO_LIMITE_PADRAO_EM_MS = 15_000;
const TENTATIVAS_PADRAO = 2;
const ATRASO_BASE_EM_MS = 300;

const TEMPO_ESGOTADO = Symbol('tempoEsgotado');

type IniciarRequisicao = RequestInit & { next?: OpcoesDeCacheDoNext };

export class ClienteHttp {
  readonly interceptadores = new Interceptadores();

  private readonly baseUrl: string;
  private readonly cabecalhosPadrao: Record<string, string>;
  private readonly tempoLimiteEmMs: number;
  private readonly tentativas: number;
  private readonly executarFetch: ImplementacaoDeFetch;

  constructor(opcoes: OpcoesDoClienteHttp) {
    this.baseUrl = opcoes.baseUrl.replace(/\/+$/, '');
    this.cabecalhosPadrao = opcoes.cabecalhosPadrao ?? {};
    this.tempoLimiteEmMs = opcoes.tempoLimiteEmMs ?? TEMPO_LIMITE_PADRAO_EM_MS;
    this.tentativas = opcoes.tentativas ?? TENTATIVAS_PADRAO;
    this.executarFetch = opcoes.fetch ?? ((entrada, inicio) => fetch(entrada, inicio));
  }

  async get<T>(caminho: string, opcoes?: OpcoesDaChamada): Promise<T> {
    return this.dadosDe<T>({ ...opcoes, caminho, metodo: 'GET' });
  }

  async post<T>(caminho: string, corpo?: unknown, opcoes?: OpcoesDaChamada): Promise<T> {
    return this.dadosDe<T>({ ...opcoes, caminho, metodo: 'POST', corpo });
  }

  async put<T>(caminho: string, corpo?: unknown, opcoes?: OpcoesDaChamada): Promise<T> {
    return this.dadosDe<T>({ ...opcoes, caminho, metodo: 'PUT', corpo });
  }

  async patch<T>(caminho: string, corpo?: unknown, opcoes?: OpcoesDaChamada): Promise<T> {
    return this.dadosDe<T>({ ...opcoes, caminho, metodo: 'PATCH', corpo });
  }

  async delete<T = void>(caminho: string, opcoes?: OpcoesDaChamada): Promise<T> {
    return this.dadosDe<T>({ ...opcoes, caminho, metodo: 'DELETE' });
  }

  async requisitar<T>(configuracao: ConfiguracaoDaRequisicao): Promise<RespostaHttp<T>> {
    const preparada = await this.prepararRequisicao(configuracao);
    const url = this.montarUrl(preparada);
    const tentativas = preparada.tentativas ?? this.tentativasPara(preparada.metodo);

    let ultimoErro: ErroDeRequisicao | undefined;

    for (let tentativa = 1; tentativa <= tentativas; tentativa++) {
      try {
        return (await this.aplicarInterceptadoresDeResposta(
            await this.enviar<T>(preparada, url))) as RespostaHttp<T>;
      } catch (erro) {
        ultimoErro = erro as ErroDeRequisicao;

        if (tentativa === tentativas || !vaiAdiantarTentarDeNovo(ultimoErro)) {
          break;
        }

        await esperar(ATRASO_BASE_EM_MS * 2 ** (tentativa - 1));
      }
    }

    throw await this.aplicarInterceptadoresDeErro(ultimoErro!);
  }

  private async dadosDe<T>(configuracao: ConfiguracaoDaRequisicao): Promise<T> {
    const resposta = await this.requisitar<T>(configuracao);

    return resposta.dados;
  }

  private tentativasPara(metodo: MetodoHttp): number {
    return metodo === 'GET' ? this.tentativas : 1;
  }

  private async enviar<T>(configuracao: ConfiguracaoDaRequisicao, url: string): Promise<RespostaHttp<T>> {
    const contexto: ContextoDaRequisicao = { metodo: configuracao.metodo, url };
    const tempoLimiteEmMs = configuracao.tempoLimiteEmMs ?? this.tempoLimiteEmMs;
    const abortador = new AbortController();
    const relogio = setTimeout(() => abortador.abort(TEMPO_ESGOTADO), tempoLimiteEmMs);
    const desligarSinalExterno = repassarCancelamento(configuracao.sinal, abortador);
    const { corpo, contentType } = serializarCorpo(configuracao.corpo);

    const inicio: IniciarRequisicao = {
      method: configuracao.metodo,
      headers: this.montarCabecalhos(configuracao, contentType),
      body: corpo,
      signal: abortador.signal,
      cache: configuracao.cache,
      next: configuracao.next,
    };

    let resposta: Response;

    try {
      resposta = await this.executarFetch(url, inicio);
    } catch (causa) {
      throw traduzirFalhaDeTransporte(causa, contexto, abortador, tempoLimiteEmMs);
    } finally {
      clearTimeout(relogio);
      desligarSinalExterno();
    }

    const dados = await lerCorpo(resposta);

    if (!resposta.ok) {
      throw new ErroHttp(resposta.status, dados, contexto);
    }

    return { dados: dados as T, status: resposta.status, cabecalhos: resposta.headers };
  }

  private montarUrl(configuracao: ConfiguracaoDaRequisicao): string {
    const caminho = configuracao.caminho.startsWith('/')
        ? configuracao.caminho
        : `/${configuracao.caminho}`;

    return `${this.baseUrl}${caminho}${montarQueryString(configuracao.parametros)}`;
  }

  private montarCabecalhos(
      configuracao: ConfiguracaoDaRequisicao,
      contentType: string | undefined): Headers {
    const cabecalhos = new Headers({ Accept: 'application/json', ...this.cabecalhosPadrao });

    if (contentType) {
      cabecalhos.set('Content-Type', contentType);
    }

    for (const [chave, valor] of Object.entries(configuracao.cabecalhos ?? {})) {
      cabecalhos.set(chave, valor);
    }

    return cabecalhos;
  }

  private async prepararRequisicao(
      configuracao: ConfiguracaoDaRequisicao): Promise<ConfiguracaoDaRequisicao> {
    let preparada = configuracao;

    for (const interceptador of this.interceptadores.aoEnviar.todos) {
      preparada = await interceptador(preparada);
    }

    return preparada;
  }

  private async aplicarInterceptadoresDeResposta(
      resposta: RespostaHttp<unknown>): Promise<RespostaHttp<unknown>> {
    let processada = resposta;

    for (const interceptador of this.interceptadores.aoReceber.todos) {
      processada = await interceptador(processada);
    }

    return processada;
  }

  private async aplicarInterceptadoresDeErro(erro: ErroDeRequisicao): Promise<ErroDeRequisicao> {
    let processado = erro;

    for (const interceptador of this.interceptadores.aoFalhar.todos) {
      processado = await interceptador(processado);
    }

    return processado;
  }
}

export function criarClienteHttp(opcoes: OpcoesDoClienteHttp): ClienteHttp {
  return new ClienteHttp(opcoes);
}

function vaiAdiantarTentarDeNovo(erro: ErroDeRequisicao): boolean {
  if (erro instanceof ErroDeCancelamento) {
    return false;
  }

  if (erro instanceof ErroHttp) {
    return erro.falhaDoServidor || erro.status === 429;
  }

  return erro instanceof ErroDeRede || erro instanceof ErroDeTempoEsgotado;
}

function traduzirFalhaDeTransporte(
    causa: unknown,
    contexto: ContextoDaRequisicao,
    abortador: AbortController,
    tempoLimiteEmMs: number): ErroDeRequisicao {
  if (abortador.signal.aborted) {
    return abortador.signal.reason === TEMPO_ESGOTADO
        ? new ErroDeTempoEsgotado(tempoLimiteEmMs, contexto)
        : new ErroDeCancelamento(contexto, causa);
  }

  return new ErroDeRede(contexto, causa);
}

function repassarCancelamento(sinal: AbortSignal | undefined, abortador: AbortController): () => void {
  if (!sinal) {
    return () => {};
  }

  if (sinal.aborted) {
    abortador.abort(sinal.reason);

    return () => {};
  }

  const repassar = () => abortador.abort(sinal.reason);

  sinal.addEventListener('abort', repassar, { once: true });

  return () => sinal.removeEventListener('abort', repassar);
}

function esperar(milissegundos: number): Promise<void> {
  return new Promise((resolver) => setTimeout(resolver, milissegundos));
}
