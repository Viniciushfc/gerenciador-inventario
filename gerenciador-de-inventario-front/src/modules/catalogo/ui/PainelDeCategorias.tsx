'use client';

import { useState } from 'react';

import {
  AreaDeTexto,
  Botao,
  Campo,
  Cartao,
  Carregando,
  Entrada,
  EstadoVazio,
  FaixaDeErro,
  Tabela,
  useCarregar,
  useEnvio,
  type ColunaDaTabela,
} from '@/modules/shared/ui';

import { catalogoApi, type Categoria } from '..';
import styles from './catalogo.module.css';

export function PainelDeCategorias() {
  const categorias = useCarregar(() => catalogoApi.listarCategorias(), []);
  const envio = useEnvio();
  const remocao = useEnvio();

  const [emEdicao, setEmEdicao] = useState<Categoria>();
  const [nome, setNome] = useState('');
  const [descricao, setDescricao] = useState('');
  const [confirmandoRemocaoDe, setConfirmandoRemocaoDe] = useState<string>();

  function editar(categoria: Categoria) {
    setEmEdicao(categoria);
    setNome(categoria.nome);
    setDescricao(categoria.descricao ?? '');
    envio.limparErro();
  }

  function limparFormulario() {
    setEmEdicao(undefined);
    setNome('');
    setDescricao('');
    envio.limparErro();
  }

  async function salvar(evento: React.FormEvent) {
    evento.preventDefault();

    const dados = { nome: nome.trim(), descricao: descricao.trim() || null };
    const salva = await envio.enviar(() =>
        emEdicao ? catalogoApi.atualizarCategoria(emEdicao.identificador, dados) : catalogoApi.cadastrarCategoria(dados));

    if (salva) {
      limparFormulario();
      categorias.recarregar();
    }
  }

  async function remover(categoria: Categoria) {
    if (confirmandoRemocaoDe !== categoria.identificador) {
      setConfirmandoRemocaoDe(categoria.identificador);

      return;
    }

    setConfirmandoRemocaoDe(undefined);

    const removida = await remocao.enviar(async () => {
      await catalogoApi.removerCategoria(categoria.identificador);

      return true;
    });

    if (removida) {
      if (emEdicao?.identificador === categoria.identificador) {
        limparFormulario();
      }

      categorias.recarregar();
    }
  }

  const colunas: ColunaDaTabela<Categoria>[] = [
    { titulo: 'Nome', render: (categoria) => categoria.nome },
    { titulo: 'Descrição', render: (categoria) => categoria.descricao ?? '—' },
    {
      titulo: 'Ações',
      alinhamento: 'direita',
      render: (categoria) => (
        <span className={styles.acoesDaLinha}>
          <Botao compacto onClick={() => editar(categoria)}>Editar</Botao>
          <Botao compacto variante="perigosa"
                 disabled={remocao.enviando}
                 onClick={() => remover(categoria)}>
            {confirmandoRemocaoDe === categoria.identificador ? 'Confirmar remoção?' : 'Remover'}
          </Botao>
        </span>
      ),
    },
  ];

  return (
    <>
      <Cartao titulo={emEdicao ? `Editando "${emEdicao.nome}"` : 'Nova categoria'}>
        <form className={styles.formulario} onSubmit={salvar}>
          <Campo rotulo="Nome">
            <Entrada
              required
              minLength={2}
              maxLength={60}
              placeholder="Alimento, Limpeza…"
              value={nome}
              onChange={(evento) => setNome(evento.target.value)}
            />
          </Campo>

          <Campo rotulo="Descrição" dica="Opcional.">
            <AreaDeTexto
              maxLength={255}
              value={descricao}
              onChange={(evento) => setDescricao(evento.target.value)}
            />
          </Campo>

          {envio.erro && <FaixaDeErro mensagem={envio.erro} />}

          <div className={styles.acoesDoFormulario}>
            <Botao type="submit" variante="primaria" disabled={envio.enviando}>
              {envio.enviando ? 'Salvando…' : emEdicao ? 'Salvar alterações' : 'Cadastrar categoria'}
            </Botao>
            {emEdicao && <Botao onClick={limparFormulario}>Cancelar edição</Botao>}
          </div>
        </form>
      </Cartao>

      <Cartao titulo="Categorias cadastradas">
        {remocao.erro && <FaixaDeErro mensagem={remocao.erro} />}
        {categorias.erro && <FaixaDeErro mensagem={categorias.erro} aoTentarDeNovo={categorias.recarregar} />}
        {categorias.carregando && <Carregando rotulo="Carregando categorias…" />}

        {categorias.dados && !categorias.carregando && (
          categorias.dados.length === 0 ? (
            <EstadoVazio
              titulo="Nenhuma categoria ainda"
              descricao="Categorias organizam a lista de compras pelos corredores do mercado."
            />
          ) : (
            <Tabela
              colunas={colunas}
              linhas={categorias.dados}
              chave={(categoria) => categoria.identificador}
            />
          )
        )}
      </Cartao>
    </>
  );
}
