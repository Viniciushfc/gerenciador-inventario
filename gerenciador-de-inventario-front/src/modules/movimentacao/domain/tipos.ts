import type { DataHoraLocal, ValorDecimal } from '@/modules/shared/domain';

export const TIPOS_DE_MOVIMENTACAO = ['ENTRADA', 'SAIDA'] as const;

export type TipoMovimentacao = (typeof TIPOS_DE_MOVIMENTACAO)[number];

export interface Movimentacao {
  identificador: string;
  itemId: string;
  itemNome: string;
  tipo: TipoMovimentacao;
  quantidade: ValorDecimal;
  saldoResultante: ValorDecimal;
  dataHora: DataHoraLocal;
  observacao: string | null;
}

export interface RegistroDeMovimentacao {
  itemId: string;
  tipo: TipoMovimentacao;
  quantidade: ValorDecimal;
  dataHora: DataHoraLocal | null;
  observacao: string | null;
}

export interface FiltroDeMovimentacoes {
  itemId?: string;
  tipo?: TipoMovimentacao;
  de?: DataHoraLocal;
  ate?: DataHoraLocal;
}

export interface LinhaDoExtrato {
  dataHora: DataHoraLocal;
  tipo: TipoMovimentacao;
  quantidade: ValorDecimal;
  saldoAcumulado: ValorDecimal;
  observacao: string | null;
}

export interface Extrato {
  itemId: string;
  itemNome: string;
  saldoAtual: ValorDecimal;
  linhas: LinhaDoExtrato[];
}
