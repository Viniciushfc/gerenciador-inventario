import type { Metadata } from 'next';

import { TabelaDeMovimentacoes } from '@/modules/movimentacao/ui/TabelaDeMovimentacoes';
import { CabecalhoDaPagina, LinkBotao } from '@/modules/shared/ui';

export const metadata: Metadata = { title: 'Movimentações' };

export default function PaginaDeMovimentacoes() {
  return (
    <>
      <CabecalhoDaPagina
        titulo="Movimentações"
        descricao="O livro-caixa do estoque. Registro não se edita nem se apaga: para corrigir, registre a movimentação inversa."
        acao={<LinkBotao href="/movimentacoes/nova" variante="primaria">Registrar movimentação</LinkBotao>}
      />
      <TabelaDeMovimentacoes />
    </>
  );
}
