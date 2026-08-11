---
name: modulo-http
description: Carrega o contexto do cliente HTTP do front (shared/http) antes de qualquer alteração nele. Use ao mexer em chamada de API, tratamento de erro HTTP, interceptador, tempo limite, repetição de requisição, query string, paginação, ou qualquer coisa em src/modules/shared/http.
---

# Módulo `shared/http`

Você vai mexer no único ponto do front que fala com a rede. Todo módulo de domínio depende deste — quebrar aqui quebra tudo em silêncio. Carregue o contexto antes de escrever qualquer linha.

## 1. Leia o spec

```
src/modules/shared/http/spec/SPEC.md
```

Leia inteiro, inclusive a seção **Decisões**. Ela registra o que já foi considerado e rejeitado — se a mudança pedida reabre uma dessas decisões (por exemplo, "vamos usar axios"), isso precisa ser dito explicitamente e o spec atualizado com o novo motivo, não silenciosamente contornado.

Se a mudança toca o formato do que vem do servidor, leia também `docs/CONTRATO-API.md`.

## 2. Fronteiras deste módulo

- Depende só de `shared/domain`.
- **Não conhece** `catalogo`, `movimentacao` nem `reposicao`. Um tipo do inventário aqui — `ItemResumo`, `Urgencia` — significa que o módulo deixou de ser genérico. Esse tipo pertence ao `infrastructure` do módulo dono.
- O mundo externo só enxerga `index.ts`. Se algo novo precisa ser usado de fora, exporte de lá; ninguém importa `./ClienteHttp` direto.

## 3. O que é fácil errar aqui

**Repetir um `POST`.** A regra H-03 existe porque um `POST /movimentacoes` repetido registra a mesma saída duas vezes e corrompe o saldo. Só `GET` repete por padrão. Se você mexer na política de repetição, essa é a primeira coisa a verificar.

**Erro virando valor de retorno.** Regra H-01: falha é `throw`. No instante em que um método devolve `null` ou `{ erro }`, cada chamador precisa lembrar de checar — e um deles vai esquecer.

**`Date` indo como ISO em UTC.** O backend fala `LocalDateTime`, sem fuso. Use `formatarDataHoraLocal`. O bug de `toISOString()` só aparece para quem registra movimentação de madrugada.

**Chamar `.json()` em 204.** `DELETE` responde sem corpo. `lerCorpo` já trata; não contorne.

**Parâmetro vazio na query.** `null` e `undefined` não vão. `nome=` filtra por nome vazio e devolve lista vazia, o que parece "não tem nada cadastrado".

**Tempo limite.** Toda requisição tem prazo (H-08). Ao mexer no `AbortController`, verifique que o sinal externo continua encadeado e que "estourou o tempo" e "quem chamou cancelou" continuam virando erros diferentes — a UI trata os dois de forma oposta.

**Dependência nova.** Este módulo existe justamente para não ter uma. Ver D-01.

## 4. Ao terminar

1. Atualize o `SPEC.md` — regras, seção **Estado**, e uma nova entrada em **Decisões** se você decidiu algo não trivial.
2. Se exportou algo novo, exponha em `index.ts`.
3. `npx tsc --noEmit && npm run lint`.

Se você implementou algo que o spec não descreve, o trabalho não acabou.
