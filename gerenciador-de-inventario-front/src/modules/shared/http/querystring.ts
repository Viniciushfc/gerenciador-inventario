import { formatarDataHoraLocal } from '../domain/DataHora';
import type { ParametrosDeConsulta, ValorDeParametro } from './tipos';

export function montarQueryString(parametros?: ParametrosDeConsulta): string {
  if (!parametros) {
    return '';
  }

  const busca = new URLSearchParams();

  for (const [chave, valor] of Object.entries(parametros)) {
    if (Array.isArray(valor)) {
      valor.forEach((item) => acrescentar(busca, chave, item));
    } else {
      acrescentar(busca, chave, valor);
    }
  }

  const query = busca.toString();

  return query ? `?${query}` : '';
}

function acrescentar(busca: URLSearchParams, chave: string, valor: ValorDeParametro): void {
  if (valor === null || valor === undefined) {
    return;
  }

  busca.append(chave, valor instanceof Date ? formatarDataHoraLocal(valor) : String(valor));
}
