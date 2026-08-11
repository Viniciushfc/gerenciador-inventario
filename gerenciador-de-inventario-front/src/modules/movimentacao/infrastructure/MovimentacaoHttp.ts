import type { Pagina, ParametrosDePaginacao } from '@/modules/shared/domain';
import { api, normalizarPagina, parametrosDePaginacao } from '@/modules/shared/http';

import type { MovimentacaoApi } from '../application/MovimentacaoApi';
import type {
  Extrato,
  FiltroDeMovimentacoes,
  LinhaDoExtrato,
  Movimentacao,
  RegistroDeMovimentacao,
  TipoMovimentacao,
} from '../domain/tipos';

interface MovimentacaoDaApi {
  identificador: string;
  itemId: string;
  itemNome: string;
  tipo: TipoMovimentacao;
  quantidade: string | number;
  saldoResultante: string | number;
  dataHora: string;
  observacao: string | null;
}

interface LinhaDaApi {
  dataHora: string;
  tipo: TipoMovimentacao;
  quantidade: string | number;
  saldoAcumulado: string | number;
  observacao: string | null;
}

interface ExtratoDaApi {
  itemId: string;
  itemNome: string;
  saldoAtual: string | number;
  linhas: LinhaDaApi[];
}

function paraMovimentacao(bruta: unknown): Movimentacao {
  const dado = bruta as MovimentacaoDaApi;

  return {
    ...dado,
    quantidade: String(dado.quantidade),
    saldoResultante: String(dado.saldoResultante),
  };
}

function paraLinha(linha: LinhaDaApi): LinhaDoExtrato {
  return {
    ...linha,
    quantidade: String(linha.quantidade),
    saldoAcumulado: String(linha.saldoAcumulado),
  };
}

class MovimentacaoHttp implements MovimentacaoApi {
  async listar(filtro?: FiltroDeMovimentacoes, paginacao?: ParametrosDePaginacao): Promise<Pagina<Movimentacao>> {
    const bruta = await api.get<unknown>('/movimentacoes', {
      parametros: {
        itemId: filtro?.itemId,
        tipo: filtro?.tipo,
        de: filtro?.de,
        ate: filtro?.ate,
        ...parametrosDePaginacao(paginacao),
      },
    });

    return normalizarPagina(bruta, paraMovimentacao);
  }

  async registrar(registro: RegistroDeMovimentacao): Promise<Movimentacao> {
    return paraMovimentacao(await api.post<unknown>('/movimentacoes', registro));
  }

  async extratoDoItem(itemId: string): Promise<Extrato> {
    const bruto = await api.get<ExtratoDaApi>(`/itens/${itemId}/extrato`);

    return {
      itemId: bruto.itemId,
      itemNome: bruto.itemNome,
      saldoAtual: String(bruto.saldoAtual),
      linhas: (bruto.linhas ?? []).map(paraLinha),
    };
  }
}

export const movimentacaoApi: MovimentacaoApi = new MovimentacaoHttp();
