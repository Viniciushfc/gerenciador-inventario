import type { Pagina, ParametrosDePaginacao } from '../domain/Pagina';
import type { ParametrosDeConsulta } from './tipos';

export function parametrosDePaginacao(paginacao?: ParametrosDePaginacao): ParametrosDeConsulta {
  if (!paginacao) {
    return {};
  }

  return {
    page: paginacao.pagina,
    size: paginacao.tamanho,
    sort: paginacao.ordenacao,
  };
}

interface PaginaDireta {
  content: unknown[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first?: boolean;
  last?: boolean;
  empty?: boolean;
}

interface PaginaAninhada {
  content: unknown[];
  page: { number: number; size: number; totalElements: number; totalPages: number };
}

export function normalizarPagina<T>(bruta: unknown, mapear: (item: unknown) => T = (item) => item as T): Pagina<T> {
  const dados = bruta as Partial<PaginaDireta & PaginaAninhada>;
  const conteudo = (dados?.content ?? []).map(mapear);
  const metadados = dados?.page ?? {
    number: dados?.number ?? 0,
    size: dados?.size ?? conteudo.length,
    totalElements: dados?.totalElements ?? conteudo.length,
    totalPages: dados?.totalPages ?? 1,
  };

  return {
    conteudo,
    pagina: metadados.number,
    tamanho: metadados.size,
    totalDeElementos: metadados.totalElements,
    totalDePaginas: metadados.totalPages,
    primeira: dados?.first ?? metadados.number === 0,
    ultima: dados?.last ?? metadados.number >= metadados.totalPages - 1,
    vazia: dados?.empty ?? conteudo.length === 0,
  };
}
