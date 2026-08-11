# Gerenciador de Inventário

Inventário doméstico. Registra o que entra e o que sai dos itens da casa e responde a pergunta que motivou o projeto: **o que preciso comprar no mercado?**

Java 21 · Spring Boot 4.1 · Maven · H2

## Como este projeto é construído

**Spec Driven Development.** O spec vem antes do código e é a fonte da verdade. Quando código e spec divergem, o código está errado.

Cada módulo carrega o próprio spec dentro do pacote — `<modulo>/spec/SPEC.md` — para que os dois se movam juntos e apareçam no mesmo diff.

## Módulos

| Módulo | Responsabilidade | Depende de | Spec |
|---|---|---|---|
| `shared` | kernel: identidade, auditoria, erros, contratos base | — | [spec](src/main/java/com/github/viniciushfc/inventario/shared/spec/SPEC.md) |
| `catalogo` | itens, categorias e **dono do saldo** | `shared` | [spec](src/main/java/com/github/viniciushfc/inventario/catalogo/spec/SPEC.md) |
| `movimentacao` | entradas, saídas e extrato | `shared`, `catalogo` | [spec](src/main/java/com/github/viniciushfc/inventario/movimentacao/spec/SPEC.md) |
| `reposicao` | lista de compras e urgência | `shared`, `catalogo` | [spec](src/main/java/com/github/viniciushfc/inventario/reposicao/spec/SPEC.md) |

A fronteira é o módulo, não a camada. Cada um expõe apenas seu pacote `application`; `domain`, `infrastructure` e `api` são privados. `ArquiteturaTest` quebra o build quando isso é violado.

## Documentação

| | |
|---|---|
| [`docs/ARQUITETURA.md`](docs/ARQUITETURA.md) | módulos, camadas, regra de dependência e caminho de escala |
| [`docs/DOMINIO.md`](docs/DOMINIO.md) | linguagem ubíqua, modelo, regras de negócio e fora de escopo |
| [`CLAUDE.md`](CLAUDE.md) | o ciclo de SDD e as regras de estilo |

## Skills

Contexto sob demanda para trabalhar em um módulo — carregam o spec, as fronteiras e as decisões já tomadas:

```
/modulo-catalogo       /modulo-movimentacao       /modulo-reposicao       /novo-modulo
```

## Comandos

```bash
./mvnw spring-boot:run     # sobe em http://localhost:8080
./mvnw test                # testes + verificação de arquitetura
./mvnw clean verify        # build completo
```

Console do banco em `/h2-console` (dados em `./data/inventario`).

## Estado

Os quatro módulos estão implementados e cobertos por testes. A seção **Estado** de cada spec tem o checklist detalhado.

Próximos passos naturais, na ordem em que se pagam:

1. **Flyway** no lugar de `ddl-auto=update` — schema versionado antes de existir dado que importe.
2. **Testes de `api`** com MockMvc — hoje a cobertura vai até a camada de serviço.
3. **Seed** de categorias comuns (Alimento, Limpeza, Higiene) para o primeiro uso.
4. Um dos módulos de `docs/DOMINIO.md` → *Fora de escopo*, quando a necessidade aparecer. Use `/novo-modulo`.
