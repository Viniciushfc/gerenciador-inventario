# Domínio

## O problema

Gerenciar os itens de uma casa. Saber o que tem, registrar o que entra (compra) e o que sai (consumo), e ao final responder a única pergunta que importa na porta do mercado: **o que está faltando?**

## Linguagem ubíqua

Estes termos significam a mesma coisa no spec, no código, na API e na conversa. Se um deles mudar de nome, muda em todos os lugares.

| Termo | Significado | Não confundir com |
|---|---|---|
| **Item** | Algo que a casa consome e repõe. "Arroz", "Detergente". | Não é uma marca nem uma embalagem específica. |
| **Categoria** | Agrupamento de itens para organizar a lista. "Limpeza", "Alimento". | Não tem regra de negócio, é só organização. |
| **Saldo** | Quanto existe do item **agora**. | Não é histórico — é o estado atual. |
| **Estoque mínimo** | Abaixo disso, o item entra na lista de compras. | Não é "quanto comprar", é "quando comprar". |
| **Movimentação** | Um registro imutável de entrada ou saída. | Não é o saldo — é o evento que o altera. |
| **Entrada** | Movimentação que aumenta o saldo. Tipicamente uma compra. | |
| **Saída** | Movimentação que diminui o saldo. Tipicamente consumo. | |
| **Lista de reposição** | Itens cujo saldo está abaixo do mínimo. | Não é entidade — é uma consulta derivada. |

## Modelo

### `catalogo` — o que existe

**Item**

| Campo | Tipo | Regra |
|---|---|---|
| `identificador` | UUID | herdado de `AbstractEntity` |
| `nome` | String | obrigatório, único, 2–120 chars |
| `categoria` | Categoria | obrigatório |
| `unidadeMedida` | enum | `UNIDADE`, `KG`, `GRAMA`, `LITRO`, `MILILITRO`, `PACOTE` |
| `saldo` | BigDecimal | ≥ 0, começa em 0 |
| `estoqueMinimo` | BigDecimal | ≥ 0, define quando repor |
| `ativo` | boolean | exclusão é lógica, nunca física |

**Categoria**

| Campo | Tipo | Regra |
|---|---|---|
| `identificador` | UUID | herdado |
| `nome` | String | obrigatório, único, 2–60 chars |
| `descricao` | String | opcional, até 255 chars |

### `movimentacao` — o que entra e sai

**Movimentacao**

| Campo | Tipo | Regra |
|---|---|---|
| `identificador` | UUID | herdado |
| `itemId` | UUID | referência **por id**, nunca por objeto — é outro módulo |
| `tipo` | enum | `ENTRADA` \| `SAIDA` |
| `quantidade` | BigDecimal | estritamente > 0, sempre positiva |
| `dataHora` | LocalDateTime | obrigatória, default agora |
| `observacao` | String | opcional, até 255 chars |

O sinal está no **tipo**, não na quantidade. Uma saída de 2 é `SAIDA` + `2`, nunca `-2`. Quantidade negativa é dado inválido, não semântica.

### `reposicao` — o que falta

Sem entidade e sem tabela. É um **read model** derivado do catálogo:

```
lista de reposição = itens ativos onde saldo < estoqueMinimo
quantidade sugerida = estoqueMinimo − saldo
```

Se um dia essa conta ficar cara ou ganhar histórico, aí sim vira tabela. Hoje não é, e uma tabela agora seria estado duplicado esperando pra divergir.

## Regras de negócio

**RN-01 — Movimentação é imutável.**
Registrada, nunca editada nem apagada. Errou? Registra a movimentação inversa. O histórico é um livro-caixa, não um rascunho.

**RN-02 — Saída não pode deixar saldo negativo.**
Saldo negativo em inventário doméstico é sempre erro de digitação, não realidade física. Rejeita com erro claro dizendo qual é o saldo disponível.

**RN-03 — O saldo é derivado, mas materializado.**
A verdade é a soma das movimentações. O campo `Item.saldo` é um cache mantido em transação junto ao registro da movimentação. Uma rotina de reconciliação pode reconferir contra o histórico.

**RN-04 — Movimentação e ajuste de saldo são atômicos.**
Ou os dois acontecem, ou nenhum. Uma única transação.

**RN-05 — Item só é excluído logicamente.**
Movimentações antigas referenciam o item. Apagar de verdade quebraria o histórico. `ativo = false` some da lista de reposição e do dia a dia, mas preserva o passado.

**RN-06 — Item inativo não recebe movimentação.**
Rejeita entrada e saída.

**RN-07 — Categoria com itens não pode ser removida.**
Reatribua os itens antes.

## Fluxos

**Comprou no mercado**
```
POST /api/v1/movimentacoes  { itemId, tipo: ENTRADA, quantidade: 5 }
  └─▶ valida item ativo
      registra movimentação
      saldo += 5                 (mesma transação)
```

**Consumiu em casa**
```
POST /api/v1/movimentacoes  { itemId, tipo: SAIDA, quantidade: 2 }
  └─▶ valida item ativo
      valida saldo >= 2          (RN-02)
      registra movimentação
      saldo -= 2                 (mesma transação)
```

**Vai ao mercado**
```
GET /api/v1/reposicao
  └─▶ itens ativos com saldo < estoqueMinimo
      cada um com quantidade sugerida
      agrupados por categoria (a lista segue o corredor do mercado)
```

## Fora de escopo — por enquanto

Deliberadamente ausentes. Cada um destes cabe em um módulo novo, sem tocar nos existentes:

- **Preço e custo** — vira módulo `financeiro`.
- **Validade** — vira `lote` (item passa a ter lotes com data de validade).
- **Múltiplos locais** (despensa, geladeira) — `saldo` deixa de ser campo do item e vira `SaldoPorLocal`.
- **Usuários** — módulo `acesso`; movimentação ganha `registradoPor`.
- **Consumo previsto** — projeção sobre o histórico de saídas; hoje `estoqueMinimo` é manual.

Deixá-los de fora agora é o que mantém o sistema pequeno o suficiente pra ser terminado.
