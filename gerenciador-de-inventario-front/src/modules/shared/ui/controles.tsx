import type {
  InputHTMLAttributes,
  ReactNode,
  SelectHTMLAttributes,
  TextareaHTMLAttributes,
} from 'react';

import { classes } from './classes';
import styles from './controles.module.css';

interface PropsDoCampo {
  rotulo: string;
  erro?: string;
  dica?: string;
  children: ReactNode;
}

export function Campo({ rotulo, erro, dica, children }: PropsDoCampo) {
  return (
    <label className={styles.campo}>
      <span className={styles.rotulo}>{rotulo}</span>
      {children}
      {erro && <span className={styles.erro}>{erro}</span>}
      {!erro && dica && <span className={styles.dica}>{dica}</span>}
    </label>
  );
}

export function Entrada({ className, ...restantes }: InputHTMLAttributes<HTMLInputElement>) {
  return <input className={classes(styles.controle, className)} {...restantes} />;
}

export function Selecao({ className, ...restantes }: SelectHTMLAttributes<HTMLSelectElement>) {
  return <select className={classes(styles.controle, className)} {...restantes} />;
}

export function AreaDeTexto({ className, ...restantes }: TextareaHTMLAttributes<HTMLTextAreaElement>) {
  return <textarea className={classes(styles.controle, className)} rows={3} {...restantes} />;
}
