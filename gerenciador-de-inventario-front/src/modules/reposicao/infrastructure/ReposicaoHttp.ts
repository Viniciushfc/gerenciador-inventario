import type { UnidadeMedida } from '@/modules/shared/domain';
import { api } from '@/modules/shared/http';

import type { ReposicaoApi } from '../application/ReposicaoApi';
import type { GrupoPorCategoria, ItemParaRepor, ListaDeCompras, Urgencia } from '../domain/tipos';

interface ItemDaApi {
  itemId: string;
  nome: string;
  categoria: string;
  unidadeMedida: UnidadeMedida;
  saldoAtual: string | number;
  estoqueMinimo: string | number;
  quantidadeSugerida: string | number;
  urgencia: Urgencia;
}

interface GrupoDaApi {
  categoria: string;
  itens: ItemDaApi[];
}

interface ListaDaApi {
  geradaEm: string;
  totalDeItens: number;
  grupos: GrupoDaApi[];
}

function paraItem(item: ItemDaApi): ItemParaRepor {
  return {
    ...item,
    saldoAtual: String(item.saldoAtual),
    estoqueMinimo: String(item.estoqueMinimo),
    quantidadeSugerida: String(item.quantidadeSugerida),
  };
}

function paraGrupo(grupo: GrupoDaApi): GrupoPorCategoria {
  return { categoria: grupo.categoria, itens: grupo.itens.map(paraItem) };
}

class ReposicaoHttp implements ReposicaoApi {
  async gerarListaDeCompras(urgencia?: Urgencia): Promise<ListaDeCompras> {
    const bruta = await api.get<ListaDaApi>('/reposicao', { parametros: { urgencia } });

    return {
      geradaEm: bruta.geradaEm,
      totalDeItens: bruta.totalDeItens,
      grupos: (bruta.grupos ?? []).map(paraGrupo),
    };
  }
}

export const reposicaoApi: ReposicaoApi = new ReposicaoHttp();
