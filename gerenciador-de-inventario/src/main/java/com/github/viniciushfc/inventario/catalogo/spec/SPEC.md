# Módulo `catalogo`

> O que existe na casa. Este é o núcleo do sistema — os outros módulos giram em torno dele.

## Propósito

Manter o cadastro de itens e categorias, e ser o **dono do saldo**. Nenhum outro módulo escreve `Item.saldo` diretamente; quem quiser alterar passa pelo caso de uso publicado aqui.

## Fronteira

**Depende de:** `shared`.
**É dependido por:** `movimentacao`, `reposicao`.
**Não conhece:** `movimentacao`, `reposicao`. Se precisar conhecer, o design está invertido.

### API pública (o que outros módulos podem importar)

Somente `catalogo.application`:

```java
public interface CatalogoApi {
    ItemResumo buscarItem(UUID itemId);                        // lança RecursoNaoEncontrado
    Map<UUID, ItemResumo> buscarItens(Collection<UUID> ids);   // lote; ids ausentes não lançam
    ItemResumo ajustarSaldo(UUID itemId, BigDecimal delta);    // delta assinado
    List<ItemResumo> listarItensAbaixoDoMinimo();
}
```

Dois ajustes feitos durante a implementação:

- **`buscarItens` em lote** — a listagem de movimentações precisa resolver o nome de um item por linha. Um `buscarItem` por linha é N+1; o lote resolve a página inteira em uma consulta.
- **`ajustarSaldo` devolve `ItemResumo`** em vez de `void` — quem registra a movimentação precisa do saldo resultante para a resposta, e devolvê-lo evita uma segunda ida ao catálogo dentro da mesma transação.

**`ItemResumo`** é um `record` em `application` — a projeção que o catálogo escolhe mostrar ao mundo:
```java
record ItemResumo(UUID identificador, String nome, String categoria,
                  UnidadeMedida unidadeMedida, BigDecimal saldo,
                  BigDecimal estoqueMinimo, boolean ativo) {}
```

Outros módulos **nunca** recebem `Item`. A entidade é privada — expô-la deixaria qualquer módulo mutar o agregado por fora das regras.

## Modelo (`domain`)

**`Item`**

| Campo | Tipo | Invariante |
|---|---|---|
| `nome` | String | obrigatório, único (case-insensitive), 2–120 |
| `categoria` | `Categoria` | obrigatório, `@ManyToOne` |
| `unidadeMedida` | `UnidadeMedida` | obrigatório |
| `saldo` | BigDecimal | **nunca negativo**, inicia em 0, escala 3 |
| `estoqueMinimo` | BigDecimal | ≥ 0, escala 3 |
| `ativo` | boolean | inicia `true` |

O invariante do saldo é protegido **pela própria entidade**, não pelo service:

```java
public void ajustarSaldo(BigDecimal delta) {
    BigDecimal novo = this.saldo.add(delta);
    if (novo.signum() < 0) {
        throw new SaldoInsuficienteException(nome, saldo, delta.abs());
    }
    this.saldo = novo;
}
```

Regra vale independente de quem chama — REST, importação em lote, migração. Deixar isso no service significaria repetir em cada caminho de entrada e esquecer em um deles.

**`Categoria`**

| Campo | Tipo | Invariante |
|---|---|---|
| `nome` | String | obrigatório, único (case-insensitive), 2–60 |
| `descricao` | String | opcional, ≤ 255 |

**`UnidadeMedida`** — vive em `shared.domain`, não aqui. É vocabulário de todos os módulos: `catalogo` armazena, `movimentacao` valida contra, `reposicao` exibe. Se ficasse em `catalogo.domain`, `reposicao` precisaria importar o interno do catálogo pra montar a lista — a fronteira quebraria por um enum.

## Casos de uso (`application`)

