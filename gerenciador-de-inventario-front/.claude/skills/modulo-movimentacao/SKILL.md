---
name: modulo-movimentacao
description: Carrega o contexto do módulo movimentacao do front (registrar entrada e saída, extrato) antes de qualquer alteração nele. Use ao mexer em registro de entrada, saída, quantidade, extrato, histórico, saldo resultante, ou qualquer coisa em src/modules/movimentacao.
---

# Módulo `movimentacao` (front)

Você vai mexer na ação mais frequente do sistema — e na única que altera saldo. Carregue o contexto antes de escrever qualquer linha.

## 1. Leia os specs

```
src/modules/movimentacao/spec/SPEC.md
docs/CONTRATO-API.md
../gerenciador-de-inventario/src/main/java/com/github/viniciushfc/inventario/movimentacao/spec/SPEC.md
```

⚠️ **O backend ainda não tem a camada `api` deste módulo.** Os endpoints estão especificados, não implementados. Confirme com o servidor de pé antes de escrever o adapter — implementar contra um contrato que não responde gera código que ninguém consegue verificar.

## 2. Fronteiras deste módulo

- Depende de `shared` e de `catalogo` (escolher o item) — só pelo `index.ts` de `catalogo`.
- **Não conhece** `reposicao`.
- Não é consumido por ninguém.

## 3. O que é fácil errar aqui

**Quantidade negativa.** O sinal mora no **tipo**. Saída de 2 é `SAIDA` + `2`, jamais `-2`. Um campo que aceita negativo na tela é bug de UI, e o backend vai recusar de qualquer jeito.

**Oferecer editar ou apagar.** RN-01: movimentação é imutável, é livro-caixa e não rascunho. Correção é a movimentação inversa. Se a tela tem um botão de editar, o spec foi contrariado.

**Repetir o `POST` sozinho.** Regra M-02 / H-03: falhou, quem decide é a pessoa. Repetição automática registra a mesma saída duas vezes. Não passe `tentativas` para um `POST` sem um motivo escrito no spec.

**Buscar o saldo de novo depois de registrar.** O `201` já traz `saldoResultante`. Um `GET` extra é chamada desperdiçada e janela para mostrar número velho.

**Engolir o 422.** Saldo insuficiente vem com o disponível no `detalhe` ("disponível 3, solicitado 5"). Essa é a mensagem que resolve o problema da pessoa; trocá-la por "erro ao registrar" apaga a única informação útil.

**`dataHora` como ISO em UTC.** É `LocalDateTime`. Nulo significa agora — enviar nulo é legítimo e mais simples que calcular a hora no cliente.

## 4. Ao terminar

1. Atualize o `SPEC.md` — seção **Estado**, decisões tomadas, e as perguntas de "A decidir" que você respondeu.
2. `npx tsc --noEmit && npm run lint && npm run build`.

Se você implementou algo que o spec não descreve, o trabalho não acabou.
