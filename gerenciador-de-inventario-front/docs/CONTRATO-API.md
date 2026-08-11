# Contrato com o backend

Este documento é o **espelho**, não a fonte. A fonte é `gerenciador-de-inventario/` — os `SPEC.md` de cada módulo Java e `docs/DOMINIO.md`. Quando os dois divergirem, o backend está certo.

Backend: `../gerenciador-de-inventario` (Java 21, Spring Boot 4.1).
Base local: `http://localhost:8080/api/v1` — configurável por `API_URL`. Ver **CORS**, no fim: o navegador chama `/api/v1` na própria origem.

## Linguagem ubíqua

Estes termos significam a mesma coisa no backend, aqui e na conversa. Se um mudar de nome, muda nos dois repositórios.

| Termo | Significado |
|---|---|
| **Item** | Algo que a casa consome e repõe. Não é marca nem embalagem. |
| **Categoria** | Agrupamento para organizar a lista. Sem regra de negócio. |
| **Saldo** | Quanto existe do item **agora**. |
| **Estoque mínimo** | Abaixo disso, entra na lista de compras. É "quando comprar", não "quanto comprar". |
| **Movimentação** | Registro imutável de entrada ou saída. |
| **Lista de reposição** | Itens abaixo do mínimo. Não é entidade — é consulta derivada. |

## Estado dos endpoints

Nem tudo que está especificado no backend já responde. Antes de implementar um adapter, confirme com o servidor de pé.

| Recurso | Backend | Situação |
|---|---|---|
| `/itens`, `/categorias` | `catalogo/api` | **verificado com o servidor de pé** (05/08/2026) — ambos paginados |
| `/movimentacoes`, `/itens/{id}/extrato` | `movimentacao` | já responde (200); formato **não conferido** contra o adapter do front |
| `/reposicao` | `reposicao` | já responde (200), com `geradaEm`, `paginacao` e `grupos`; formato **não conferido** contra o adapter do front |

**`/categorias` é paginado.** `@PageableDefault(sort = "nome")`, `size` 10 — não devolve array. O front pede uma página grande e devolve só o `conteudo`; ver C-D-04 no spec do `catalogo`.

## Formato de erro

Único em toda a API (`shared/api/ErroResponse.java`):

```json
{
  "timestamp": "2026-08-03T19:00:00",
  "status": 422,
  "erro": "Regra de negocio violada",
  "detalhe": "Saldo insuficiente: disponivel 3, solicitado 5",
  "caminho": "/api/v1/movimentacoes"
}
```

| Status | Quando | Exceção no backend |
|---|---|---|
| 400 | requisição malformada, validação de campo | `MethodArgumentNotValidException` |
| 404 | recurso inexistente | `RecursoNaoEncontradoException` |
| 422 | requisição válida que o domínio recusou | `RegraDeNegocioException` |
| 500 | defeito | qualquer outra |

**`detalhe` é escrito para ser mostrado.** O backend coloca ali o valor atual, não só a negativa — "disponível 3" em vez de "quantidade inválida". Prefira sempre essa mensagem a um texto genérico do front.

`shared/http` transforma tudo isso em `ErroHttp`, com `erroDaApi.detalhe` preenchido e os atalhos `naoEncontrado`, `requisicaoInvalida`, `regraDeNegocioViolada`.

## Tipos que atravessam a fronteira

**UUID** — string. Todo `identificador` é UUID.

**BigDecimal** — `saldo`, `estoqueMinimo`, `quantidade`, escala 3. **Confirmado: número** — o Jackson serializa `5.000`, não `"5.000"`. Os adapters continuam guardando como string (`ValorDecimal`): um formato só na UI, e a casa decimal não some na impressão.

**LocalDateTime** — `"2026-08-03T19:00:00"`, sem fuso e sem `Z`. Converter com `formatarDataHoraLocal` / `paraData` (`shared/domain/DataHora.ts`). Mandar `toISOString()` desloca a hora.

**UnidadeMedida** — `UNIDADE | KG | GRAMA | LITRO | MILILITRO | PACOTE`. Espelhado em `shared/domain/UnidadeMedida.ts`.

**TipoMovimentacao** — `ENTRADA | SAIDA`. O sinal está no tipo; `quantidade` é sempre positiva.

**Page** — **confirmado: formato aninhado** (`PagedModel`), com os metadados dentro de `page` e **sem** `first`, `last` nem `empty`:

```json
{ "content": [...], "page": { "size": 10, "number": 0, "totalElements": 5, "totalPages": 3 } }
```

`normalizarPagina` aceita os dois formatos e deriva `primeira`/`ultima`/`vazia` quando faltam. Mantido assim: o custo é uma linha e o formato já mudou uma vez entre versões do Spring.

## Regras de negócio que a UI não pode contradizer

Impostas pelo servidor. O front não as reimplementa — mas também não pode oferecer uma ação que elas proíbem.

- **RN-01** Movimentação é imutável. Não existe editar nem apagar; erro se corrige com a movimentação inversa. A tela não oferece "editar".
- **RN-02** Saída não deixa saldo negativo. 422 com o saldo disponível no `detalhe`.
- **RN-05** Item só é excluído logicamente. `DELETE` inativa — o botão diz "inativar".
- **RN-06** Item inativo não recebe movimentação.
- **RN-07** Categoria com itens não pode ser removida.

## CORS

**Resolvido pela opção 2: proxy no Next.** `next.config.ts` reescreve `/api/*` para o backend, e no navegador a `baseUrl` do cliente é relativa — a chamada sai para a própria origem, então não há requisição cross-origin e não há nada a configurar no Spring. No servidor do Next não existe rewrite nem origem, e ali a base é absoluta, vinda de `API_URL`.

Registrado como D-06 em `src/modules/shared/http/spec/SPEC.md`. `@CrossOrigin` no backend foi descartado: mudaria o servidor para resolver um problema que só existe em desenvolvimento.
