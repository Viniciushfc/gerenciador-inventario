import type { ReactNode } from 'react';

import { classes } from './classes';
import styles from './Badge.module.css';

export type TomDoBadge = 'perigo' | 'alerta' | 'informacao' | 'sucesso' | 'ciano' | 'neutro';

const classePorTom: Record<TomDoBadge, string> = {
  perigo: styles.perigo,
  alerta: styles.alerta,
  informacao: styles.informacao,
  sucesso: styles.sucesso,
  ciano: styles.ciano,
  neutro: styles.neutro,
};

interface PropsDoBadge {
  tom: TomDoBadge;
  comPonto?: boolean;
  children: ReactNode;
}

export function Badge({ tom, comPonto, children }: PropsDoBadge) {
  return (
    <span className={classes(styles.badge, classePorTom[tom], comPonto && styles.comPonto)}>
      {children}
    </span>
  );
}
