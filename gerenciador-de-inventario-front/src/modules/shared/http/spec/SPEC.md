# Módulo `shared/http`

> O único lugar do front que sabe que existe rede.

## Propósito

Falar com o backend Java. Nenhum outro módulo monta URL, chama `fetch`, lê status HTTP ou desserializa JSON — todos passam por aqui.

A consequência prática: trocar `fetch` por outra coisa, adicionar autenticação, mudar o formato de erro ou versionar a API para `/api/v2` toca **este** módulo e mais nenhum.

## Fronteira

**Depende de:** `shared/domain` (para `DataHoraLocal` e `Pagina`).
**É dependido por:** o `infrastructure` de todos os módulos.
**Não conhece:** `catalogo`, `movimentacao`, `reposicao`. Nenhum tipo do inventário aparece aqui — se aparecer, o módulo deixou de ser genérico.

Ninguém importa arquivo de dentro do módulo. A porta é `index.ts`:

```ts
import { api, ErroHttp, normalizarPagina } from '@/modules/shared/http';
```

## Modelo

| Peça | Arquivo | Papel |
|---|---|---|
| `ClienteHttp` | `ClienteHttp.ts` | o cliente: verbos, repetição, tempo limite, interceptadores |
| `api` | `api.ts` | a instância configurada para o backend do inventário |
| Erros | `erros.ts` | `ErroHttp`, `ErroDeRede`, `ErroDeTempoEsgotado`, `ErroDeCancelamento` |
| Interceptadores | `interceptadores.ts` | ponto de extensão para auth, log, telemetria |
| Query string | `querystring.ts` | serialização de parâmetros |
| Corpo | `corpo.ts` | serialização do envio e leitura da resposta |
| Paginação | `paginacao.ts` | tradução do `Page` do Spring para `Pagina<T>` |

### Superfície pública

```ts
api.get<T>(caminho, opcoes?): Promise<T>
api.post<T>(caminho, corpo?, opcoes?): Promise<T>
api.put<T>(caminho, corpo?, opcoes?): Promise<T>
api.patch<T>(caminho, corpo?, opcoes?): Promise<T>
api.delete<T>(caminho, opcoes?): Promise<T>

api.requisitar<T>(configuracao): Promise<RespostaHttp<T>>   // quando status/cabeçalho importam
api.interceptadores.aoEnviar.usar(fn): Cancelamento
```

`OpcoesDaChamada`: `parametros`, `cabecalhos`, `tempoLimiteEmMs`, `tentativas`, `sinal`, `cache`, `next`.

## Regras

**H-01 — Erro é exceção, nunca valor de retorno.**
Resposta fora da faixa 2xx vira `throw`. Nenhum método devolve `null` ou `{ erro }` para sinalizar problema. É a mesma regra do backend, e é o que permite à UI ter um ponto único de tratamento em vez de um `if (resposta.erro)` por chamada.

**H-02 — Os verbos devolvem os dados; `requisitar` devolve a resposta.**
Como erro é exceção (H-01), no caminho feliz não sobra nada a inspecionar além do corpo. Obrigar `.dados` em toda chamada seria cerimônia sem informação. Quando o status ou um cabeçalho importam — o `Location` de um `201` —, use `requisitar`.

**H-03 — Só método idempotente é repetido.**
`GET` repete até `tentativas` vezes com espera exponencial (300ms, 600ms…). `POST`, `PUT`, `PATCH` e `DELETE` não repetem por padrão.
Um `POST /movimentacoes` que "falhou" pode ter sido gravado antes de a conexão cair; repetir registraria a mesma saída duas vezes e corromperia o saldo — o oposto de RN-01. Quem sabe que a chamada é segura passa `tentativas` explicitamente.

**H-04 — Repetição só onde adianta.**
`5xx` e `429`, falha de rede e tempo esgotado são transitórios: repete. `4xx` é requisição errada e vai continuar errada: falha na hora. Cancelamento nunca repete.

**H-05 — Parâmetro nulo não vai na query.**
`null` e `undefined` são omitidos. No backend, parâmetro ausente significa "sem filtro" (`FiltroDeItens`, `FiltroDeMovimentacoes`); mandar `nome=` filtraria por nome vazio e devolveria lista vazia. Lista vira chave repetida (`sort=nome&sort=saldo`), que é como o Spring faz o bind de coleção.

**H-06 — `Date` vira `LocalDateTime`, não ISO em UTC.**
`toISOString()` devolve UTC com `Z`; o backend espera data e hora sem fuso. A conversão é `formatarDataHoraLocal`, em `shared/domain/DataHora.ts`.

**H-07 — `204` e corpo vazio devolvem `undefined`.**
`DELETE /itens/{id}` responde 204. Chamar `.json()` ali estoura em "Unexpected end of JSON input", erro que não diz nada a quem lê o log.

