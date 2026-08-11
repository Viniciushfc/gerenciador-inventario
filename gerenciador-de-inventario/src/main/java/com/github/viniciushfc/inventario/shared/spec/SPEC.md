# Módulo `shared`

> Kernel comum. Não é um módulo de domínio — é o que todos os módulos herdam.

## Propósito

Concentrar o que é genuinamente comum a todos os módulos: identidade, auditoria temporal, tratamento de erro e contratos base de CRUD.

**Critério de entrada:** algo só entra em `shared` quando já está duplicado em **dois ou mais** módulos e a duplicação não é coincidência. Antecipar reuso é como `shared` vira o depósito de tudo que ninguém sabe onde colocar.

## Fronteira

`shared` **não conhece módulo nenhum**. Se aparecer um `import ...inventario.catalogo...` aqui, o design inverteu e o teste de arquitetura quebra.

## Conteúdo

### `domain`

**`AbstractEntity`** — `@MappedSuperclass`
| Campo | Regra |
|---|---|
| `identificador` | UUID, chave de negócio exposta na API |
| `createdAt` | preenchido em `@PrePersist` |
| `updatedAt` | preenchido em `@PreUpdate` |

**`UnidadeMedida`** — enum: `UNIDADE`, `KG`, `GRAMA`, `LITRO`, `MILILITRO`, `PACOTE`.

Mora aqui, e não em `catalogo`, porque é vocabulário dos três módulos de domínio: `catalogo` armazena, `movimentacao` valida contra, `reposicao` exibe na lista. Se ficasse em `catalogo.domain`, `reposicao` teria que importar o interno do catálogo — a fronteira cairia por causa de um enum. É o caso legítimo do critério de entrada: já está em uso por mais de um módulo, e não por antecipação.

**`DomainException`** — base das exceções de regra de negócio. Distinta de erro técnico: `DomainException` vira HTTP 4xx, qualquer outra vira 500.

**`RecursoNaoEncontradoException`** — 404.
**`RegraDeNegocioException`** — 422.

### `application`

**`IAbstractService<E, P>`** — contrato base de leitura:
```java
Page<P> listar(Pageable pageable);
P buscarPorIdentificador(UUID identificador);
E buscarEValidar(UUID identificador);   // ou lança RecursoNaoEncontradoException
```

**`Paginacao`** — metadados de página (`pagina`, `tamanho`, `totalDeElementos`, `totalDePaginas`), com os mesmos nomes do `Page` do Spring Data.

Existe para as respostas que têm cabeçalho próprio e por isso não podem ser um `Page` puro: o extrato carrega `saldoAtual`, a lista de compras carrega `geradaEm`. Onde não há cabeçalho — `/itens`, `/categorias`, `/movimentacoes` — a API devolve `Page` direto, sem invenção.

**`Paginas.fatiar(lista, pageable)`** — fatiamento de coleção já carregada, para os casos em que a ordenação depende de regra que o banco não conhece. Ver D-05.

`P` é a **projeção que o módulo publica** — um `record` de `application`, nunca a entidade e nunca um DTO de `api`. O caso de uso não pode depender da camada de entrega.

### `api`

**`ErroResponse`** — o formato único de erro.

**`TratadorDeErros`** — `@RestControllerAdvice`. Traduz exceção em resposta HTTP. Um único lugar no sistema decide status code.

Formato de erro, uniforme em toda a API:
```json
{
  "timestamp": "2026-08-03T19:00:00",
  "status": 422,
  "erro": "Saldo insuficiente",
  "detalhe": "Item 'Arroz' tem saldo 1.5 KG, saída solicitada de 2.0 KG",
  "caminho": "/api/v1/movimentacoes"
}
```

O campo `detalhe` diz o que a pessoa precisa pra corrigir — inclui o valor atual, não só a negativa.

**`TratadorDeErros` estende `ResponseEntityExceptionHandler`.** Não é detalhe de implementação: sem isso, o `@ExceptionHandler(Exception.class)` captura também os erros que o próprio Spring MVC já classificou e devolve tudo como 500 — método não suportado, media type inválido e JSON malformado viram "erro interno", escondendo erro de cliente atrás de erro de servidor. A classe base preserva o status correto; `handleExceptionInternal` só reveste o corpo no formato acima.

