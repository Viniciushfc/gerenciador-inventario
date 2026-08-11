# Módulo `reposicao`

> O que falta comprar. É a razão de existir do sistema.

## Propósito

Responder a pergunta que motivou o projeto: **o que preciso comprar no mercado?**

Todo o resto — cadastro, movimentação, saldo — existe para alimentar esta resposta.

## Fronteira

**Depende de:** `shared`, `catalogo` (via `CatalogoApi`), somente leitura.
**É dependido por:** ninguém.
**Não conhece:** `movimentacao`. Não precisa: consulta saldo, não histórico.

Este módulo **não escreve nada**. Sem entidade, sem repositório, sem tabela.

## Modelo (`domain`)

Read model puro, em `record`. O que carrega **regra** fica em `domain`:

```java
public record ItemParaRepor(
        UUID itemId, String nome, String categoria,
        UnidadeMedida unidadeMedida,
        BigDecimal saldoAtual, BigDecimal estoqueMinimo,
        BigDecimal quantidadeSugerida,   // regra R-03
        Urgencia urgencia) {}            // regra de classificação
```

O que é **forma de apresentar** fica em `application` — agrupamento e paginação não são regra de negócio:

```java
public record ListaDeCompras(
        LocalDateTime geradaEm,
        Paginacao paginacao,
        List<GrupoPorCategoria> grupos) {}

public record GrupoPorCategoria(String categoria, List<ItemParaRepor> itens) {}

public record ResumoDoInventario(long critica, long alta, long normal, long total) {}
```

Essa separação foi feita ao adicionar paginação: `ListaDeCompras` precisou de `Paginacao`, que vive em `shared.application` — e um record de `domain` não pode depender de `application`. O teste de arquitetura pegou. A correção certa não era mover `Paginacao`, era reconhecer que uma lista agrupada e paginada sempre foi objeto de saída de caso de uso, não conceito de domínio.

**`Urgencia`** — enum derivado, calculado, nunca armazenado:

| Valor | Condição | Leitura |
|---|---|---|
| `CRITICA` | `saldoAtual == 0` | acabou |
| `ALTA` | `saldoAtual <= estoqueMinimo * 0.5` | acaba antes da próxima compra |
| `NORMAL` | `saldoAtual < estoqueMinimo` | está na hora |

Urgência é função do estado atual, então derivar sempre é mais barato e mais correto que manter um campo que precisaria ser recalculado a cada movimentação.

## Casos de uso (`application`)

| Caso de uso | Descrição |
|---|---|
| `GerarListaDeCompras` | itens ativos abaixo do mínimo, agrupados por categoria |
| `ResumoDoInventario` | contagem por urgência — dá pra saber em um número se precisa ir ao mercado |

### `GerarListaDeCompras` — o caminho

```
1. itens = catalogoApi.listarItensAbaixoDoMinimo()   // já filtra ativo e minimo > 0
2. para cada item:
     quantidadeSugerida = estoqueMinimo - saldoAtual
     urgencia = classifica(saldoAtual, estoqueMinimo)
3. ordena a lista PLANA por (categoria, urgencia, nome)
4. fatia a pagina pedida
5. agrupa a fatia por categoria, preservando a ordem
```

A ordenação não é detalhe estético: a lista é lida caminhando pelo mercado. Agrupar por categoria segue os corredores; urgência primeiro garante que, se faltar tempo, o que importa já foi pego.

**Ordenar antes de agrupar** é o que mantém a paginação coerente: cada página é uma fatia contígua da mesma sequência. Uma categoria pode cruzar a fronteira entre páginas — aparece nos dois grupos, com itens diferentes — e isso é correto, não um defeito.

## Regras

**R-01 — Só item ativo entra na lista.**
Item inativo é algo que a casa deixou de consumir.

**R-02 — `estoqueMinimo = 0` nunca entra na lista.**
É o opt-out explícito (regra C-04 do `catalogo`). Item cadastrado só pra ter histórico.

**R-03 — `quantidadeSugerida = estoqueMinimo − saldoAtual`, sempre > 0.**
Repor até o mínimo, não até um estoque alvo. Deliberadamente simples — dá pra evoluir pra consumo médio depois, quando houver histórico suficiente pra isso significar algo.

**R-04 — A lista é sempre calculada na hora.**
Sem cache, sem persistência. Uma lista salva desatualiza no instante da próxima movimentação, e uma lista de compras errada é pior que nenhuma.

**R-05 — Lista vazia é resposta válida.**
`200` com `paginacao.totalDeElementos: 0` e `grupos: []`, não `404`. "Não falta nada" é uma resposta útil. Página além do fim também é `200` com `grupos` vazio.

