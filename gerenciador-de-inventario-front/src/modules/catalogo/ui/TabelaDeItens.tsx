'use client';

import Link from 'next/link';
import { useState } from 'react';

import { formatarDecimal, simboloDa } from '@/modules/shared/domain';
import {
  Badge,
  Botao,
  Cartao,
  Carregando,
  Entrada,
  EstadoVazio,
  FaixaDeErro,
  LinkBotao,
  Paginacao,
  Selecao,
  Tabela,
  useCarregar,
  useEnvio,
  type ColunaDaTabela,
} from '@/modules/shared/ui';

import { abaixoDoMinimo, catalogoApi, type Item } from '..';
import styles from './catalogo.module.css';

const TAMANHO_DA_PAGINA = 10;

type Situacao = 'ativos' | 'inativos' | 'todos';

export function TabelaDeItens() {
  const [nomeDigitado, setNomeDigitado] = useState('');
  const [nomeBuscado, setNomeBuscado] = useState<string>();
  const [categoriaId, setCategoriaId] = useState('');
  const [situacao, setSituacao] = useState<Situacao>('ativos');
  const [pagina, setPagina] = useState(0);

  const categorias = useCarregar(() => catalogoApi.listarCategorias(), []);
  const itens = useCarregar(
      () => catalogoApi.listarItens(
          {
            nome: nomeBuscado,
            categoria: categoriaId || undefined,
            ativo: situacao === 'todos' ? undefined : situacao === 'ativos',
          },
          { pagina, tamanho: TAMANHO_DA_PAGINA, ordenacao: 'nome' }),
      [nomeBuscado, categoriaId, situacao, pagina]);
  const acaoDaLinha = useEnvio();

  function buscar(evento: React.FormEvent) {
    evento.preventDefault();
    setPagina(0);
    setNomeBuscado(nomeDigitado.trim() || undefined);
  }

  async function alternarAtividade(item: Item) {
    const deuCerto = await acaoDaLinha.enviar(async () => {
      if (item.ativo) {
        await catalogoApi.inativarItem(item.identificador);
      } else {
        await catalogoApi.reativarItem(item.identificador);
      }

      return true;
    });

    if (deuCerto) {
      itens.recarregar();
    }
  }

  const colunas: ColunaDaTabela<Item>[] = [
    { titulo: 'Nome', render: (item) => item.nome },
    { titulo: 'Categoria', render: (item) => item.categoria },
    {
      titulo: 'Saldo',
      alinhamento: 'direita',
      render: (item) => (
        <span className={styles.quantidade}>
          {formatarDecimal(item.saldo)}
          <span className={styles.unidade}>{simboloDa(item.unidadeMedida)}</span>
        </span>
      ),
    },
    {
      titulo: 'Mínimo',
      alinhamento: 'direita',
      render: (item) => (
        <span className={styles.quantidade}>
          {formatarDecimal(item.estoqueMinimo)}
          <span className={styles.unidade}>{simboloDa(item.unidadeMedida)}</span>
        </span>
      ),
    },
    { titulo: 'Situação', render: situacaoDoItem },
    {
      titulo: 'Ações',
      alinhamento: 'direita',
      render: (item) => (
        <span className={styles.acoesDaLinha}>
          {item.ativo && <Link href={`/movimentacoes/nova?itemId=${item.identificador}`}>Movimentar</Link>}
          <Link href={`/itens/${item.identificador}/extrato`}>Extrato</Link>
          <Link href={`/itens/${item.identificador}/editar`}>Editar</Link>
          <Botao compacto variante={item.ativo ? 'perigosa' : 'secundaria'}
                 disabled={acaoDaLinha.enviando}
                 onClick={() => alternarAtividade(item)}>
            {item.ativo ? 'Inativar' : 'Reativar'}
          </Botao>
        </span>
      ),
    },
  ];

  return (
    <Cartao>
      <form className={styles.filtros} onSubmit={buscar}>
        <Entrada
          className={styles.busca}
          placeholder="Buscar por nome…"
          value={nomeDigitado}
          onChange={(evento) => setNomeDigitado(evento.target.value)}
        />
        <Selecao value={categoriaId}
                 onChange={(evento) => { setCategoriaId(evento.target.value); setPagina(0); }}>
          <option value="">Todas as categorias</option>
          {categorias.dados?.map((categoria) => (
            <option key={categoria.identificador} value={categoria.identificador}>
              {categoria.nome}
            </option>
          ))}
        </Selecao>
        <Selecao value={situacao}
                 onChange={(evento) => { setSituacao(evento.target.value as Situacao); setPagina(0); }}>
          <option value="ativos">Ativos</option>
          <option value="inativos">Inativos</option>
          <option value="todos">Todos</option>
        </Selecao>
        <Botao type="submit">Buscar</Botao>
      </form>

      {acaoDaLinha.erro && <FaixaDeErro mensagem={acaoDaLinha.erro} />}
      {itens.erro && <FaixaDeErro mensagem={itens.erro} aoTentarDeNovo={itens.recarregar} />}
      {itens.carregando && <Carregando rotulo="Carregando itens…" />}

      {itens.dados && !itens.carregando && (
        itens.dados.vazia ? (
          <EstadoVazio
            titulo={nomeBuscado ? 'Nenhum item encontrado' : 'Nenhum item cadastrado'}
            descricao={nomeBuscado
                ? 'Tente outro nome ou limpe os filtros.'
                : 'Cadastre o que a casa consome para começar a acompanhar o estoque.'}>
            {!nomeBuscado && <LinkBotao href="/itens/novo" variante="primaria">Cadastrar o primeiro item</LinkBotao>}
          </EstadoVazio>
        ) : (
          <>
            <Tabela
              colunas={colunas}
              linhas={itens.dados.conteudo}
              chave={(item) => item.identificador}
              apagada={(item) => !item.ativo}
            />
            <Paginacao pagina={itens.dados} aoIrPara={setPagina} />
          </>
        )
      )}
    </Cartao>
  );
}

function situacaoDoItem(item: Item) {
  if (!item.ativo) {
    return <Badge tom="neutro">Inativo</Badge>;
  }

  if (abaixoDoMinimo(item)) {
    return <Badge tom="alerta" comPonto>Abaixo do mínimo</Badge>;
  }

  return <Badge tom="sucesso" comPonto>Em dia</Badge>;
}
