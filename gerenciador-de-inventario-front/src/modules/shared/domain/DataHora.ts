export type DataHoraLocal = string;

export function formatarDataHoraLocal(data: Date): DataHoraLocal {
  const ano = data.getFullYear();
  const mes = doisDigitos(data.getMonth() + 1);
  const dia = doisDigitos(data.getDate());
  const hora = doisDigitos(data.getHours());
  const minuto = doisDigitos(data.getMinutes());
  const segundo = doisDigitos(data.getSeconds());

  return `${ano}-${mes}-${dia}T${hora}:${minuto}:${segundo}`;
}

export function paraData(dataHoraLocal: DataHoraLocal): Date {
  const [data, hora = '00:00:00'] = dataHoraLocal.split('T');
  const [ano, mes, dia] = data.split('-').map(Number);
  const [horas, minutos, segundos] = hora.split(':').map(Number);

  return new Date(ano, mes - 1, dia, horas, minutos, Math.trunc(segundos ?? 0));
}

const formatadorDeExibicao = new Intl.DateTimeFormat('pt-BR', {
  dateStyle: 'short',
  timeStyle: 'short',
});

export function exibirDataHora(dataHoraLocal: DataHoraLocal): string {
  return formatadorDeExibicao.format(paraData(dataHoraLocal));
}

function doisDigitos(numero: number): string {
  return String(numero).padStart(2, '0');
}
