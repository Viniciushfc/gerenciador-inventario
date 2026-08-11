import type { ReactNode } from 'react';

import { Botao } from './Botao';
import styles from './estados.module.css';

interface PropsDoEstadoVazio {
  titulo: string;
  descricao?: string;
  children?: ReactNode;
}

export function EstadoVazio({ titulo, descricao, children }: PropsDoEstadoVazio) {
  return (
    <div className={styles.vazio}>
      <p className={styles.vazioTitulo}>{titulo}</p>
      {descricao && <p className={styles.vazioDescricao}>{descricao}</p>}
      {children && <div className={styles.vazioAcao}>{children}</div>}
    </div>
  );
}

interface PropsDaFaixaDeErro {
  mensagem: string;
  aoTentarDeNovo?: () => void;
}

export function FaixaDeErro({ mensagem, aoTentarDeNovo }: PropsDaFaixaDeErro) {
  return (
    <div role="alert" className={styles.faixaDeErro}>
      <span>{mensagem}</span>
      {aoTentarDeNovo && (
        <Botao compacto onClick={aoTentarDeNovo}>
          Tentar de novo
        </Botao>
      )}
    </div>
  );
}

export function Carregando({ rotulo = 'Carregando…' }: { rotulo?: string }) {
  return (
    <div className={styles.carregando} role="status">
      <span className={styles.girando} aria-hidden />
      {rotulo}
    </div>
  );
}
