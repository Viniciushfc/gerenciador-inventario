# Módulo `catalogo` (front)

> O que existe na casa: itens e categorias.

## Propósito

Cadastrar, listar, editar e inativar itens e categorias. É o módulo onde a pessoa passa mais tempo digitando, e o único que escreve no catálogo.

## Fronteira

**Depende de:** `shared`.
**É dependido por:** `movimentacao` (seletor de item), pelo `index.ts`.
**Não conhece:** `movimentacao` nem `reposicao`.

## Contrato com o backend

```
GET    /itens?categoria=&ativo=&nome=&page=&size=&sort=   → Page<ItemResumo>
GET    /itens/{identificador}                             → ItemResumo
POST   /itens                                             → 201 ItemResumo
PUT    /itens/{identificador}                             → ItemResumo
DELETE /itens/{identificador}                             → 204   (inativação lógica)
PATCH  /itens/{identificador}/reativar                    → ItemResumo

GET    /categorias?page=&size=&sort=                      → Page<CategoriaResumo>
POST   /categorias                                        → 201 CategoriaResumo
PUT    /categorias/{identificador}                        → CategoriaResumo
DELETE /categorias/{identificador}                        → 204
```

## Camadas

| Camada | Conteúdo |
|---|---|
| `domain` | `Item`, `Categoria`, `DadosDoItem`, `DadosDaCategoria`, `FiltroDeItens`, `abaixoDoMinimo` |
| `application` | a porta `CatalogoApi` — o que a UI pode pedir, sem saber que HTTP existe |
| `infrastructure` | `CatalogoHttp`: implementa a porta, normaliza `Pagina` e `BigDecimal` |
| `ui` | `TabelaDeItens`, `FormularioDeItem`, `PainelDeCategorias` |

`index.ts` é a fronteira **e** o composition root: exporta a instância já ligada ao adapter, tipada por `CatalogoApi` e nunca pela classe.

## Telas

| Rota | Componente | O que faz |
|---|---|---|
| `/itens` | `TabelaDeItens` | lista com busca por nome, filtro de categoria e de situação, paginação, inativar/reativar na linha |
| `/itens/novo` | `FormularioDeItem` | cadastro |
| `/itens/[identificador]/editar` | `FormularioDeItem` | edição |
| `/categorias` | `PainelDeCategorias` | formulário e lista na mesma tela — são poucas e sempre editadas em lote |

## Regras

**C-F-01 — A tela diz "inativar", nunca "excluir".**
`DELETE` inativa (RN-05); o histórico de movimentações aponta para o item. A ação é reversível por "Reativar", e o filtro de situação deixa ver os inativos.

**C-F-02 — O formulário casa categoria por nome para descobrir o id.**
A resposta traz o **nome** da categoria; o request pede `categoriaId`. O casamento é seguro porque nome de categoria é único no backend. É contorno, e está registrado como tal: a correção certa é o `ItemResumo` passar a trazer `categoriaId` — mudança de spec **do backend**.

**C-F-03 — Saldo nunca é editável.**
Não existe campo de saldo no formulário. A tela de edição mostra o saldo atual como texto, com a razão ao lado: saldo só muda por movimentação.

**C-F-04 — Sem categoria, não há cadastro de item.**
Com a lista de categorias vazia, o formulário não é exibido; no lugar vai a explicação e o atalho para criar a primeira. Um `<select>` vazio deixaria a pessoa presa sem dizer por quê.

**C-F-05 — Remover categoria pede confirmação no próprio botão.**
O primeiro clique troca o rótulo para "Confirmar remoção?", o segundo remove. Sem `confirm()` do navegador, que trava a página. Se a categoria tiver itens, o backend recusa com 422 (RN-07) e a mensagem dele aparece na faixa de erro.

**C-F-06 — `abaixoDoMinimo` é só exibição.**
A coluna "Situação" mostra um binário. A classificação de urgência (`CRITICA`/`ALTA`/`NORMAL`) continua sendo do backend, em `reposicao` — aqui não se repete a conta.

## Decisões

**C-D-01 — A busca por nome só dispara no submit.**
*Considerado buscar a cada tecla, com debounce.* Rejeitado por ora: exigiria cancelamento de requisição em voo e um `debounce` próprio, para um catálogo doméstico de dezenas de itens. Os filtros de categoria e situação, esses sim, disparam na hora — são um clique, não uma digitação.

**C-D-02 — `ativo=true` é o padrão da listagem.**
Item inativo é algo que a casa deixou de consumir; vê-lo por padrão seria ruído. O filtro deixa alcançá-lo em um clique.

**C-D-03 — Categorias em tela única, itens em telas separadas.**
Categoria tem dois campos e é criada em rajada. Item tem quatro campos, validação e consequências — merece uma tela própria, com URL própria para voltar.

**C-D-04 — `listarCategorias` devolve a lista inteira, e não uma `Pagina`.**
`GET /categorias` é paginado no backend (`@PageableDefault(sort = "nome")`, `size` 10) — este spec afirmava que devolvia um array, e o adapter chamava `.map` no envelope da página. Os três consumidores querem a lista toda: dois `<select>` e o painel de categorias. Uma categoria fora da primeira página viraria uma opção que simplesmente não existe na tela.
O adapter pede **uma** página de tamanho 200 e devolve o `conteudo`. *Considerado expor `Pagina<Categoria>` até a UI:* rejeitado — paginar um `<select>` de categorias de uma casa é complexidade sem uso. *Considerado varrer todas as páginas em laço:* rejeitado pelo mesmo motivo, e porque esconderia N requisições atrás de uma chamada. Se o inventário passar de 200 categorias, a decisão muda — e aí a paginação sobe para a UI.

## Estado

| Peça | Situação |
|---|---|
| `domain`, `application`, `infrastructure`, `ui` | implementado |
| Telas de item e categoria | implementadas |
| Verificação | endpoints de `/itens` e `/categorias` conferidos contra o servidor Java real em 05/08/2026; telas de item exercitadas no navegador |
| `BigDecimal`: string ou número? | **confirmado: número** (`5.000` no JSON). O adapter continua normalizando para string — ver C-D-05 |
| `categoriaId` no `ItemResumo` | **pendente no backend** — ver C-F-02 |

**C-D-05 — o adapter continua convertendo `BigDecimal` para string, mesmo confirmado como número.**
O JSON traz `saldo: 5.000` — número. Guardar como `string` mantém `ValorDecimal` com um formato só em toda a UI e preserva a casa decimal que o `number` do JS descarta ao imprimir. A conversão está num lugar só (`paraItem`); trocar depois é trocar uma função.
