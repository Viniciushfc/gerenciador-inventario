import type { ErroDeRequisicao } from './erros';
import type { ConfiguracaoDaRequisicao, RespostaHttp } from './tipos';

export type InterceptadorDeRequisicao =
    (configuracao: ConfiguracaoDaRequisicao) => ConfiguracaoDaRequisicao | Promise<ConfiguracaoDaRequisicao>;

export type InterceptadorDeResposta =
    (resposta: RespostaHttp<unknown>) => RespostaHttp<unknown> | Promise<RespostaHttp<unknown>>;

export type InterceptadorDeErro =
    (erro: ErroDeRequisicao) => ErroDeRequisicao | Promise<ErroDeRequisicao>;

export type Cancelamento = () => void;

class Cadeia<T> {
  private readonly registrados: T[] = [];

  usar(interceptador: T): Cancelamento {
    this.registrados.push(interceptador);

    return () => {
      const posicao = this.registrados.indexOf(interceptador);

      if (posicao >= 0) {
        this.registrados.splice(posicao, 1);
      }
    };
  }

  get todos(): readonly T[] {
    return this.registrados;
  }
}

export class Interceptadores {
  readonly aoEnviar = new Cadeia<InterceptadorDeRequisicao>();
  readonly aoReceber = new Cadeia<InterceptadorDeResposta>();
  readonly aoFalhar = new Cadeia<InterceptadorDeErro>();
}
