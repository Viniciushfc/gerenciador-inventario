import type { ReactNode } from 'react';

import { classes } from './classes';
import styles from './Cartao.module.css';

interface PropsDoCartao {
  titulo?: string;
  acoes?: ReactNode;
  className?: string;
  children: ReactNode;
}

export function Cartao({ titulo, acoes, className, children }: PropsDoCartao) {
  return (
    <section className={classes(styles.cartao, className)}>
      {(titulo || acoes) && (
        <header className={styles.cabecalho}>
          {titulo && <h2 className={styles.titulo}>{titulo}</h2>}
          {acoes}
        </header>
      )}
      {children}
    </section>
  );
}
