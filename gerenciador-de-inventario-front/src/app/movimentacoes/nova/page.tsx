import type { Metadata } from 'next';

import { FormularioDeMovimentacao } from '@/modules/movimentacao/ui/FormularioDeMovimentacao';
import { CabecalhoDaPagina } from '@/modules/shared/ui';

export const metadata: Metadata = { title: 'Nova movimentação' };

export default async function PaginaDeNovaMovimentacao(props: PageProps<'/movimentacoes/nova'>) {
  const { itemId } = await props.searchParams;

  return (
    <>
      <CabecalhoDaPagina
        titulo="Registrar movimentação"
        descricao="Entrada quando comprou, saída quando consumiu. A quantidade é sempre positiva."
      />
      <FormularioDeMovimentacao itemIdInicial={typeof itemId === 'string' ? itemId : undefined} />
    </>
  );
}
