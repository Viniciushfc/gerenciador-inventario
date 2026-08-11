---
name: modulo-movimentacao
description: Carrega o contexto do módulo movimentacao (entradas, saídas e extrato) antes de qualquer alteração nele. Use ao criar, alterar ou revisar registro de entrada, saída, extrato, histórico, ou qualquer coisa em com.github.viniciushfc.inventario.movimentacao.
---

# Módulo `movimentacao`

O livro-caixa do inventário. Antes de escrever qualquer linha, carregue o contexto.

## 1. Leia o spec

```
src/main/java/com/github/viniciushfc/inventario/movimentacao/spec/SPEC.md
```

Leia inteiro, inclusive **Decisões** — em especial a D-02, que explica por que a chamada a `catalogo` é síncrona e não por evento. Reabrir isso exige justificar a consistência eventual.

Como este módulo depende de `catalogo`, leia também a seção **API pública** do
`src/main/java/com/github/viniciushfc/inventario/catalogo/spec/SPEC.md`.

## 2. Fronteiras deste módulo

- Depende de `shared` e de `catalogo` **exclusivamente via `CatalogoApi`**.
- Nunca importe `catalogo.domain.Item`, `catalogo.infrastructure.*` ou `catalogo.api.*`.
- `Movimentacao.itemId` é um `UUID` solto, **não** um `@ManyToOne`. Relacionamento JPA entre módulos transforma a fronteira em decoração.
- Não conhece `reposicao`.

## 3. O que é fácil errar aqui

**Atomicidade.** Registro da movimentação e ajuste de saldo vivem na **mesma** `@Transactional`. Metade acontecer é o pior estado possível do sistema.

**Ordem das operações.** Ajusta o saldo **primeiro**, persiste o registro depois. Assim uma saída maior que o saldo aborta antes de deixar registro órfão.

**Sinal.** Quantidade é sempre positiva; o sentido vem de `TipoMovimentacao`. Se você escrever `if (tipo == SAIDA) quantidade.negate()` em um caso de uso, o sinal está no lugar errado — ele mora no enum, via `tipo.aplicarA(quantidade)`. Esse `if` espalhado é a origem clássica do bug de sinal invertido.

**Imutabilidade.** Sem `PUT`, sem `DELETE`. Correção é movimentação inversa. Se um pedido exigir editar movimentação, isso contradiz M-01 — levante a contradição antes de implementar.

**Item inativo não recebe movimentação.** Entrada e saída, ambas rejeitadas.

**Saldo insuficiente não é validado aqui.** Quem rejeita é `Item.ajustarSaldo` no `catalogo`. Aqui só se traduz a exceção pra HTTP, com o saldo disponível no `detalhe` do erro.

## 4. Ao terminar

1. Atualize o `SPEC.md` — fluxo, regras, seção **Estado**, e **Decisões** se decidiu algo não trivial.
2. Testes obrigatórios: saldo insuficiente, item inativo, quantidade zero, data futura, e **atomicidade** (falha no ajuste não deixa registro).
3. `./mvnw test`.

Se você implementou algo que o spec não descreve, o trabalho não acabou.
