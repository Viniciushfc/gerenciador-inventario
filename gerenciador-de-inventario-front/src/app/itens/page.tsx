import type { Metadata } from 'next';

import { TabelaDeItens } from '@/modules/catalogo/ui/TabelaDeItens';
import { CabecalhoDaPagina, LinkBotao } from '@/modules/shared/ui';

export const metadata: Metadata = { title: 'Itens' };

export default function PaginaDeItens() {
  return (
    <>
      <CabecalhoDaPagina
        titulo="Itens"
        descricao="O que a casa consome e repõe. Saldo muda por movimentação, nunca por edição."
        acao={<LinkBotao href="/itens/novo" variante="primaria">Novo item</LinkBotao>}
      />
      <TabelaDeItens />
    </>
  );
}
