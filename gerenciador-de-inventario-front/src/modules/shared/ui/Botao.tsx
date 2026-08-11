import Link from 'next/link';
import type { ButtonHTMLAttributes, ReactNode } from 'react';

import { classes } from './classes';
import styles from './Botao.module.css';

export type VarianteDeBotao = 'primaria' | 'secundaria' | 'perigosa';

const classePorVariante: Record<VarianteDeBotao, string> = {
  primaria: styles.primaria,
  secundaria: styles.secundaria,
  perigosa: styles.perigosa,
};

interface PropsDoBotao extends ButtonHTMLAttributes<HTMLButtonElement> {
  variante?: VarianteDeBotao;
  compacto?: boolean;
}

export function Botao({ variante = 'secundaria', compacto, className, type = 'button', ...restantes }: PropsDoBotao) {
  return (
    <button
      type={type}
      className={classes(styles.botao, classePorVariante[variante], compacto && styles.compacto, className)}
      {...restantes}
    />
  );
}

interface PropsDoLinkBotao {
  href: string;
  variante?: VarianteDeBotao;
  compacto?: boolean;
  children: ReactNode;
}

export function LinkBotao({ href, variante = 'secundaria', compacto, children }: PropsDoLinkBotao) {
  return (
    <Link href={href} className={classes(styles.botao, classePorVariante[variante], compacto && styles.compacto)}>
      {children}
    </Link>
  );
}
