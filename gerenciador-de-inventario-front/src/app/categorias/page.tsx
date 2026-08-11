import type { Metadata } from 'next';

import { PainelDeCategorias } from '@/modules/catalogo/ui/PainelDeCategorias';
import { CabecalhoDaPagina } from '@/modules/shared/ui';

export const metadata: Metadata = { title: 'Categorias' };

export default function PaginaDeCategorias() {
  return (
    <>
      <CabecalhoDaPagina
        titulo="Categorias"
        descricao="Agrupam os itens e definem a ordem da lista de compras — ela segue os corredores do mercado."
      />
      <PainelDeCategorias />
    </>
  );
}
