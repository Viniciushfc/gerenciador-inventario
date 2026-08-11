# Arquitetura

## Decisão central

A fronteira principal do sistema é o **módulo**, não a camada.

A crítica do Uncle Bob à organização em camadas no topo do projeto é que ela grita o *framework*, não o *domínio*: você abre o repositório e vê `controller/`, `service/`, `repository/`, sem a menor ideia do que o sistema faz. Aqui, a raiz do código grita o domínio: `catalogo`, `movimentacao`, `reposicao`. As camadas existem, mas **dentro** de cada módulo.

```
com.github.viniciushfc.inventario
├── shared/          kernel comum — não conhece nenhum módulo
├── catalogo/        o que existe na casa
├── movimentacao/    o que entra e o que sai
└── reposicao/       o que falta comprar
```

## Anatomia de um módulo

Todo módulo tem exatamente a mesma forma. Isso é intencional: a previsibilidade é o que permite abrir um módulo que você não escreveu e saber onde as coisas estão.

```
<modulo>/
├── spec/             especificação viva (markdown, não compila)
├── domain/           entidades e regras de negócio puras
├── application/      casos de uso + ports (interfaces)
├── infrastructure/   adapters: JPA, implementações de ports
└── api/              controllers REST + DTOs
```

### A regra de dependência

As setas apontam **para dentro**. Nada em um círculo interno sabe o nome de algo em um círculo externo.

```
api ──────┐
          ├──▶ application ──▶ domain
infrastructure ┘
```

| Camada | Pode importar | Nunca importa |
|---|---|---|
| `domain` | nada além de JDK e Jakarta Persistence | Spring, DTOs, controllers, repositórios |
| `application` | `domain` | `infrastructure`, `api`, JPA |
| `infrastructure` | `application`, `domain` | `api` |
| `api` | `application`, `domain` | `infrastructure` |

O ponto sutil: `application` declara **ports** (interfaces do que precisa) e `infrastructure` fornece os **adapters** (implementações). A inversão de dependência é o que permite o caso de uso ser testável sem banco, sem Spring, sem HTTP.

### O que é público em um módulo

Um módulo expõe **apenas o que está em `application`** para outros módulos. `domain`, `infrastructure` e `api` são privados.

Na prática: se `movimentacao` precisa mexer no saldo de um item, ela **não** importa `catalogo.domain.Item` nem `catalogo.infrastructure.ItemRepository`. Ela chama um caso de uso publicado por `catalogo.application`.

### Formato das respostas paginadas

Endpoints que devolvem `Page<T>` são serializados como **`PagedModel`**, via `spring.data.web.pageable.serialization-mode=via_dto`. O JSON tem duas chaves:

```json
{ "content": [ ... ], "page": { "size": 10, "number": 0, "totalElements": 5, "totalPages": 1 } }
```

O motivo é do próprio Spring Data: o JSON de `PageImpl` expõe a estrutura interna da classe, não tem estabilidade garantida entre versões, e desde o Boot 3.3 o framework recusa emiti-lo. Serializar direto quebraria clientes numa atualização de patch.

Respostas com cabeçalho próprio — o extrato de `movimentacao`, a lista de compras de `reposicao` — não são um `Page` puro e continuam usando `shared.application.Paginacao`, cujos campos espelham a mesma semântica.

## Grafo de dependência entre módulos

```
        ┌─────────────┐
        │   shared    │  ◀── todos dependem
        └─────────────┘
               ▲
   ┌───────────┼───────────┐
   │           │           │
┌──────────┐   │    ┌──────────────┐
│ catalogo │◀──┴────│ movimentacao │
└──────────┘        └──────────────┘
   ▲
   │
┌───────────┐
│ reposicao │
└───────────┘
```

- `shared` não depende de ninguém. Se ele precisar conhecer um módulo, o design está errado.
- `catalogo` é o núcleo. Não depende de `movimentacao` nem de `reposicao`.
- `movimentacao` → `catalogo` (ajusta saldo).
- `reposicao` → `catalogo` (lê saldo e mínimo). Só leitura.
- **Nenhum ciclo.** Esse é o invariante que o teste de arquitetura protege.

## Como a fronteira é garantida

Convenção não segura fronteira — um `import` distraído derruba o design em trinta segundos. Por isso a regra é **executável**: `ArquiteturaTest` (ArchUnit) falha o build se

1. algum módulo importar o `domain`, `infrastructure` ou `api` de outro módulo;
2. `domain` importar Spring ou JPA de fora do permitido;
3. surgir um ciclo entre módulos.

O teste é a documentação que não mente. Quando ele falhar, a pergunta certa não é "como faço passar", é "o spec deste módulo mudou?".

## Escala futura

O desenho de hoje é single-jar, banco H2, uso doméstico. Nada disso está acoplado ao design:

| Hoje | Quando precisar escalar |
|---|---|
| H2 em arquivo | Postgres — troca só `infrastructure` |
| Chamada direta entre módulos | Evento de domínio (`ApplicationEventPublisher`) — o port já isola o ponto de troca |
| Um único jar | Cada módulo vira um artefato Maven — as fronteiras já existem |
| Sem autenticação | Módulo `acesso` novo; nenhum módulo existente muda |

Cada uma dessas migrações toca **um** ponto porque a fronteira foi desenhada antes de ser necessária.
