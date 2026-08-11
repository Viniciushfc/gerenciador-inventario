const TIPOS_QUE_O_FETCH_JA_ENTENDE = [FormData, Blob, ArrayBuffer, URLSearchParams, ReadableStream];

export interface CorpoSerializado {
  corpo: BodyInit | undefined;
  contentType: string | undefined;
}

export function serializarCorpo(corpo: unknown): CorpoSerializado {
  if (corpo === undefined || corpo === null) {
    return { corpo: undefined, contentType: undefined };
  }

  if (typeof corpo === 'string') {
    return { corpo, contentType: 'text/plain; charset=utf-8' };
  }

  if (TIPOS_QUE_O_FETCH_JA_ENTENDE.some((tipo) => corpo instanceof tipo)) {
    return { corpo: corpo as BodyInit, contentType: undefined };
  }

  return { corpo: JSON.stringify(corpo), contentType: 'application/json' };
}

export async function lerCorpo(resposta: Response): Promise<unknown> {
  if (resposta.status === 204 || resposta.status === 205) {
    return undefined;
  }

  const texto = await resposta.text();

  if (texto.length === 0) {
    return undefined;
  }

  if (!ehJson(resposta)) {
    return texto;
  }

  try {
    return JSON.parse(texto);
  } catch {
    return texto;
  }
}

function ehJson(resposta: Response): boolean {
  return resposta.headers.get('content-type')?.toLowerCase().includes('json') ?? false;
}
