import type { ListaDeCompras, Urgencia } from '../domain/tipos';

export interface ReposicaoApi {
  gerarListaDeCompras(urgencia?: Urgencia): Promise<ListaDeCompras>;
}
