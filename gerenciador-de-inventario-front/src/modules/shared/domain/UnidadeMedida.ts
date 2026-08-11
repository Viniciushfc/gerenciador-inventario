export const UNIDADES_DE_MEDIDA = ['UNIDADE', 'KG', 'GRAMA', 'LITRO', 'MILILITRO', 'PACOTE'] as const;

export type UnidadeMedida = (typeof UNIDADES_DE_MEDIDA)[number];

const SIMBOLOS: Record<UnidadeMedida, string> = {
  UNIDADE: 'un',
  KG: 'kg',
  GRAMA: 'g',
  LITRO: 'L',
  MILILITRO: 'mL',
  PACOTE: 'pct',
};

export function simboloDa(unidade: UnidadeMedida): string {
  return SIMBOLOS[unidade];
}
