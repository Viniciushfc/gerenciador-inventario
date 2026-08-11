'use client';

import { useRouter } from 'next/navigation';
import { useState } from 'react';

import { formatarDecimal, simboloDa, UNIDADES_DE_MEDIDA, type UnidadeMedida } from '@/modules/shared/domain';
import {
  Botao,
  Campo,
  Cartao,
  Carregando,
  Entrada,
  FaixaDeErro,
  LinkBotao,
  Selecao,
  useCarregar,
  useEnvio,
} from '@/modules/shared/ui';

import { catalogoApi, type Categoria, type Item } from '..';
import styles from './catalogo.module.css';

interface PropsDoFormulario {
  identificador?: string;
}

const ROTULO_DA_UNIDADE: Record<UnidadeMedida, string> = {
  UNIDADE: 'Unidade',
  KG: 'Quilo',
  GRAMA: 'Grama',
  LITRO: 'Litro',
  MILILITRO: 'Mililitro',
  PACOTE: 'Pacote',
};

export function FormularioDeItem({ identificador }: PropsDoFormulario) {
  const categorias = useCarregar(() => catalogoApi.listarCategorias(), []);
  const item = useCarregar(
      () => (identificador ? catalogoApi.buscarItem(identificador) : Promise.resolve(undefined)),
      [identificador]);

  if (categorias.carregando || item.carregando) {
    return <Carregando />;
  }

  if (categorias.erro) {
    return <FaixaDeErro mensagem={categorias.erro} aoTentarDeNovo={categorias.recarregar} />;
  }

  if (item.erro) {
    return <FaixaDeErro mensagem={item.erro} aoTentarDeNovo={item.recarregar} />;
  }

  const listaDeCategorias = categorias.dados ?? [];

  if (listaDeCategorias.length === 0) {
    return (
      <Cartao>
        <p>
          Todo item pertence a uma categoria, e ainda não existe nenhuma.
          Cadastre a primeira antes de cadastrar o item.
        </p>
        <div className={styles.acoesDoFormulario}>
          <LinkBotao href="/categorias" variante="primaria">Cadastrar categoria</LinkBotao>
        </div>
      </Cartao>
    );
  }

  return (
    <Formulario
      identificador={identificador}
      item={item.dados}
      categorias={listaDeCategorias}
    />
  );
}

interface PropsDoFormularioCarregado {
  identificador?: string;
  item: Item | undefined;
  categorias: Categoria[];
}

function Formulario({ identificador, item, categorias }: PropsDoFormularioCarregado) {
  const roteador = useRouter();
  const envio = useEnvio();

  const [nome, setNome] = useState(item?.nome ?? '');
  const [categoriaId, setCategoriaId] = useState(
      () => categorias.find((categoria) => categoria.nome === item?.categoria)?.identificador ?? '');
  const [unidadeMedida, setUnidadeMedida] = useState<UnidadeMedida>(item?.unidadeMedida ?? 'UNIDADE');
  const [estoqueMinimo, setEstoqueMinimo] = useState(item?.estoqueMinimo ?? '0');

  async function salvar(evento: React.FormEvent) {
    evento.preventDefault();

    const dados = { nome: nome.trim(), categoriaId, unidadeMedida, estoqueMinimo };
    const salvo = await envio.enviar(() =>
        identificador ? catalogoApi.atualizarItem(identificador, dados) : catalogoApi.cadastrarItem(dados));

    if (salvo) {
      roteador.push('/itens');
    }
  }

  return (
    <Cartao>
      <form className={styles.formulario} onSubmit={salvar}>
        <Campo rotulo="Nome">
          <Entrada
            required
            minLength={2}
            maxLength={120}
            placeholder="Arroz, Detergente…"
            value={nome}
            onChange={(evento) => setNome(evento.target.value)}
          />
        </Campo>

        <Campo rotulo="Categoria">
          <Selecao required value={categoriaId} onChange={(evento) => setCategoriaId(evento.target.value)}>
            <option value="" disabled>Selecione…</option>
            {categorias.map((categoria) => (
              <option key={categoria.identificador} value={categoria.identificador}>
                {categoria.nome}
              </option>
            ))}
          </Selecao>
        </Campo>

        <Campo rotulo="Unidade de medida">
          <Selecao value={unidadeMedida}
                   onChange={(evento) => setUnidadeMedida(evento.target.value as UnidadeMedida)}>
            {UNIDADES_DE_MEDIDA.map((unidade) => (
              <option key={unidade} value={unidade}>
                {ROTULO_DA_UNIDADE[unidade]} ({simboloDa(unidade)})
              </option>
            ))}
          </Selecao>
        </Campo>

        <Campo
          rotulo="Estoque mínimo"
          dica="Abaixo disso o item entra na lista de compras. Zero deixa o item fora da lista.">
          <Entrada
            required
            type="number"
            min={0}
            step="any"
            inputMode="decimal"
            value={estoqueMinimo}
            onChange={(evento) => setEstoqueMinimo(evento.target.value)}
          />
        </Campo>

        {item && (
          <p className={styles.saldoInformativo}>
            Saldo atual: {formatarDecimal(item.saldo)} {simboloDa(item.unidadeMedida)} — saldo só muda
            por movimentação, nunca por edição.
          </p>
        )}

        {envio.erro && <FaixaDeErro mensagem={envio.erro} />}

        <div className={styles.acoesDoFormulario}>
          <Botao type="submit" variante="primaria" disabled={envio.enviando}>
            {envio.enviando ? 'Salvando…' : identificador ? 'Salvar alterações' : 'Cadastrar item'}
          </Botao>
          <LinkBotao href="/itens">Cancelar</LinkBotao>
        </div>
      </form>
    </Cartao>
  );
}
