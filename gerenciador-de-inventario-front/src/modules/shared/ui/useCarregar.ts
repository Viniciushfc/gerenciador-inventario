'use client';

import { useCallback, useEffect, useState } from 'react';

import { mensagemDoErro } from '../http';

interface ResultadoDoCarregamento<T> {
  dados: T | undefined;
  carregando: boolean;
  erro: string | undefined;
  recarregar: () => void;
}

interface EstadoInterno<T> {
  chave: string;
  dados?: T;
  erro?: string;
}

export function useCarregar<T>(
    carregar: () => Promise<T>,
    dependencias: ReadonlyArray<unknown>): ResultadoDoCarregamento<T> {
  const [versao, setVersao] = useState(0);
  const [resultado, setResultado] = useState<EstadoInterno<T>>();

  const chave = `${versao}:${JSON.stringify(dependencias)}`;

  useEffect(() => {
    let ativo = true;

    carregar()
        .then((dados) => ativo && setResultado({ chave, dados }))
        .catch((causa) => ativo && setResultado({ chave, erro: mensagemDoErro(causa) }));

    return () => {
      ativo = false;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [chave]);

  const atual = resultado?.chave === chave ? resultado : undefined;

  const recarregar = useCallback(() => setVersao((anterior) => anterior + 1), []);

  return { dados: atual?.dados, carregando: atual === undefined, erro: atual?.erro, recarregar };
}
