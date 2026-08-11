---
name: modulo-reposicao
description: Carrega o contexto do módulo reposicao (lista de compras e urgência) antes de qualquer alteração nele. Use ao criar, alterar ou revisar lista de compras, itens em falta, urgência, quantidade sugerida, ou qualquer coisa em com.github.viniciushfc.inventario.reposicao.
---

# Módulo `reposicao`

A razão de existir do sistema: responder "o que preciso comprar?". Antes de escrever qualquer linha, carregue o contexto.

## 1. Leia o spec

```
src/main/java/com/github/viniciushfc/inventario/reposicao/spec/SPEC.md
```

Leia inteiro, inclusive **Decisões**. A D-01 explica por que este módulo existe separado de `catalogo` — é a aposta arquitetural do projeto, e vale entender antes de propor fundir os dois.

## 2. Fronteiras deste módulo

- Depende de `shared` e de `catalogo` via `CatalogoApi`, **somente leitura**.
- **Não escreve nada.** Sem entidade, sem repositório, sem tabela, sem migration. Se a mudança pedida exige persistir algo aqui, isso é um módulo novo (ex.: `sessao-de-compra`), não uma extensão deste.
- Não conhece `movimentacao`. Consulta saldo, não histórico.

## 3. O que é fácil errar aqui

**Tudo é derivado.** `Urgencia` e `quantidadeSugerida` são calculados a cada consulta, nunca armazenados. Campo persistido precisaria ser recalculado a cada movimentação e divergiria na primeira que escapasse.

**Sem cache.** R-04. Uma lista salva desatualiza na próxima movimentação, e lista de compras errada é pior que nenhuma.

**`estoqueMinimo = 0` é opt-out, não "sempre repor".** Item com mínimo zero nunca entra na lista. Inverter isso enche a lista de coisa que ninguém pediu.

**A ordenação é requisito, não estética.** Agrupado por categoria (segue os corredores do mercado), urgência decrescente dentro do grupo (se faltar tempo, o importante já foi pego).

**Lista vazia é `200`, não `404`.** "Não falta nada" é resposta útil.

**Fronteiras de urgência:**
| `CRITICA` | `saldo == 0` |
| `ALTA` | `saldo <= minimo * 0.5` |
| `NORMAL` | `saldo < minimo` |

Comparação de `BigDecimal` com `compareTo`, nunca `equals` — `equals` considera a escala, e `5.0` não é `equals` a `5.00`.

## 4. Ao terminar

1. Atualize o `SPEC.md` — regras, seção **Estado**, e **Decisões** se decidiu algo não trivial.
2. Testes obrigatórios: cada fronteira de urgência, `estoqueMinimo = 0`, item inativo, lista vazia, agrupamento e ordenação.
3. `./mvnw test`.

Se você implementou algo que o spec não descreve, o trabalho não acabou.
