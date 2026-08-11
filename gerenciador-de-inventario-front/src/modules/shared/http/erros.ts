import type { MetodoHttp } from './tipos';

export interface ErroDaApi {
  timestamp: string;
  status: number;
  erro: string;
  detalhe: string;
  caminho: string;
}

export interface ContextoDaRequisicao {
  metodo: MetodoHttp;
  url: string;
}

export abstract class ErroDeRequisicao extends Error {
  readonly contexto: ContextoDaRequisicao;

  protected constructor(mensagem: string, contexto: ContextoDaRequisicao, causa?: unknown) {
    super(mensagem, { cause: causa });
    this.contexto = contexto;
  }
}

export class ErroHttp extends ErroDeRequisicao {
  readonly status: number;
  readonly corpo: unknown;
  readonly erroDaApi?: ErroDaApi;

  constructor(status: number, corpo: unknown, contexto: ContextoDaRequisicao) {
    const erroDaApi = ehErroDaApi(corpo) ? corpo : undefined;

    super(erroDaApi?.detalhe ?? `${contexto.metodo} ${contexto.url} respondeu ${status}`, contexto);
    this.name = 'ErroHttp';
    this.status = status;
    this.corpo = corpo;
    this.erroDaApi = erroDaApi;
  }

  get naoEncontrado(): boolean {
    return this.status === 404;
  }

  get requisicaoInvalida(): boolean {
    return this.status === 400;
  }

  get regraDeNegocioViolada(): boolean {
    return this.status === 422;
  }

  get falhaDoServidor(): boolean {
    return this.status >= 500;
  }
}

export class ErroDeRede extends ErroDeRequisicao {
  constructor(contexto: ContextoDaRequisicao, causa?: unknown) {
    super(`Nao foi possivel falar com o servidor (${contexto.metodo} ${contexto.url}).`, contexto, causa);
    this.name = 'ErroDeRede';
  }
}

export class ErroDeTempoEsgotado extends ErroDeRequisicao {
  readonly tempoLimiteEmMs: number;

  constructor(tempoLimiteEmMs: number, contexto: ContextoDaRequisicao) {
    super(`A requisicao passou de ${tempoLimiteEmMs}ms (${contexto.metodo} ${contexto.url}).`, contexto);
    this.name = 'ErroDeTempoEsgotado';
    this.tempoLimiteEmMs = tempoLimiteEmMs;
  }
}

export class ErroDeCancelamento extends ErroDeRequisicao {
  constructor(contexto: ContextoDaRequisicao, causa?: unknown) {
    super(`Requisicao cancelada (${contexto.metodo} ${contexto.url}).`, contexto, causa);
    this.name = 'ErroDeCancelamento';
  }
}

export function ehErroDaApi(corpo: unknown): corpo is ErroDaApi {
  if (typeof corpo !== 'object' || corpo === null) {
    return false;
  }

  const candidato = corpo as Partial<ErroDaApi>;

  return typeof candidato.status === 'number'
      && typeof candidato.erro === 'string'
      && typeof candidato.detalhe === 'string';
}

export function ehErroHttp(erro: unknown): erro is ErroHttp {
  return erro instanceof ErroHttp;
}

export function ehCancelamento(erro: unknown): erro is ErroDeCancelamento {
  return erro instanceof ErroDeCancelamento;
}

export function mensagemDoErro(erro: unknown): string {
  if (erro instanceof ErroDeRequisicao) {
    return erro.message;
  }

  return erro instanceof Error ? erro.message : 'Erro inesperado.';
}
