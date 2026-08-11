import type { Metadata } from 'next';

import { ExtratoDoItem } from '@/modules/movimentacao/ui/ExtratoDoItem';
import { CabecalhoDaPagina, LinkBotao } from '@/modules/shared/ui';

export const metadata: Metadata = { title: 'Extrato do item' };

export default async function PaginaDeExtrato(props: PageProps<'/itens/[identificador]/extrato'>) {
  const { identificador } = await props.params;

  return (
    <>
      <CabecalhoDaPagina
        titulo="Extrato"
        descricao="Cada entrada e saída do item, com o saldo acumulado a cada movimentação."
        acao={<LinkBotao href="/itens">Voltar aos itens</LinkBotao>}
      />
      <ExtratoDoItem itemId={identificador} />
    </>
  );
}
