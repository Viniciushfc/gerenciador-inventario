'use client';

import { useState } from 'react';

import { exibirDataHora, formatarDecimal, simboloDa } from '@/modules/shared/domain';
import {
  Badge,
  Cartao,
  Carregando,
  EstadoVazio,
  FaixaDeErro,
  LinkBotao,
  Selecao,
  classes,
  useCarregar,
  type TomDoBadge,
} from '@/modules/shared/ui';

import { contarPorUrgencia, reposicaoApi, type ItemParaRepor, type Urgencia } from '..';
import styles from './reposicao.module.css';

const TOM_POR_URGENCIA: Record<Urgencia, TomDoBadge> = {
  CRITICA: 'perigo',
  ALTA: 'alerta',
  NORMAL: 'informacao',
};

const ROTULO_POR_URGENCIA: Record<Urgencia, string> = {
  CRITICA: 'Crítica',
  ALTA: 'Alta',
  NORMAL: 'Normal',
};

export function ListaDeComprasView() {
  const [urgencia, setUrgencia] = useState<Urgencia | ''>('');
  const [pegos, setPegos] = useState<ReadonlySet<string>>(new Set());

  const lista = useCarregar(
      () => reposicaoApi.gerarListaDeCompras(urgencia || undefined),
      [urgencia]);

  function alternarPego(itemId: string) {
    setPegos((atuais) => {
      const proximos = new Set(atuais);

      if (proximos.has(itemId)) {
        proximos.delete(itemId);
      } else {
        proximos.add(itemId);
      }

      return proximos;
    });
  }

  if (lista.carregando) {
    return <Carregando rotulo="Montando a lista de compras…" />;
  }

  if (lista.erro) {
    return <FaixaDeErro mensagem={lista.erro} aoTentarDeNovo={lista.recarregar} />;
  }

  if (!lista.dados) {
    return null;
  }

  const contagens = contarPorUrgencia(lista.dados);

  if (lista.dados.totalDeItens === 0 && !urgencia) {
    return (
      <Cartao>
        <EstadoVazio
          titulo="Nada a comprar"
          descricao="Todos os itens estão com saldo acima do mínimo. A despensa agradece.">
          <LinkBotao href="/itens">Ver o catálogo</LinkBotao>
        </EstadoVazio>
      </Cartao>
    );
  }

  return (
    <>
      <div className={styles.cabecalho}>
        <div className={styles.contagens}>
          {URGENCIAS_EXIBIDAS.map((valor) => (
            contagens[valor] > 0 && (
              <Badge key={valor} tom={TOM_POR_URGENCIA[valor]} comPonto>
                {ROTULO_POR_URGENCIA[valor]}: {contagens[valor]}
              </Badge>
            )
          ))}
        </div>
        <Selecao value={urgencia}
                 onChange={(evento) => setUrgencia(evento.target.value as Urgencia | '')}
                 style={{ width: 'auto' }}>
          <option value="">Todas as urgências</option>
          <option value="CRITICA">Só o que acabou</option>
          <option value="ALTA">Crítica e alta</option>
          <option value="NORMAL">Normal</option>
        </Selecao>
      </div>

      {lista.dados.totalDeItens === 0 ? (
        <Cartao>
          <EstadoVazio titulo="Nada nessa urgência" descricao="Troque o filtro para ver o resto da lista." />
        </Cartao>
      ) : (
        <div className={styles.grupos}>
          {lista.dados.grupos.map((grupo) => (
            <Cartao key={grupo.categoria} titulo={grupo.categoria}>
              <ul className={styles.listaDeItens}>
                {grupo.itens.map((item) => (
                  <ItemDaLista
                    key={item.itemId}
                    item={item}
                    pego={pegos.has(item.itemId)}
                    aoAlternar={() => alternarPego(item.itemId)}
                  />
                ))}
              </ul>
            </Cartao>
          ))}
        </div>
      )}

      <p className={styles.geradaEm}>Lista gerada em {exibirDataHora(lista.dados.geradaEm)}.</p>
    </>
  );
}

const URGENCIAS_EXIBIDAS: Urgencia[] = ['CRITICA', 'ALTA', 'NORMAL'];

interface PropsDoItemDaLista {
  item: ItemParaRepor;
  pego: boolean;
  aoAlternar: () => void;
}

function ItemDaLista({ item, pego, aoAlternar }: PropsDoItemDaLista) {
  return (
    <li className={classes(styles.item, pego && styles.pego)}>
      <input
        type="checkbox"
        className={styles.caixa}
        checked={pego}
        onChange={aoAlternar}
        aria-label={`Marcar ${item.nome} como pego`}
      />
      <div className={styles.itemInfo}>
        <span className={styles.itemNome}>{item.nome}</span>
        <span className={styles.itemDetalhe}>
          Saldo: {formatarDecimal(item.saldoAtual)} · mínimo: {formatarDecimal(item.estoqueMinimo)}
        </span>
      </div>
      <div className={styles.quantidade}>
        <span className={styles.quantidadeValor}>
          {formatarDecimal(item.quantidadeSugerida)}
          <span className={styles.unidade}>{simboloDa(item.unidadeMedida)}</span>
        </span>
        <Badge tom={TOM_POR_URGENCIA[item.urgencia]} comPonto>
          {ROTULO_POR_URGENCIA[item.urgencia]}
        </Badge>
      </div>
    </li>
  );
}
