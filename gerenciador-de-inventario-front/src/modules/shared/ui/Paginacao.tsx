import type { Pagina } from '../domain';
import { Botao } from './Botao';
import styles from './Paginacao.module.css';

interface PropsDaPaginacao {
  pagina: Pagina<unknown>;
  aoIrPara: (numeroDaPagina: number) => void;
}

export function Paginacao({ pagina, aoIrPara }: PropsDaPaginacao) {
  if (pagina.totalDePaginas <= 1) {
    return null;
  }

  return (
    <nav className={styles.paginacao} aria-label="Paginação">
      <span className={styles.posicao}>
        Página {pagina.pagina + 1} de {pagina.totalDePaginas} · {pagina.totalDeElementos} registros
      </span>
      <div className={styles.botoes}>
        <Botao compacto disabled={pagina.primeira} onClick={() => aoIrPara(pagina.pagina - 1)}>
          ← Anterior
        </Botao>
        <Botao compacto disabled={pagina.ultima} onClick={() => aoIrPara(pagina.pagina + 1)}>
          Próxima →
        </Botao>
      </div>
    </nav>
  );
}
