export type ValorDecimal = string;

const formatador = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 3 });

export function formatarDecimal(valor: ValorDecimal | number): string {
  const numero = typeof valor === 'number' ? valor : Number(valor);

  return Number.isFinite(numero) ? formatador.format(numero) : String(valor);
}

export function decimalMenorQue(valor: ValorDecimal, outro: ValorDecimal): boolean {
  return Number(valor) < Number(outro);
}

export function decimalMaiorQueZero(valor: ValorDecimal): boolean {
  return Number(valor) > 0;
}
