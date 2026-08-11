import type { DataHoraLocal, UnidadeMedida, ValorDecimal } from '@/modules/shared/domain';

export const URGENCIAS = ['CRITICA', 'ALTA', 'NORMAL'] as const;

export type Urgencia = (typeof URGENCIAS)[number];

export interface ItemParaRepor {
  itemId: string;
  nome: string;
  categoria: string;
  unidadeMedida: UnidadeMedida;
  saldoAtual: ValorDecimal;
  estoqueMinimo: ValorDecimal;
  quantidadeSugerida: ValorDecimal;
  urgencia: Urgencia;
}

export interface GrupoPorCategoria {
  categoria: string;
  itens: ItemParaRepor[];
}

export interface ListaDeCompras {
  geradaEm: DataHoraLocal;
  totalDeItens: number;
  grupos: GrupoPorCategoria[];
}

export function contarPorUrgencia(lista: ListaDeCompras): Record<Urgencia, number> {
  const contagens: Record<Urgencia, number> = { CRITICA: 0, ALTA: 0, NORMAL: 0 };

  for (const grupo of lista.grupos) {
    for (const item of grupo.itens) {
      contagens[item.urgencia] += 1;
    }
  }

  return contagens;
}
