import { ClienteHttp } from './ClienteHttp';

const BACKEND_PADRAO = 'http://localhost:8080';

const rodandoNoServidor = typeof window === 'undefined';

export const api = new ClienteHttp({
  baseUrl: `${rodandoNoServidor ? (process.env.API_URL ?? BACKEND_PADRAO) : ''}/api/v1`,
});
