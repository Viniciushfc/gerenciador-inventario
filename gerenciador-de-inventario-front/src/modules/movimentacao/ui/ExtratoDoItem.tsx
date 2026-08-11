'use client';

import { exibirDataHora, formatarDecimal } from '@/modules/shared/domain';
import {
  Badge,
  Cartao,
  Carregando,
  EstadoVazio,
  FaixaDeErro,
  LinkBotao,
  Tabela,
  classes,
  useCarregar,
  type ColunaDaTabela,
} from '@/modules/shared/ui';

import { movimentacaoApi, type LinhaDoExtrato } from '..';
import styles from './movimentacao.module.css';

interface PropsDoExtrato {
  itemId: string;
}

export function ExtratoDoItem({ itemId }: PropsDoExtrato) {
  const extrato = useCarregar(() => movimentacaoApi.extratoDoItem(itemId), [itemId]);

  if (extrato.carregando) {
    return <Carregando rotulo="Carregando extrato…" />;
  }

  if (extrato.erro) {
    return <FaixaDeErro mensagem={extrato.erro} aoTentarDeNovo={extrato.recarregar} />;
  }

  if (!extrato.dados) {
    return null;
  }

  const colunas: ColunaDaTabela<LinhaDoExtrato>[] = [
    { titulo: 'Data', render: (linha) => exibirDataHora(linha.dataHora) },
    {
      titulo: 'Tipo',
      render: (linha) =>
          linha.tipo === 'ENTRADA' ? <Badge tom="sucesso">Entrada</Badge> : <Badge tom="ciano">Saída</Badge>,
    },
    {
      titulo: 'Quantidade',
      alinhamento: 'direita',
      render: (linha) => (
        <span className={classes(styles.quantidade, linha.tipo === 'ENTRADA' ? styles.entrada : styles.saida)}>
          {linha.tipo === 'ENTRADA' ? '+' : '−'} {formatarDecimal(linha.quantidade)}
        </span>
      ),
    },
    {
      titulo: 'Saldo acumulado',
      alinhamento: 'direita',
      render: (linha) => <span className={styles.quantidade}>{formatarDecimal(linha.saldoAcumulado)}</span>,
    },
    {
      titulo: 'Observação',
      render: (linha) => <span className={styles.observacao}>{linha.observacao ?? '—'}</span>,
    },
  ];

  return (
    <Cartao>
      <div className={styles.cabecalhoDoExtrato}>
        <div>
          <p className={styles.itemNome}>{extrato.dados.itemNome}</p>
          <span className={styles.saldoAtual}>
            Saldo atual: {formatarDecimal(extrato.dados.saldoAtual)}
          </span>
        </div>
        <LinkBotao href={`/movimentacoes/nova?itemId=${itemId}`} variante="primaria" compacto>
          Movimentar este item
        </LinkBotao>
      </div>

      {extrato.dados.linhas.length === 0 ? (
        <EstadoVazio
          titulo="Sem movimentações ainda"
          descricao="O extrato conta a história do saldo: cada entrada e saída aparece aqui."
        />
      ) : (
        <Tabela
          colunas={colunas}
          linhas={extrato.dados.linhas}
          chave={(linha) => `${linha.dataHora}-${linha.saldoAcumulado}`}
        />
      )}
    </Cartao>
  );
}
