'use client';

import { useState } from 'react';

import { catalogoApi } from '@/modules/catalogo';
import { exibirDataHora, formatarDecimal } from '@/modules/shared/domain';
import {
  Badge,
  Cartao,
  Carregando,
  EstadoVazio,
  FaixaDeErro,
  LinkBotao,
  Paginacao,
  Selecao,
  Tabela,
  classes,
  useCarregar,
  type ColunaDaTabela,
} from '@/modules/shared/ui';

import { movimentacaoApi, type Movimentacao, type TipoMovimentacao } from '..';
import styles from './movimentacao.module.css';

const TAMANHO_DA_PAGINA = 15;

export function TabelaDeMovimentacoes() {
  const [itemId, setItemId] = useState('');
  const [tipo, setTipo] = useState<TipoMovimentacao | ''>('');
  const [pagina, setPagina] = useState(0);

  const itens = useCarregar(
      () => catalogoApi.listarItens(undefined, { tamanho: 200, ordenacao: 'nome' }),
      []);
  const movimentacoes = useCarregar(
      () => movimentacaoApi.listar(
          { itemId: itemId || undefined, tipo: tipo || undefined },
          { pagina, tamanho: TAMANHO_DA_PAGINA, ordenacao: 'dataHora,desc' }),
      [itemId, tipo, pagina]);

  const colunas: ColunaDaTabela<Movimentacao>[] = [
    { titulo: 'Data', render: (movimentacao) => exibirDataHora(movimentacao.dataHora) },
    { titulo: 'Item', render: (movimentacao) => movimentacao.itemNome },
    {
      titulo: 'Tipo',
      render: (movimentacao) =>
          movimentacao.tipo === 'ENTRADA'
              ? <Badge tom="sucesso">Entrada</Badge>
              : <Badge tom="ciano">Saída</Badge>,
    },
    {
      titulo: 'Quantidade',
      alinhamento: 'direita',
      render: (movimentacao) => (
        <span className={classes(
            styles.quantidade,
            movimentacao.tipo === 'ENTRADA' ? styles.entrada : styles.saida)}>
          {movimentacao.tipo === 'ENTRADA' ? '+' : '−'} {formatarDecimal(movimentacao.quantidade)}
        </span>
      ),
    },
    {
      titulo: 'Saldo resultante',
      alinhamento: 'direita',
      render: (movimentacao) => (
        <span className={styles.quantidade}>{formatarDecimal(movimentacao.saldoResultante)}</span>
      ),
    },
    {
      titulo: 'Observação',
      render: (movimentacao) => (
        <span className={styles.observacao}>{movimentacao.observacao ?? '—'}</span>
      ),
    },
  ];

  return (
    <Cartao>
      <div className={styles.filtros}>
        <Selecao value={itemId}
                 onChange={(evento) => { setItemId(evento.target.value); setPagina(0); }}>
          <option value="">Todos os itens</option>
          {itens.dados?.conteudo.map((item) => (
            <option key={item.identificador} value={item.identificador}>
              {item.nome}
            </option>
          ))}
        </Selecao>
        <Selecao value={tipo}
                 onChange={(evento) => { setTipo(evento.target.value as TipoMovimentacao | ''); setPagina(0); }}>
          <option value="">Entradas e saídas</option>
          <option value="ENTRADA">Só entradas</option>
          <option value="SAIDA">Só saídas</option>
        </Selecao>
      </div>

      {movimentacoes.erro && (
        <FaixaDeErro mensagem={movimentacoes.erro} aoTentarDeNovo={movimentacoes.recarregar} />
      )}
      {movimentacoes.carregando && <Carregando rotulo="Carregando movimentações…" />}

      {movimentacoes.dados && !movimentacoes.carregando && (
        movimentacoes.dados.vazia ? (
          <EstadoVazio
            titulo="Nenhuma movimentação registrada"
            descricao="Toda entrada e saída fica registrada aqui, como um livro-caixa do estoque.">
            <LinkBotao href="/movimentacoes/nova" variante="primaria">Registrar a primeira</LinkBotao>
          </EstadoVazio>
        ) : (
          <>
            <Tabela
              colunas={colunas}
              linhas={movimentacoes.dados.conteudo}
              chave={(movimentacao) => movimentacao.identificador}
            />
            <Paginacao pagina={movimentacoes.dados} aoIrPara={setPagina} />
          </>
        )
      )}
    </Cartao>
  );
}