| Caso de uso | Regra |
|---|---|
| `CadastrarItem` | nome único; categoria deve existir; saldo inicia em 0 |
| `AtualizarItem` | não altera saldo — saldo só muda por movimentação |
| `InativarItem` | `ativo = false`; nunca `DELETE` físico (RN-05) |
| `ReativarItem` | `ativo = true` |
| `ListarItens` | paginado; filtro por categoria, ativo e trecho do nome |
| `BuscarItem` | por `identificador` |
| `AjustarSaldo` | delta assinado; delega o invariante a `Item` |
| `CadastrarCategoria` | nome único |
| `AtualizarCategoria` | |
| `RemoverCategoria` | bloqueia se houver item vinculado (RN-07) |
| `ListarCategorias` | |

## Regras

**C-01 — Nome de item é único, ignorando maiúsculas e acentuação.**
"Arroz" e "arroz" são o mesmo item. Duplicata fragmenta o saldo e quebra a lista de compras.

**C-02 — `saldo` não é editável por `AtualizarItem`.**
Saldo só muda por movimentação, para que o histórico sempre explique o número atual. Editar direto criaria um saldo sem rastro.

**C-03 — Item inativo não aparece em listagens padrão nem na reposição.**
Só com filtro explícito `ativo=false`.

**C-04 — `estoqueMinimo = 0` significa "não me avise".**
O item existe no catálogo mas nunca entra na lista de compras.

**C-05 — Categoria com item vinculado não é removida.**
Erro 422 informando quantos itens dependem dela.

## API REST (`api`)

```
GET    /api/v1/itens?categoria=&ativo=&nome=&page=&size=
GET    /api/v1/itens/{identificador}
POST   /api/v1/itens
PUT    /api/v1/itens/{identificador}
DELETE /api/v1/itens/{identificador}        -> inativação lógica
PATCH  /api/v1/itens/{identificador}/reativar

GET    /api/v1/categorias?page=&size=&sort=       -> Page, ordem padrão: nome
POST   /api/v1/categorias
PUT    /api/v1/categorias/{identificador}
DELETE /api/v1/categorias/{identificador}
```

`DELETE` retornando inativação é deliberado: mantém a semântica REST esperada pelo cliente sem quebrar RN-05.

## Decisões

**D-01 — O saldo mora no `Item`, não no módulo de movimentação.**
Saldo é atributo do item; movimentação é o livro-caixa que o altera. Colocar o saldo em `movimentacao` obrigaria `reposicao` a depender de dois módulos pra responder uma pergunta sobre um item só.

**D-02 — Saldo materializado, não somado a cada consulta.**
`SUM` sobre o histórico a cada leitura é correto e fica lento conforme o histórico cresce — e a lista de reposição é a tela mais consultada do sistema. O cache é mantido na mesma transação da movimentação (RN-03/RN-04), então não diverge.

**D-03 — `BigDecimal`, não `double`.**
Aritmética binária de ponto flutuante erra em decimal: `0.1 + 0.2 != 0.3`. Saldo acumula operações; o erro se propaga.

**D-04 — Categoria é entidade, não enum.**
*Considerado enum* (mais simples, sem CRUD). Rejeitado: a pessoa que usa quer criar "Pet" ou "Bebê" sem recompilar. O custo é um CRUD trivial.

**D-05 — Sem múltiplos locais de armazenamento.**
Fora de escopo (ver `docs/DOMINIO.md`). Quando entrar, `saldo` deixa de ser campo de `Item` e vira `SaldoPorLocal` — a `CatalogoApi` absorve a mudança sem que os outros módulos percebam.

## Estado

- [x] `Categoria` + `Normalizador` (nome único sem acento/caixa)
- [x] `Item` com invariante de saldo
- [x] Ports `ItemRepositorio` / `CategoriaRepositorio` + adapters JPA
- [x] `ItemService` — cadastrar, atualizar, inativar, reativar, listar com filtro
- [x] `CategoriaService` — cadastrar, atualizar, remover (com guarda C-05), listar
- [x] `CatalogoApi`
- [x] `ItemController` + `CategoriaController` + requests validados
- [x] `ItemTest` — 13 testes de invariante
