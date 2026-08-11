---
name: novo-modulo
description: Guia a criação de um módulo novo no front, com spec, camadas, fronteira pública e skill própria. Use ao adicionar um assunto novo ao sistema (por exemplo financeiro, lote, acesso) que não cabe em catalogo, movimentacao nem reposicao.
---

# Novo módulo no front

Um módulo novo é uma fronteira nova. Fronteira barata de criar hoje é cara de desfazer depois — então a primeira pergunta não é "onde ponho os arquivos".

## 1. Antes de criar: isto é mesmo um módulo?

Um módulo se justifica quando o assunto tem **vocabulário próprio** e **muda por motivo próprio**. Se ele só existe porque a pasta de outro módulo ficou grande, não é módulo — é organização interna.

Três perguntas:

1. O assunto aparece em `../gerenciador-de-inventario/docs/DOMINIO.md`, inclusive na seção **Fora de escopo**? Um módulo no front que não existe no backend é sinal de que a fronteira foi inventada aqui.
2. Dá para nomeá-lo com uma palavra do domínio, sem `-manager`, `-utils` ou `-common`?
3. Ele sobreviveria se um dos módulos existentes fosse apagado?

Se a resposta for "é uma tela nova de algo que já existe", ela pertence ao módulo dono. Pare aqui.

## 2. Leia antes de escrever

```
docs/ARQUITETURA.md      ← a regra de dependência e o grafo entre módulos
docs/CONTRATO-API.md     ← o que o backend oferece
```

E o `spec/SPEC.md` de um módulo existente como referência de formato — `catalogo` para um módulo de escrita, `reposicao` para um de leitura.

## 3. Crie o spec primeiro

```
src/modules/<nome>/spec/SPEC.md
```

Antes de qualquer `.ts`. O spec responde, nesta ordem:

- **Propósito** — uma frase. Se precisar de um parágrafo, o módulo faz coisa demais.
- **Fronteira** — depende de quem, é dependido por quem, **não conhece** quem. A terceira linha é a que mais importa.
- **Contrato com o backend** — endpoints e formatos, com o estado real (implementado × só especificado).
- **Regras** — numeradas (`X-01`), cada uma com o motivo.
- **Decisões** — inclusive o que foi considerado e **rejeitado**, com o porquê. É o que evita refazer discussão encerrada.
- **Estado** — o que existe e o que falta, honestamente.

## 4. Estrutura

```
src/modules/<nome>/
├── spec/SPEC.md
├── domain/            tipos e regras puras — sem React, sem fetch
├── application/       casos de uso
├── infrastructure/    adapter HTTP (usa shared/http)
├── ui/                componentes React
└── index.ts           fronteira pública: re-exporta domain e application
```

`infrastructure` e `ui` são privados. Se outro módulo precisa de algo deles, ou o algo está na camada errada, ou a dependência não deveria existir.

## 5. Verifique o grafo

Desenhe a seta nova em `docs/ARQUITETURA.md`. Se ela fecha um ciclo, o design está errado — e a saída não é "importa só esse tipinho": é inverter a dependência (o módulo de baixo publica o que o de cima precisa) ou extrair para `shared`.

Lembre: `shared` **não conhece módulo nenhum**. Colocar algo lá para escapar de um ciclo é esconder o ciclo, não resolvê-lo.

## 6. Crie a skill do módulo

```
.claude/skills/modulo-<nome>/SKILL.md
```

Mesmo formato das existentes: frontmatter com `name` e `description` (dizendo **quando** usar, com as palavras que a pessoa realmente digita), depois **leia o spec**, **fronteiras**, **o que é fácil errar aqui**, **ao terminar**.

A seção "o que é fácil errar" é a que se paga. Ela é escrita depois do primeiro erro cometido — volte e acrescente quando acontecer.

## 7. Registre

1. Módulo novo em `docs/ARQUITETURA.md` (árvore e grafo).
2. Skill nova na lista do `CLAUDE.md`.
3. `npx tsc --noEmit && npm run lint && npm run build`.