| Situação | Status |
|---|---|
| `RecursoNaoEncontradoException` | 404 |
| `RegraDeNegocioException` (inclui `SaldoInsuficiente`) | 422 |
| Bean Validation na requisição | 400, com o campo no `detalhe` |
| Método não suportado (ex.: `PUT /movimentacoes`) | 405 |
| `Content-Type` não suportado | 415 |
| JSON malformado, path variable de tipo errado | 400 |
| Qualquer outra | 500, com stack trace no log |

## Decisões

**D-01 — Chave técnica (`Long id`) separada da chave de negócio (`UUID identificador`).**
O `Long` é sequencial e otimiza índice e join; o `UUID` é o que trafega na API. Expor o sequencial vazaria volume de dados e permitiria enumeração. `AbstractEntity` traz o `UUID`; o `@Id` fica na entidade concreta, porque a estratégia de geração é decisão dela.

**D-02 — Sem `AbstractServiceImpl` genérico com CRUD completo.**
*Rejeitado.* Herança de implementação genérica de CRUD parece economia e vira armadilha: o dia que um módulo precisa de regra diferente no `update`, a hierarquia luta contra. As interfaces base padronizam o contrato; cada módulo implementa o seu. Duplicação rasa é mais barata que abstração errada.

**D-03 — Sem MapStruct por ora.**
Três módulos pequenos, conversão DTO↔entidade explícita em método nomeado. Entra quando o mapeamento manual virar ruído de verdade.

**D-05 — Paginação em memória onde a ordem é regra de negócio.**
Duas consultas não conseguem paginar no banco:

- **lista de reposição** — a ordem inclui `Urgencia`, que é calculada em Java a partir de saldo e mínimo. Expressar isso num `ORDER BY CASE` duplicaria a regra em SQL, e o dia que a fronteira de urgência mudar, ela mudaria em um lugar só dos dois.
- **extrato** — `saldoAcumulado` de uma linha depende de todas as anteriores. Só a página não basta para calculá-lo.

Nesses dois casos a coleção é montada inteira e depois fatiada: a paginação limita **o tamanho da resposta, não o trabalho da consulta**. Para inventário doméstico — dezenas de itens, dezenas de movimentações por item — isso é irrelevante e mantém a regra num lugar só. Se o histórico crescer a ponto de doer, a saída é um agregado no banco para o saldo anterior à página; o ponto de troca é o `MovimentacaoRepositorio`.

**D-04 — `AbstractDTO` e `IAbstractController` removidos na implementação.**
Estavam previstos e caíram ao encostar na regra de dependência. `IAbstractService` retornava `Page<D>` com `D extends AbstractDTO`, e `AbstractDTO` mora em `api` — isso fazia `application` depender de `api`, exatamente a seta invertida que a arquitetura proíbe. A saída foi separar os dois papéis:

- **resposta** = projeção de `application` (`ItemResumo`, `Extrato`, `ListaDeCompras`), serializada direto pelo Jackson;
- **requisição** = `record` de `api` com validação Jakarta (`ItemRequest`, `MovimentacaoRequest`), que converte para o comando de `application`.

Sem camada de DTO duplicada, e a seta continua apontando pra dentro. `IAbstractController` caiu junto: quatro controllers com formatos distintos não tinham contrato comum a extrair — era abstração por antecipação, o que o próprio critério de entrada deste módulo proíbe.

## Estado

- [x] `AbstractEntity`
- [x] `UnidadeMedida`
- [x] `DomainException` + `RecursoNaoEncontradoException` + `RegraDeNegocioException`
- [x] `IAbstractService`
- [x] `ErroResponse` + `TratadorDeErros` (incl. erros padrão do Spring MVC)
- [x] `Paginacao` + `Paginas`
- [ ] ~~`AbstractDTO` + `IAbstractController`~~ — descartados, ver D-04
