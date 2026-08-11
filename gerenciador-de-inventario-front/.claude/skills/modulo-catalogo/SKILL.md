---
name: modulo-catalogo
description: Carrega o contexto do módulo catalogo do front (telas e chamadas de item e categoria) antes de qualquer alteração nele. Use ao mexer em cadastro, listagem, edição, inativação de item, categoria, unidade de medida, estoque mínimo, ou qualquer coisa em src/modules/catalogo.
---

# Módulo `catalogo` (front)

Você vai mexer no núcleo do sistema: o que existe na casa. Carregue o contexto antes de escrever qualquer linha.

## 1. Leia os specs

```
src/modules/catalogo/spec/SPEC.md          ← este módulo
docs/CONTRATO-API.md                       ← o que o backend responde
```

Do backend, quando a mudança tocar regra de negócio:

```
../gerenciador-de-inventario/src/main/java/com/github/viniciushfc/inventario/catalogo/spec/SPEC.md
../gerenciador-de-inventario/docs/DOMINIO.md
```

O spec do front está marcado **não implementado** e tem uma seção **A decidir antes de implementar**. Passe por ela antes de codar: são perguntas abertas de verdade, não formalidade. Decidiu uma? Escreva a decisão e o motivo no spec — esse é o passo 2 do ciclo SDD.

## 2. Fronteiras deste módulo

- Depende só de `shared`.
- **Não conhece** `movimentacao` nem `reposicao`.
- É consumido por `movimentacao` (seletor de item) — só pelo `index.ts`. Nada de `catalogo/infrastructure/...` sendo importado de fora.
- `ui` e `infrastructure` são privados. `index.ts` exporta `domain` e `application`.

## 3. O que é fácil errar aqui

**A tela dizer "excluir".** `DELETE /itens/{id}` inativa (RN-05); o histórico de movimentações aponta para o item. O rótulo é **inativar**, e a ação é reversível por `PATCH /itens/{id}/reativar`.

**Reimplementar validação do backend como verdade.** Validar no formulário é bom para feedback imediato — mas quem decide é o servidor. Nunca deixe a tela recusar algo que o backend aceita, nem aceitar algo que ele recusa e depois mostrar erro genérico: mostre o `detalhe` que veio no 422.

**`estoqueMinimo = 0` tratado como "não preenchido".** É opt-out explícito da lista de compras. Um item com mínimo zero foi cadastrado só para ter histórico.

**Saldo editável.** `Item.saldo` **nunca** muda por edição de item — só por movimentação. Um campo de saldo no formulário de item é bug de spec, não de código.

**`categoria` na resposta é o nome, mas o request pede `categoriaId`.** Está na seção "A decidir" do spec; não invente um contorno silencioso casando por nome.

**`BigDecimal` como `number`.** Ainda não confirmado se chega como string. Converter cedo perde precisão sem avisar.

## 4. Ao terminar

1. Atualize o `SPEC.md` — camadas implementadas, seção **Estado**, decisões tomadas com o porquê.
2. Se o contrato real do backend divergiu do documentado, corrija `docs/CONTRATO-API.md` na mesma leva.
3. `npx tsc --noEmit && npm run lint && npm run build`.

Se você implementou algo que o spec não descreve, o trabalho não acabou.
