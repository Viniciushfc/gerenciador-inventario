---
name: modulo-catalogo
description: Carrega o contexto do módulo catalogo (itens, categorias e saldo) antes de qualquer alteração nele. Use ao criar, alterar ou revisar item, categoria, unidade de medida, estoque mínimo, saldo, ou qualquer coisa em com.github.viniciushfc.inventario.catalogo.
---

# Módulo `catalogo`

Você vai mexer no núcleo do sistema. Antes de escrever qualquer linha, carregue o contexto.

## 1. Leia o spec

```
src/main/java/com/github/viniciushfc/inventario/catalogo/spec/SPEC.md
```

Leia inteiro, inclusive a seção **Decisões**. Ela registra o que já foi considerado e rejeitado — se a mudança pedida reabre uma dessas decisões, isso precisa ser dito explicitamente e o spec atualizado com o novo motivo, não silenciosamente contornado.

Se a mudança cruza fronteira, leia também `docs/DOMINIO.md` e o spec do módulo vizinho.

## 2. Fronteiras deste módulo

- Depende só de `shared`.
- **Não conhece** `movimentacao` nem `reposicao`. Um `import` desses aqui é erro de design, não descuido.
- O mundo externo só enxerga `catalogo.application` — `CatalogoApi` e `ItemResumo`.
- `Item` e `Categoria` são privados do módulo. Nunca retorne a entidade para fora.

## 3. O que é fácil errar aqui

**O saldo é sagrado.** `Item.saldo` só muda por `Item.ajustarSaldo(delta)`, e o invariante "nunca negativo" vive **dentro da entidade**. Se você se pegar validando saldo em um service, pare: a regra está no lugar errado e vai ser esquecida no próximo caminho de entrada.

**`AtualizarItem` não toca no saldo.** Nunca. Saldo só muda por movimentação, senão o histórico deixa de explicar o número atual (regra C-02).

**Exclusão é lógica.** `DELETE` inativa. Movimentações antigas apontam pro item; apagar de verdade quebra o histórico (RN-05).

**`BigDecimal`, nunca `double`.** Escala 3.

**Nome é único ignorando caixa e acento.** Duplicata fragmenta o saldo e quebra a lista de compras.

## 4. Ao terminar

1. Atualize o `SPEC.md` — modelo, regras, seção **Estado**, e uma nova entrada em **Decisões** se você decidiu algo não trivial.
2. Cada regra nova tem teste que a nomeia: `naoDevePermitirSaldoNegativo()`.
3. `./mvnw test` — o teste de arquitetura precisa passar.

Se você implementou algo que o spec não descreve, o trabalho não acabou.
