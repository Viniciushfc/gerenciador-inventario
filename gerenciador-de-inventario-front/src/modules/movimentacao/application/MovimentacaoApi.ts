import type { Pagina, ParametrosDePaginacao } from '@/modules/shared/domain';

import type { Extrato, FiltroDeMovimentacoes, Movimentacao, RegistroDeMovimentacao } from '../domain/tipos';

export interface MovimentacaoApi {
  listar(filtro?: FiltroDeMovimentacoes, paginacao?: ParametrosDePaginacao): Promise<Pagina<Movimentacao>>;
  registrar(registro: RegistroDeMovimentacao): Promise<Movimentacao>;
  extratoDoItem(itemId: string): Promise<Extrato>;
}
