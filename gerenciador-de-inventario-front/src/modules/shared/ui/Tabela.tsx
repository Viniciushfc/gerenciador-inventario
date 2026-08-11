import type { ReactNode } from 'react';

import { classes } from './classes';
import styles from './Tabela.module.css';

export interface ColunaDaTabela<T> {
  titulo: string;
  alinhamento?: 'esquerda' | 'direita' | 'centro';
  render: (linha: T) => ReactNode;
}

interface PropsDaTabela<T> {
  colunas: ColunaDaTabela<T>[];
  linhas: T[];
  chave: (linha: T) => string;
  apagada?: (linha: T) => boolean;
}

const classePorAlinhamento = {
  esquerda: undefined,
  direita: styles.direita,
  centro: styles.centro,
} as const;

export function Tabela<T>({ colunas, linhas, chave, apagada }: PropsDaTabela<T>) {
  return (
    <div className={styles.moldura}>
      <table className={styles.tabela}>
        <thead>
          <tr>
            {colunas.map((coluna) => (
              <th key={coluna.titulo} className={classePorAlinhamento[coluna.alinhamento ?? 'esquerda']}>
                {coluna.titulo}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {linhas.map((linha) => (
            <tr key={chave(linha)} className={classes(apagada?.(linha) && styles.apagada)}>
              {colunas.map((coluna) => (
                <td key={coluna.titulo} className={classePorAlinhamento[coluna.alinhamento ?? 'esquerda']}>
                  {coluna.render(linha)}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
