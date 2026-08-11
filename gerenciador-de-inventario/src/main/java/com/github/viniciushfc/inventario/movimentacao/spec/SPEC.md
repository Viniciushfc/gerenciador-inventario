# Módulo `movimentacao`

> O que entra e o que sai. É o livro-caixa do inventário.

## Propósito

Registrar cada entrada e saída de item como fato imutável, e manter o saldo do catálogo em sincronia com esse histórico.

## Fronteira

**Depende de:** `shared`, `catalogo` (via `CatalogoApi`).
**É dependido por:** ninguém.
**Não conhece:** `reposicao`.

A dependência em `catalogo` é **exclusivamente** por `CatalogoApi`. Este módulo nunca importa `catalogo.domain.Item` nem seus repositórios — se aparecer esse import, o teste de arquitetura quebra.

## Modelo (`domain`)

**`Movimentacao`**

| Campo | Tipo | Invariante |
|---|---|---|
| `itemId` | UUID | obrigatório, **referência por id** |
| `tipo` | `TipoMovimentacao` | `ENTRADA` \| `SAIDA` |
| `quantidade` | BigDecimal | **estritamente > 0**, escala 3 |
| `dataHora` | LocalDateTime | obrigatória, default agora, não futura |
| `observacao` | String | opcional, ≤ 255 |

`itemId` é `UUID`, não `@ManyToOne Item`. Um relacionamento JPA entre módulos criaria acoplamento no nível do mapeamento: o schema passaria a exigir que os dois vivessem no mesmo banco, e a fronteira lógica viraria decorativa. A integridade referencial é validada no caso de uso, via `CatalogoApi.buscarItem`.

**`TipoMovimentacao`**
```java
public enum TipoMovimentacao {
    ENTRADA(BigDecimal.ONE),
    SAIDA(BigDecimal.ONE.negate());

    private final BigDecimal sinal;

    public BigDecimal aplicarA(BigDecimal quantidade) {
        return quantidade.multiply(sinal);
    }
}
```

O sinal mora no enum. Quem registra a movimentação não escreve `if (tipo == SAIDA) delta = delta.negate()` — esse `if` espalhado por vários pontos é exatamente onde nasce o bug de sinal invertido.

## Casos de uso (`application`)

| Caso de uso | Descrição |
|---|---|
| `RegistrarEntrada` | item recebido — tipicamente compra |
| `RegistrarSaida` | item consumido |
| `ListarMovimentacoes` | paginado, filtro por item, tipo e período; ordem decrescente por `dataHora` |
| `ConsultarExtratoDoItem` | histórico de um item, paginado, com saldo acumulado por linha |

### `RegistrarMovimentacao` — o caminho

```
1. new Movimentacao(...)                      -> valida quantidade > 0 e data não futura
2. delta = movimentacao.deltaDeSaldo()        -> o sinal vem do tipo
3. catalogoApi.ajustarSaldo(itemId, delta)    -> 404 se item não existe
                                              -> 422 se inativo (RN-06)
                                              -> 422 se saldo ficaria negativo
4. persiste a Movimentacao
     tudo dentro de UMA @Transactional (RN-04)
```

A ordem importa: o ajuste de saldo vem **antes** da persistência do registro. Se o saldo for insuficiente, a transação aborta e nenhum registro órfão fica no histórico — verificado em `InventarioIntegracaoTest`.

`ajustarSaldo` faz a busca, a validação de item ativo e o ajuste em uma chamada só, então não há um `buscarItem` prévio: seria uma segunda consulta ao mesmo item dentro da mesma transação.

## Regras

**M-01 — Movimentação é imutável.**
Sem `PUT`, sem `DELETE`. Correção se faz por movimentação inversa, com `observacao` explicando. O histórico é auditável justamente por não ser editável.

**M-02 — Quantidade é sempre positiva.**
O sentido está no `tipo`. `quantidade = 0` é rejeitado — não é fato, é ruído.

**M-03 — Saída não derruba o saldo abaixo de zero.**
Quem garante é `Item.ajustarSaldo` (módulo `catalogo`). Aqui só se traduz a exceção pra resposta HTTP com o saldo disponível no `detalhe`.

**M-04 — Item inativo não recebe movimentação.**
Entrada e saída, ambas rejeitadas.

**M-05 — `dataHora` não pode ser futura.**
Registra-se o que aconteceu, não o que se planeja.

