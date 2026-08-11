import { decimalMaiorQueZero, decimalMenorQue, type ValorDecimal } from '@/modules/shared/domain';
import type { UnidadeMedida } from '@/modules/shared/domain';

export interface Item {
  identificador: string;
  nome: string;
  categoria: string;
  unidadeMedida: UnidadeMedida;
  saldo: ValorDecimal;
  estoqueMinimo: ValorDecimal;
  ativo: boolean;
}

export interface Categoria {
  identificador: string;
  nome: string;
  descricao: string | null;
}

export interface DadosDoItem {
  nome: string;
  categoriaId: string;
  unidadeMedida: UnidadeMedida;
  estoqueMinimo: ValorDecimal;
}

export interface DadosDaCategoria {
  nome: string;
  descricao: string | null;
}

export interface FiltroDeItens {
  categoria?: string;
  ativo?: boolean;
  nome?: string;
}

export function abaixoDoMinimo(item: Item): boolean {
  return decimalMaiorQueZero(item.estoqueMinimo) && decimalMenorQue(item.saldo, item.estoqueMinimo);
}
