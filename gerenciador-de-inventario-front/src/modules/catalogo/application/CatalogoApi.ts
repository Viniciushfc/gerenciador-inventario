import type { Pagina, ParametrosDePaginacao } from '@/modules/shared/domain';

import type { Categoria, DadosDaCategoria, DadosDoItem, FiltroDeItens, Item } from '../domain/tipos';

export interface CatalogoApi {
  listarItens(filtro?: FiltroDeItens, paginacao?: ParametrosDePaginacao): Promise<Pagina<Item>>;
  buscarItem(identificador: string): Promise<Item>;
  cadastrarItem(dados: DadosDoItem): Promise<Item>;
  atualizarItem(identificador: string, dados: DadosDoItem): Promise<Item>;
  inativarItem(identificador: string): Promise<void>;
  reativarItem(identificador: string): Promise<Item>;

  listarCategorias(): Promise<Categoria[]>;
  cadastrarCategoria(dados: DadosDaCategoria): Promise<Categoria>;
  atualizarCategoria(identificador: string, dados: DadosDaCategoria): Promise<Categoria>;
  removerCategoria(identificador: string): Promise<void>;
}
