import type { Pagina, ParametrosDePaginacao, UnidadeMedida } from '@/modules/shared/domain';
import { api, normalizarPagina, parametrosDePaginacao } from '@/modules/shared/http';

import type { CatalogoApi } from '../application/CatalogoApi';
import type { Categoria, DadosDaCategoria, DadosDoItem, FiltroDeItens, Item } from '../domain/tipos';

const CATEGORIAS_POR_PAGINA = 200;

interface ItemDaApi {
  identificador: string;
  nome: string;
  categoria: string;
  unidadeMedida: UnidadeMedida;
  saldo: string | number;
  estoqueMinimo: string | number;
  ativo: boolean;
}

function paraItem(bruto: unknown): Item {
  const dado = bruto as ItemDaApi;

  return { ...dado, saldo: String(dado.saldo), estoqueMinimo: String(dado.estoqueMinimo) };
}

class CatalogoHttp implements CatalogoApi {
  async listarItens(filtro?: FiltroDeItens, paginacao?: ParametrosDePaginacao): Promise<Pagina<Item>> {
    const bruta = await api.get<unknown>('/itens', {
      parametros: {
        categoria: filtro?.categoria,
        ativo: filtro?.ativo,
        nome: filtro?.nome,
        ...parametrosDePaginacao(paginacao),
      },
    });

    return normalizarPagina(bruta, paraItem);
  }

  async buscarItem(identificador: string): Promise<Item> {
    return paraItem(await api.get<unknown>(`/itens/${identificador}`));
  }

  async cadastrarItem(dados: DadosDoItem): Promise<Item> {
    return paraItem(await api.post<unknown>('/itens', dados));
  }

  async atualizarItem(identificador: string, dados: DadosDoItem): Promise<Item> {
    return paraItem(await api.put<unknown>(`/itens/${identificador}`, dados));
  }

  async inativarItem(identificador: string): Promise<void> {
    await api.delete(`/itens/${identificador}`);
  }

  async reativarItem(identificador: string): Promise<Item> {
    return paraItem(await api.patch<unknown>(`/itens/${identificador}/reativar`));
  }

  async listarCategorias(): Promise<Categoria[]> {
    const bruta = await api.get<unknown>('/categorias', {
      parametros: parametrosDePaginacao({ tamanho: CATEGORIAS_POR_PAGINA, ordenacao: 'nome' }),
    });

    return normalizarPagina<Categoria>(bruta).conteudo;
  }

  async cadastrarCategoria(dados: DadosDaCategoria): Promise<Categoria> {
    return api.post<Categoria>('/categorias', dados);
  }

  async atualizarCategoria(identificador: string, dados: DadosDaCategoria): Promise<Categoria> {
    return api.put<Categoria>(`/categorias/${identificador}`, dados);
  }

  async removerCategoria(identificador: string): Promise<void> {
    await api.delete(`/categorias/${identificador}`);
  }
}

export const catalogoApi: CatalogoApi = new CatalogoHttp();
