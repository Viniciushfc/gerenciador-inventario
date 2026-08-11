'use client';

import { useState } from 'react';

import { catalogoApi } from '@/modules/catalogo';
import { formatarDecimal, simboloDa } from '@/modules/shared/domain';
import {
  AreaDeTexto,
  Botao,
  Campo,
  Cartao,
  Carregando,
  Entrada,
  EstadoVazio,
  FaixaDeErro,
  LinkBotao,
  Selecao,
  useCarregar,
  useEnvio,
} from '@/modules/shared/ui';

import { movimentacaoApi, type Movimentacao, type TipoMovimentacao } from '..';
import styles from './movimentacao.module.css';

interface PropsDoFormulario {
  itemIdInicial?: string;
}

export function FormularioDeMovimentacao({ itemIdInicial }: PropsDoFormulario) {
  const envio = useEnvio();

  const [itemId, setItemId] = useState(itemIdInicial ?? '');
  const [tipo, setTipo] = useState<TipoMovimentacao>('ENTRADA');
  const [quantidade, setQuantidade] = useState('');
  const [dataHora, setDataHora] = useState('');
  const [observacao, setObservacao] = useState('');
  const [registrada, setRegistrada] = useState<Movimentacao>();

  const itens = useCarregar(
      () => catalogoApi.listarItens({ ativo: true }, { tamanho: 200, ordenacao: 'nome' }),
      []);

  const itemSelecionado = itens.dados?.conteudo.find((item) => item.identificador === itemId);

  async function registrar(evento: React.FormEvent) {
    evento.preventDefault();

    const movimentacao = await envio.enviar(() =>
        movimentacaoApi.registrar({
          itemId,
          tipo,
          quantidade,
          dataHora: dataHora ? `${dataHora}:00` : null,
          observacao: observacao.trim() || null,
        }));

    if (movimentacao) {
      setRegistrada(movimentacao);
    }
  }

  function registrarOutra() {
    setQuantidade('');
    setDataHora('');
    setObservacao('');
    setRegistrada(undefined);
    envio.limparErro();
  }

  if (itens.carregando) {
    return <Carregando rotulo="Carregando itens…" />;
  }

  if (itens.erro) {
    return <FaixaDeErro mensagem={itens.erro} aoTentarDeNovo={itens.recarregar} />;
  }

  if (itens.dados?.vazia) {
    return (
      <Cartao>
        <EstadoVazio
          titulo="Nenhum item ativo para movimentar"
          descricao="Cadastre um item no catálogo antes de registrar entradas e saídas.">
          <LinkBotao href="/itens/novo" variante="primaria">Cadastrar item</LinkBotao>
        </EstadoVazio>
      </Cartao>
    );
  }

  if (registrada) {
    return (
      <Cartao titulo="Movimentação registrada">
        <div className={styles.resultado}>
          <p>
            {registrada.tipo === 'ENTRADA' ? 'Entrada' : 'Saída'} de{' '}
            {formatarDecimal(registrada.quantidade)}
            {itemSelecionado && <span className={styles.unidade}>{simboloDa(itemSelecionado.unidadeMedida)}</span>}
            {' '}em <strong>{registrada.itemNome}</strong>.
          </p>
          <p className={styles.resultadoSaldo}>
            Saldo atual: {formatarDecimal(registrada.saldoResultante)}
            {itemSelecionado && <span className={styles.unidade}>{simboloDa(itemSelecionado.unidadeMedida)}</span>}
          </p>
          <div className={styles.acoesDoFormulario}>
            <Botao variante="primaria" onClick={registrarOutra}>Registrar outra</Botao>
            <LinkBotao href="/movimentacoes">Ver movimentações</LinkBotao>
          </div>
        </div>
      </Cartao>
    );
  }

  return (
    <Cartao>
      <form className={styles.formulario} onSubmit={registrar}>
        <Campo rotulo="Item">
          <Selecao required value={itemId} onChange={(evento) => setItemId(evento.target.value)}>
            <option value="" disabled>Selecione…</option>
            {itens.dados?.conteudo.map((item) => (
              <option key={item.identificador} value={item.identificador}>
                {item.nome}
              </option>
            ))}
          </Selecao>
        </Campo>

        {itemSelecionado && (
          <p className={styles.saldoDisponivel}>
            Saldo disponível: {formatarDecimal(itemSelecionado.saldo)}{' '}
            {simboloDa(itemSelecionado.unidadeMedida)}
          </p>
        )}

        <Campo rotulo="Tipo">
          <div className={styles.seletorDeTipo} role="group" aria-label="Tipo de movimentação">
            <Botao
              variante={tipo === 'ENTRADA' ? 'primaria' : 'secundaria'}
              aria-pressed={tipo === 'ENTRADA'}
              onClick={() => setTipo('ENTRADA')}>
              Entrada
            </Botao>
            <Botao
              variante={tipo === 'SAIDA' ? 'primaria' : 'secundaria'}
              aria-pressed={tipo === 'SAIDA'}
              onClick={() => setTipo('SAIDA')}>
              Saída
            </Botao>
          </div>
        </Campo>

        <Campo rotulo="Quantidade" dica="Sempre positiva — o tipo define se soma ou subtrai.">
          <Entrada
            required
            type="number"
            min="0.001"
            step="any"
            inputMode="decimal"
            value={quantidade}
            onChange={(evento) => setQuantidade(evento.target.value)}
          />
        </Campo>

        <Campo rotulo="Data e hora" dica="Vazio registra como agora.">
          <Entrada
            type="datetime-local"
            value={dataHora}
            onChange={(evento) => setDataHora(evento.target.value)}
          />
        </Campo>

        <Campo rotulo="Observação" dica="Opcional.">
          <AreaDeTexto
            maxLength={255}
            placeholder="Compra do mês, almoço de domingo…"
            value={observacao}
            onChange={(evento) => setObservacao(evento.target.value)}
          />
        </Campo>

        {envio.erro && <FaixaDeErro mensagem={envio.erro} />}

        <div className={styles.acoesDoFormulario}>
          <Botao type="submit" variante="primaria" disabled={envio.enviando}>
            {envio.enviando ? 'Registrando…' : 'Registrar'}
          </Botao>
          <LinkBotao href="/movimentacoes">Cancelar</LinkBotao>
        </div>
      </form>
    </Cartao>
  );
}
