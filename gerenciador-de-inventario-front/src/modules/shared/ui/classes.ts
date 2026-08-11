export function classes(...valores: Array<string | false | undefined>): string {
  return valores.filter(Boolean).join(' ');
}
