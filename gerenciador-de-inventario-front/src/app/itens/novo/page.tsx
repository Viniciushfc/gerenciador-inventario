import type { Metadata } from 'next';

import { FormularioDeItem } from '@/modules/catalogo/ui/FormularioDeItem';
import { CabecalhoDaPagina } from '@/modules/shared/ui';

export const metadata: Metadata = { title: 'Novo item' };

export default function PaginaDeNovoItem() {
  return (
    <>
      <CabecalhoDaPagina titulo="Novo item" />
      <FormularioDeItem />
    </>
  );
}