**M-06 — Registro e ajuste de saldo são atômicos.**
Uma transação. Falhou o ajuste, não há registro; falhou o registro, o saldo volta.

## API REST (`api`)

```
GET  /api/v1/movimentacoes?itemId=&tipo=&de=&ate=&page=&size=
GET  /api/v1/movimentacoes/{identificador}
GET  /api/v1/itens/{itemId}/extrato?page=&size=
POST /api/v1/movimentacoes
```

**Request**
```json
{
  "itemId": "3f2a...",
  "tipo": "SAIDA",
  "quantidade": 2.0,
  "dataHora": "2026-08-03T19:00:00",
  "observacao": "almoço de domingo"
}
```

**Response 201**
```json
{
  "identificador": "8b1c...",
  "itemNome": "Arroz",
  "tipo": "SAIDA",
  "quantidade": 2.0,
  "saldoResultante": 3.0,
  "dataHora": "2026-08-03T19:00:00"
}
```

`saldoResultante` vem na resposta porque é a informação que a pessoa quer logo depois de registrar — evita uma segunda chamada.

Na **listagem** e na busca por id, `saldoResultante` vem `null`: o saldo de um item num ponto passado do histórico não é o saldo dele agora. Quem quer a evolução usa o extrato, onde a coluna se chama `saldoAcumulado` e é calculada de fato.

### `ConsultarExtratoDoItem` — paginação

Ordem **fixa**, do mais antigo para o mais recente: é o que dá sentido ao saldo acumulado. O endpoint aceita `page` e `size`, mas **ignora `sort`** — reordenar tornaria a coluna `saldoAcumulado` mentirosa.

O saldo acumulado de uma linha depende de todas as anteriores, então o histórico do item é percorrido inteiro e só depois fatiado (ver D-05 no spec do `shared`). A resposta traz o bloco `paginacao` junto do cabeçalho:

```json
{
  "itemId": "...", "itemNome": "Arroz", "saldoAtual": 20.0,
  "paginacao": { "pagina": 1, "tamanho": 2, "totalDeElementos": 5, "totalDePaginas": 3 },
  "linhas": [ { "tipo": "ENTRADA", "quantidade": 1.0, "saldoAcumulado": 14.0 } ]
}
```

## Decisões

**D-01 — Um único tipo `Movimentacao` com enum, não `Entrada`/`Saida` separadas.**
As duas têm exatamente os mesmos campos e o mesmo fluxo; só o sinal difere. Duas entidades exigiriam `UNION` pra montar o extrato. Se um dia entrada ganhar campos próprios (nota fiscal, fornecedor), aí a separação se paga.

**D-02 — Chamada síncrona a `catalogo`, não evento.**
*Considerado publicar `MovimentacaoRegistrada` e deixar `catalogo` reagir.* Rejeitado por ora: o saldo precisa ser consistente **na mesma transação** (RN-04), e evento assíncrono traria consistência eventual — a pessoa registraria uma saída e veria saldo velho na tela seguinte. Para uso doméstico, isso é defeito, não trade-off. Se um dia houver múltiplos consumidores do fato, o `CatalogoApi` já é o ponto único onde trocar.

**D-03 — Sem estorno como operação de primeira classe.**
Movimentação inversa manual resolve. Um `POST /estorno` que anula o original quebraria a imutabilidade (M-01) ou exigiria campo de status — complexidade que o problema não pede.

**D-04 — `itemId` como UUID solto, sem FK entre módulos.**
Ver justificativa no modelo. O custo é não ter integridade referencial no banco; o benefício é a fronteira ser real. Para este porte, a validação no caso de uso basta.

## Estado

- [x] `TipoMovimentacao` com o sinal encapsulado
- [x] `Movimentacao` com invariantes de quantidade e data
- [x] Port `MovimentacaoRepositorio` + adapter JPA
- [x] `MovimentacaoService.registrar` (transacional)
- [x] `consultarExtrato` paginado, com saldo acumulado contínuo entre páginas
- [x] `listar` com filtro por item, tipo e período (resolução de nomes em lote)
- [x] `MovimentacaoController` + request validado
- [x] `MovimentacaoTest` — sinal, quantidade zero/negativa, data futura
- [x] `InventarioIntegracaoTest` — atomicidade, item inativo, extrato