**R-06 — A ordem da lista é fixa.**
O endpoint aceita `page` e `size`, mas **ignora `sort`**. Reordenar quebraria a coerência entre páginas e o sentido de leitura (D-04).

## API REST (`api`)

```
GET /api/v1/reposicao?page=&size=        agrupada; size padrão 50
GET /api/v1/reposicao?urgencia=CRITICA   só o que acabou
GET /api/v1/reposicao/resumo             contagens; não pagina, são quatro números
```

O filtro `urgencia` é **igualdade exata**, não "urgência mínima": `?urgencia=ALTA` traz só as ALTA, sem as CRITICA. Quem quer as mais urgentes pede `CRITICA`; quem quer tudo omite o parâmetro.

**Response**
```json
{
  "geradaEm": "2026-08-03T19:00:00",
  "paginacao": { "pagina": 0, "tamanho": 50, "totalDeElementos": 3, "totalDePaginas": 1 },
  "grupos": [
    {
      "categoria": "Alimento",
      "itens": [
        {
          "itemId": "0080e903-...",
          "nome": "Arroz",
          "unidadeMedida": "KG",
          "saldoAtual": 0.0,
          "estoqueMinimo": 5.0,
          "quantidadeSugerida": 5.0,
          "urgencia": "CRITICA"
        }
      ]
    },
    {
      "categoria": "Limpeza",
      "itens": [
        {
          "itemId": "b06b18f8-...",
          "nome": "Detergente",
          "unidadeMedida": "UNIDADE",
          "saldoAtual": 1.0,
          "estoqueMinimo": 3.0,
          "quantidadeSugerida": 2.0,
          "urgencia": "ALTA"
        }
      ]
    }
  ]
}
```

Cada item traz o `itemId` mesmo já estando dentro do grupo da categoria: é o que o cliente precisa para dar `POST /movimentacoes` ao voltar do mercado, sem uma busca a mais.

**Resumo**
```json
{ "critica": 1, "alta": 1, "normal": 1, "total": 3 }
```

## Decisões

**D-01 — Módulo separado, não um endpoint dentro de `catalogo`.**
Tecnicamente caberia em `catalogo` — é uma query sobre itens. Foi separado porque é aqui que a inteligência do produto vai crescer: previsão de consumo, sazonalidade, sugestão por histórico de compras. Manter isolado desde já significa que essa evolução não incha o CRUD do catálogo. É a aposta arquitetural do projeto.

**D-02 — Sem persistir a lista.**
*Considerado salvar listas geradas pra histórico de compras.* Rejeitado por ora: o histórico de compras já existe — são as movimentações de `ENTRADA`. Uma tabela de listas seria estado derivado duplicado. Se um dia fizer sentido ("marcar item como comprado enquanto ando pelo mercado"), aí é uma sessão de compra, entidade nova e caso de uso próprio.

**D-03 — Sugestão pelo mínimo, não por consumo médio.**
Consumo médio precisa de histórico que ainda não existe, e erra feio nas primeiras semanas. `estoqueMinimo` manual é previsível e a pessoa entende de onde veio o número. Fica registrado como evolução natural quando houver dados.

**D-04 — Agrupamento por categoria fixo, não configurável.**
Ordem do mercado é o caso de uso real. Ordenação customizável é configuração sem demanda — e, com paginação, quebraria a continuidade entre páginas.

**D-05 — Paginação em memória.**
A ordem depende de `Urgencia`, calculada em Java a partir da regra do domínio. Expressá-la em `ORDER BY CASE` duplicaria a regra em SQL. A lista é montada inteira e depois fatiada — a paginação limita a resposta, não a consulta. Justificativa completa em D-05 no spec do `shared`.

Vale registrar a ressalva: **uma lista de compras é feita pra ser lida inteira.** Por isso o `size` padrão é 50, não 20 — na prática uma casa raramente passa disso, e a paginação existe como proteção contra resposta gigante, não como forma esperada de consumo. Quem quer tudo pede `size` grande; quem só quer saber se precisa ir ao mercado usa `/resumo`.

## Estado

- [x] `Urgencia` + `classificar`
- [x] `ItemParaRepor` em `domain`; `GrupoPorCategoria`, `ListaDeCompras`, `ResumoDoInventario` em `application`
- [x] `gerarListaDeCompras` com ordenação, paginação e agrupamento
- [x] `resumir`
- [x] `ReposicaoController`
- [x] `UrgenciaTest` — fronteiras da classificação
- [x] `ReposicaoServiceTest` — agrupamento, ordenação, filtro, paginação, categoria dividida entre páginas, lista vazia (sem Spring, via port)
