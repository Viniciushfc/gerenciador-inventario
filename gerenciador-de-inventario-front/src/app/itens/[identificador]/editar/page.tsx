import type { Metadata } from 'next';

import { FormularioDeItem } from '@/modules/catalogo/ui/FormularioDeItem';
import { CabecalhoDaPagina } from '@/modules/shared/ui';

export const metadata: Metadata = { title: 'Editar item' };

export default async function PaginaDeEdicaoDeItem(props: PageProps<'/itens/[identificador]/editar'>) {
  const { identificador } = await props.params;

  return (
    <>
      <CabecalhoDaPagina
        titulo="Editar item"
        descricao="Nome, categoria, unidade e estoque mínimo. O saldo não é editável."
      />
      <FormularioDeItem identificador={identificador} />
    </>
  );
}
