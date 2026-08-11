'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';

import { classes } from '@/modules/shared/ui';

import styles from './layout.module.css';

const DESTINOS = [
  { href: '/', rotulo: 'Lista de compras' },
  { href: '/itens', rotulo: 'Itens' },
  { href: '/categorias', rotulo: 'Categorias' },
  { href: '/movimentacoes', rotulo: 'Movimentações' },
] as const;

export function Navegacao() {
  const caminho = usePathname();

  function ativo(href: string): boolean {
    return href === '/' ? caminho === '/' : caminho.startsWith(href);
  }

  return (
    <nav className={styles.navegacao} aria-label="Navegação principal">
      {DESTINOS.map((destino) => (
        <Link
          key={destino.href}
          href={destino.href}
          className={classes(styles.link, ativo(destino.href) && styles.linkAtivo)}
          aria-current={ativo(destino.href) ? 'page' : undefined}>
          {destino.rotulo}
        </Link>
      ))}
    </nav>
  );
}
