export type MetodoHttp = 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE';

export type ValorDeParametro = string | number | boolean | Date | null | undefined;

export type ParametrosDeConsulta = Record<string, ValorDeParametro | ValorDeParametro[]>;

export interface OpcoesDeCacheDoNext {
  revalidate?: number | false;
  tags?: string[];
}

export interface OpcoesDaChamada {
  parametros?: ParametrosDeConsulta;
  cabecalhos?: Record<string, string>;
  tempoLimiteEmMs?: number;
  tentativas?: number;
  sinal?: AbortSignal;
  cache?: RequestCache;
  next?: OpcoesDeCacheDoNext;
}

export interface ConfiguracaoDaRequisicao extends OpcoesDaChamada {
  caminho: string;
  metodo: MetodoHttp;
  corpo?: unknown;
}

export interface RespostaHttp<T> {
  dados: T;
  status: number;
  cabecalhos: Headers;
}

export type ImplementacaoDeFetch = typeof fetch;

export interface OpcoesDoClienteHttp {
  baseUrl: string;
  cabecalhosPadrao?: Record<string, string>;
  tempoLimiteEmMs?: number;
  tentativas?: number;
  fetch?: ImplementacaoDeFetch;
}
