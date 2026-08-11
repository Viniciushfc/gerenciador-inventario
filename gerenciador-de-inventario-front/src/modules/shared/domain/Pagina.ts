export interface Pagina<T> {
  conteudo: T[];
  pagina: number;
  tamanho: number;
  totalDeElementos: number;
  totalDePaginas: number;
  primeira: boolean;
  ultima: boolean;
  vazia: boolean;
}

export interface ParametrosDePaginacao {
  pagina?: number;
  tamanho?: number;
  ordenacao?: string | string[];
}

export function paginaVazia<T>(tamanho = 0): Pagina<T> {
  return {
    conteudo: [],
    pagina: 0,
    tamanho,
    totalDeElementos: 0,
    totalDePaginas: 0,
    primeira: true,
    ultima: true,
    vazia: true,
  };
}
