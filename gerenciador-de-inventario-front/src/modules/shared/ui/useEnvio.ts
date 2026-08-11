'use client';

import { useCallback, useState } from 'react';

import { mensagemDoErro } from '../http';

interface ResultadoDoEnvio {
  enviar: <T>(acao: () => Promise<T>) => Promise<T | undefined>;
  enviando: boolean;
  erro: string | undefined;
  limparErro: () => void;
}

export function useEnvio(): ResultadoDoEnvio {
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState<string>();

  const enviar = useCallback(async <T,>(acao: () => Promise<T>): Promise<T | undefined> => {
    setEnviando(true);
    setErro(undefined);

    try {
      return await acao();
    } catch (causa) {
      setErro(mensagemDoErro(causa));

      return undefined;
    } finally {
      setEnviando(false);
    }
  }, []);

  const limparErro = useCallback(() => setErro(undefined), []);

  return { enviar, enviando, erro, limparErro };
}
