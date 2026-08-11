# Módulo `shared`

> Kernel comum. Não conhece nenhum módulo.

## Propósito

O que os três módulos de domínio usam e nenhum deles é dono. Se uma peça só interessa a um módulo, ela não mora aqui.

## Fronteira

**Depende de:** nada.
**É dependido por:** todos.
**Não conhece:** `catalogo`, `movimentacao`, `reposicao`. Um `import` desses aqui inverte o grafo de dependência e é erro de design, não descuido.

## Conteúdo

```
shared/
├── domain/    tipos e conversões puras — sem React, sem rede
├── http/      o cliente da API (spec próprio em http/spec/SPEC.md)
└── ui/        componentes visuais sem domínio
```

### `domain`

| Peça | Papel |
|---|---|
| `UnidadeMedida` | espelha `UnidadeMedida.java` — union de strings + símbolo de exibição |
| `Pagina<T>`, `ParametrosDePaginacao` | o formato de listagem paginada que a UI consome |
| `DataHora` | conversão entre `Date` e o `LocalDateTime` do backend, e exibição em pt-BR |
| `Decimal` | `ValorDecimal` (string), formatação e comparação |

### `ui`

| Peça | Papel |
|---|---|
| `Botao`, `LinkBotao` | variantes `primaria`, `secundaria`, `perigosa`; `compacto` para dentro de tabela |
| `Badge` | tom + ponto opcional. Tom é vocabulário de design, nunca de domínio |
| `Cartao` | superfície com título e ações no cabeçalho |
| `Campo`, `Entrada`, `Selecao`, `AreaDeTexto` | controles de formulário com rótulo, erro e dica |
| `Tabela<T>` | genérica: recebe colunas como configuração e não sabe o que exibe |
| `Paginacao` | some sozinha quando há uma página só |
| `EstadoVazio`, `FaixaDeErro`, `Carregando` | os três estados que toda tela tem |
| `CabecalhoDaPagina` | título, descrição e a ação principal da tela |
| `useCarregar`, `useEnvio` | leitura e escrita em componente cliente |

## Regras

**S-01 — Nada em `domain` e `http` importa React.**
Os dois rodam igual no servidor e no cliente. `ui` é a única pasta com componente.

**S-02 — Vocabulário espelha o backend.**
`UnidadeMedida` tem os mesmos seis valores, com os mesmos nomes, que `UnidadeMedida.java`. Divergência aqui vira erro 400 em produção. Ver `docs/CONTRATO-API.md`.

**S-03 — `shared/ui` não conhece domínio.**
Um componente que sabe o que é "item" ou "saldo" pertence ao `ui` do módulo dono. O teste: o componente serviria em outro projeto sem alteração? É por isso que `Badge` recebe `tom="perigo"` e não `urgencia="CRITICA"` — quem traduz urgência em tom é `reposicao`.

**S-04 — `BigDecimal` é string até a borda da exibição.**
`ValorDecimal = string`. Converter para `number` cedo perde precisão sem avisar; a conversão acontece em `formatarDecimal` e nas comparações de `Decimal.ts`, onde escala 3 cabe em `double` sem perda.

**S-05 — `useCarregar` descarta resposta obsoleta.**
Cada resultado carrega a chave das dependências que o originou; resposta cuja chave não é mais a atual é ignorada. Sem isso, uma busca lenta antiga sobrescreve o resultado da busca nova.

## Decisões

**S-D-01 — `useCarregar` deriva `carregando` em vez de guardá-lo em estado.**
*A primeira versão fazia `setCarregando(true)` no corpo do efeito.* O lint do React 19 recusa (`react-hooks/set-state-in-effect`), e com razão: causa render em cascata. Agora `carregando` é `resultado?.chave !== chaveAtual` — uma verdade derivada, que não pode divergir do que está carregado.

**S-D-02 — Formulário recebe valores iniciais por prop, não por efeito.**
*A primeira versão de `FormularioDeItem` preenchia os campos num `useEffect` quando os dados chegavam.* Trocado por dois componentes: o de fora carrega, o de dentro inicializa `useState` a partir das props e só é montado com os dados em mãos. Sem efeito, sem estado que nasce errado e é corrigido depois.

## Estado

| Peça | Situação |
|---|---|
| `domain` | implementado |
| `http` | implementado — ver `http/spec/SPEC.md` |
| `ui` | implementado |
| Testes | **pendente** — mesmo runner a decidir do módulo `http` |
