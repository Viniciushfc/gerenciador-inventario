# Módulo `reposicao` (front)

> O que falta comprar. É a razão de existir do sistema.

> ⚠️ No backend, `reposicao` tem **apenas o spec** — nenhuma linha de código. `/reposicao` não responde hoje.

## Propósito

Responder a pergunta que motivou o projeto: **o que preciso comprar?** É a tela que se abre na porta do mercado, com o celular na mão — e por isso é a rota `/`.

## Fronteira

**Depende de:** `shared`.
**É dependido por:** ninguém.
**Não conhece:** `catalogo` nem `movimentacao` — consome um read model pronto.

**Somente leitura.** Nenhum `POST`, `PUT` ou `DELETE`.

## Contrato com o backend

```
GET /reposicao                    → ListaDeCompras   (agrupada por categoria)
GET /reposicao?urgencia=CRITICA   → ListaDeCompras   (só o que acabou)
GET /reposicao/resumo             → contagens
```

| Urgência | Condição | Token de cor |
|---|---|---|
| `CRITICA` | `saldoAtual == 0` | `--danger` |
| `ALTA` | `saldoAtual <= estoqueMinimo * 0.5` | `--warning` |
| `NORMAL` | `saldoAtual < estoqueMinimo` | `--info` |

Cor nunca é o único sinal: o badge escreve a urgência. Esta lista é lida com pressa, e daltonismo vermelho-verde é comum.

## Camadas

| Camada | Conteúdo |
|---|---|
| `domain` | `ItemParaRepor`, `GrupoPorCategoria`, `ListaDeCompras`, `Urgencia`, `contarPorUrgencia` |
| `application` | a porta `ReposicaoApi` |
| `infrastructure` | `ReposicaoHttp` |
| `ui` | `ListaDeComprasView` |

## Regras

**R-01 — A ordem vem do backend e não é reordenada aqui.**
Categorias em ordem alfabética; dentro do grupo, urgência desc e depois nome asc. Não é estética: a lista é lida caminhando pelos corredores, e o mais urgente primeiro garante que, se faltar tempo, o que importa já foi pego.

**R-02 — Urgência e quantidade sugerida nunca são recalculadas no front.**
O backend classifica e calcula. Repetir a conta aqui cria duas verdades que divergem no dia em que o limiar mudar.

**R-03 — Esta tela é usada em pé, com uma mão, no mercado.**
Caixa de marcação de 24px, quantidade em destaque, nada que dependa de hover. É a única tela do sistema com esse requisito explícito — as outras são de mesa.

**R-04 — Lista vazia não é estado de erro.**
"Nada a comprar" é a melhor resposta possível e tem tela própria, distinta de "nada nessa urgência" (que aparece quando o filtro esconde tudo e sugere trocá-lo).

## Decisões

**R-D-01 — "Já peguei" é estado local da tela, não vai ao backend.**
*A pergunta estava aberta no spec anterior.* Marcar não altera saldo: quem estava sem arroz continua sem arroz até a compra ser registrada como `ENTRADA`. Persistir isso exigiria uma entidade nova ("carrinho") para um risco pequeno — recarregar a página perde as marcas. Se um dia incomodar, `sessionStorage` resolve sem tocar no backend.
*O caminho natural é registrar as entradas ao voltar do mercado; o extrato é o histórico de verdade.*

**R-D-02 — Esta é a rota `/`.**
É a pergunta que motivou o projeto. Abrir o app em qualquer outra tela seria enterrar o motivo dele existir.

**R-D-03 — O filtro "Crítica e alta" combina duas urgências.**
`?urgencia=ALTA` no backend traz o que é **pelo menos** alta, incluindo crítica — é a leitura útil ("o que não pode faltar"), e o rótulo na tela diz isso em vez de repetir o nome do enum.

**R-D-04 — Sem funcionamento offline.**
*Considerado, já que o mercado tem sinal ruim.* Rejeitado por ora: exigiria cache e uma decisão sobre invalidação, e uma lista desatualizada no mercado é pior que uma lista que não carrega — ela mente sem avisar.

## Estado

| Peça | Situação |
|---|---|
| `domain`, `application`, `infrastructure`, `ui` | implementado |
| Tela `/` | implementada e renderizada contra backend falso |
| **Endpoint real** | **não existe** — `reposicao` não tem código no backend |
| `GET /reposicao/resumo` | **não usado** — as contagens são derivadas da lista já carregada por `contarPorUrgencia`, sem segunda chamada. O endpoint se justifica se um dia houver um resumo fora desta tela |