**H-08 — Toda requisição tem tempo limite.**
Padrão de 15s, via `AbortController`. Requisição sem prazo é spinner eterno. O sinal de quem chamou é encadeado ao interno: cancelar por fora funciona, e a distinção entre "estourou o tempo" e "quem chamou desistiu" é preservada em erros diferentes.

**H-09 — `fetch` é injetável.**
`new ClienteHttp({ fetch })` aceita uma implementação alternativa. É o que torna o módulo testável sem rede e sem biblioteca de mock.

## Tratamento de erro na UI

O status carrega a intenção, e a UI reage a ele — não à mensagem:

| Erro | Status | O que a tela faz |
|---|---|---|
| `ErroHttp.requisicaoInvalida` | 400 | mostra `detalhe` junto ao formulário |
| `ErroHttp.naoEncontrado` | 404 | tela de "não encontrado" |
| `ErroHttp.regraDeNegocioViolada` | 422 | mensagem do domínio ao lado do campo — saldo insuficiente, item inativo |
| `ErroHttp.falhaDoServidor` | 5xx | erro genérico + "tente de novo" |
| `ErroDeRede` / `ErroDeTempoEsgotado` | — | "sem conexão com o servidor" |
| `ErroDeCancelamento` | — | nada. Não é defeito. |

`erroDaApi.detalhe` vem preenchido quando o backend respondeu no formato de `ErroResponse` — e o backend coloca ali o valor atual, não só a negativa ("saldo disponível: 3"). É a mensagem que a pessoa precisa para corrigir; prefira-a sobre qualquer texto escrito no front.

## Decisões

**D-01 — Cliente próprio em vez de `axios` ou `ky`.**
O que uma biblioteca entregaria aqui é pequeno — `fetch` já faz o trabalho pesado — e o que se perderia é justamente o que os módulos consomem: o formato de erro do projeto, as extensões `cache`/`next` do Next.js (que `axios` não tem, porque não usa `fetch`) e a garantia de que `POST` não é repetido. Zero dependência também significa zero superfície de atualização em um projeto que vai ficar parado entre sessões.
*Se um dia a demanda for interceptação complexa de auth com refresh token concorrente, revisitar — mas o ponto de troca já está isolado.*

**D-02 — Uma instância `api` compartilhada, não uma por chamada.**
Interceptador registrado precisa valer para todo mundo. Quem precisar de outra base ou outro tempo limite usa `criarClienteHttp`.

**D-03 — Prefixo `/api/v1` na `baseUrl`, não nos caminhos.**
`api.get('/itens')`, não `api.get('/api/v1/itens')`. Uma `v2` muda uma linha.

**D-04 — `Pagina<T>` própria, traduzida na borda.**
O Spring Boot mudou o formato de serialização de `Page` entre versões (`DIRECT` × `PagedModel`), e isso é configuração do servidor, não contrato. `normalizarPagina` aceita os dois formatos e devolve sempre o mesmo tipo. Nenhum componente conhece `content`/`totalElements`.

**D-06 — CORS resolvido por proxy do Next, não por configuração no backend.**
`next.config.ts` reescreve `/api/*` para o servidor Java. No navegador a `baseUrl` é **relativa** (`/api/v1`), então a chamada sai para a própria origem e não há requisição cross-origin — nada a configurar no Spring. No servidor do Next não existe rewrite nem origem, então ali a base é absoluta, vinda de `API_URL`.
*Considerado `@CrossOrigin` no backend.* Rejeitado: exigiria mudar o servidor (com spec atualizado lá) para resolver um problema que só existe em desenvolvimento, e some sozinho se um dia os dois ficarem atrás do mesmo domínio. A variável deixou de ser `NEXT_PUBLIC_` justamente porque o navegador não precisa mais dela.

**D-05 — Objeto constante + union no lugar de `enum`.**
`enum` do TypeScript gera código em tempo de execução, conflita com `isolatedModules` e não sobrevive ao type stripping. Como o valor trafega como string na API, a união literal é mais fiel ao que existe de verdade.

## Estado

| Peça | Situação |
|---|---|
| `ClienteHttp` + verbos | implementado |
| Erros tipados | implementado |
| Interceptadores | implementado |
| Query string, corpo, paginação | implementado |
| Testes | **pendente** — falta decidir o runner (`node:test` nativo × Vitest). O `fetch` injetável (H-09) já deixa o módulo testável sem rede. |

Todas as regras H-01 a H-09 foram verificadas uma vez por um harness temporário com `fetch` falso — query sem parâmetro nulo, `Date` → `LocalDateTime`, `204` → `undefined`, `422` → `ErroHttp.regraDeNegocioViolada` com o `detalhe` do backend, `GET` repetindo em 500 e `POST` não repetindo, 404 sem repetição, tempo limite e cancelamento em erros distintos, interceptador entrando e saindo, e `normalizarPagina` nos dois formatos. Isso **não** substitui os testes versionados: enquanto o runner não entrar, cada mudança aqui é verificada à mão.
| Formato de página real do backend | **a confirmar** contra o servidor rodando; `normalizarPagina` cobre os dois enquanto isso |
