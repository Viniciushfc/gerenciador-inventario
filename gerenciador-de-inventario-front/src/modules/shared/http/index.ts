export { api } from './api';
export { ClienteHttp, criarClienteHttp } from './ClienteHttp';
export {
  ehCancelamento,
  ehErroDaApi,
  ehErroHttp,
  ErroDeCancelamento,
  ErroDeRede,
  ErroDeRequisicao,
  ErroDeTempoEsgotado,
  ErroHttp,
  mensagemDoErro,
  type ContextoDaRequisicao,
  type ErroDaApi,
} from './erros';
export {
  Interceptadores,
  type Cancelamento,
  type InterceptadorDeErro,
  type InterceptadorDeRequisicao,
  type InterceptadorDeResposta,
} from './interceptadores';
export { normalizarPagina, parametrosDePaginacao } from './paginacao';
export type {
  ConfiguracaoDaRequisicao,
  MetodoHttp,
  OpcoesDaChamada,
  OpcoesDoClienteHttp,
  ParametrosDeConsulta,
  RespostaHttp,
} from './tipos';
