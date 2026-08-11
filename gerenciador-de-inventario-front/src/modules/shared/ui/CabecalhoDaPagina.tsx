import type { ReactNode } from 'react';

import styles from './CabecalhoDaPagina.module.css';

interface PropsDoCabecalho {
  titulo: string;
  descricao?: string;
  acao?: ReactNode;
}

export function CabecalhoDaPagina({ titulo, descricao, acao }: PropsDoCabecalho) {
  return (
    <header className={styles.cabecalho}>
      <div>
        <h1 className={styles.titulo}>{titulo}</h1>
        {descricao && <p className={styles.descricao}>{descricao}</p>}
      </div>
      {acao}
    </header>
  );
}
