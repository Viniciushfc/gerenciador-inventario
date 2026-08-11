'use client';

import { Botao, Cartao, EstadoVazio } from '@/modules/shared/ui';

interface PropsDoErro {
  error: Error;
  reset: () => void;
}

export default function ErroDaTela({ error, reset }: PropsDoErro) {
  return (
    <Cartao>
      <EstadoVazio titulo="Algo deu errado" descricao={error.message}>
        <Botao variante="primaria" onClick={reset}>Tentar de novo</Botao>
      </EstadoVazio>
    </Cartao>
  );
}
