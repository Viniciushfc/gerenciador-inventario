import { ListaDeComprasView } from '@/modules/reposicao/ui/ListaDeComprasView';
import { CabecalhoDaPagina } from '@/modules/shared/ui';

export default function PaginaDeReposicao() {
  return (
    <>
      <CabecalhoDaPagina
        titulo="Lista de compras"
        descricao="Itens abaixo do estoque mínimo, agrupados por categoria e ordenados por urgência."
      />
      <ListaDeComprasView />
    </>
  );
}
