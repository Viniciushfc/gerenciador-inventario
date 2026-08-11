# Módulo `movimentacao` (front)

> O que entra e o que sai.

> ⚠️ No backend, `movimentacao` ainda **não tem a camada `api`** — os controllers não existem. O front está implementado contra o contrato do spec; nada aqui foi exercitado contra o servidor real.

## Propósito

Registrar entrada e saída de um item, e mostrar o extrato. É a ação mais frequente do sistema: voltou do mercado, registra entrada; usou em casa, registra saída.

## Fronteira

**Depende de:** `shared`, `catalogo` (escolher o item — só pelo `index.ts`).
**É dependido por:** ninguém.
**Não conhece:** `reposicao`.

## Contrato com o backend

```
GET  /movimentacoes?itemId=&tipo=&de=&ate=&page=&size=   → Page<MovimentacaoResumo>
GET  /movimentacoes/{identificador}                      → MovimentacaoResumo
GET  /itens/{itemId}/extrato                             → Extrato
POST /movimentacoes                                      → 201 MovimentacaoResumo
```

## Camadas

| Camada | Conteúdo |
|---|---|
| `domain` | `Movimentacao`, `TipoMovimentacao`, `RegistroDeMovimentacao`, `Extrato`, `LinhaDoExtrato` |
| `application` | a porta `MovimentacaoApi` |
| `infrastructure` | `MovimentacaoHttp` |
| `ui` | `FormularioDeMovimentacao`, `TabelaDeMovimentacoes`, `ExtratoDoItem` |

## Telas

| Rota | Componente |
|---|---|
| `/movimentacoes` | `TabelaDeMovimentacoes` — filtro por item e por tipo, paginação |
| `/movimentacoes/nova` | `FormularioDeMovimentacao` — aceita `?itemId=` para vir pré-selecionado da lista de itens |
| `/itens/[identificador]/extrato` | `ExtratoDoItem` |

## Regras

**M-01 — `saldoResultante` da resposta é a fonte do saldo depois de registrar.**
Já vem no `201`, e a tela de confirmação mostra exatamente ele. Refazer um `GET /itens/{id}` seria chamada desperdiçada e uma janela para exibir número velho.

**M-02 — Registro não é repetido automaticamente.**
`POST` está fora da política de repetição do cliente HTTP (H-03). Falhou, quem decide se tenta de novo é a pessoa — repetir sozinho registraria a mesma saída duas vezes.

**M-03 — Não existe editar nem apagar.**
RN-01: movimentação é livro-caixa, não rascunho. Nenhuma tela oferece essas ações, e o texto da listagem diz o que fazer no lugar: registrar a movimentação inversa.

**M-04 — Quantidade é sempre positiva; o sinal está no tipo.**
O campo tem `min="0.001"`. O `+` e o `−` na listagem são formatação derivada de `tipo`, nunca do valor.

**M-05 — Saída não deixa saldo negativo — e quem diz isso é o backend.**
O formulário mostra o saldo disponível do item selecionado como apoio, mas não bloqueia. A validação real é o 422, cujo `detalhe` traz o disponível e aparece na faixa de erro. Bloquear no front duplicaria a regra e divergiria dela.

**M-06 — `dataHora` vazio significa agora.**
O campo é opcional; vazio manda `null` e o backend carimba a hora. Calcular "agora" no cliente introduziria o fuso do navegador numa decisão que é do servidor.

## Decisões

**M-D-01 — Tipo por dois botões, não por `<select>`.**
Entrada e saída são as duas ações do sistema e a escolha é constante. Dois alvos grandes, com o selecionado em `--primary`, custam um clique; um `select` custa dois e esconde metade da informação.

**M-D-02 — Após registrar, a tela confirma em vez de navegar.**
*Considerado voltar direto para a listagem.* Rejeitado: o `saldoResultante` é a informação que a pessoa quer ver, e registrar movimentações em sequência é o caso comum ("voltei do mercado"). A tela mostra o novo saldo e oferece "Registrar outra".

**M-D-03 — Saída em ciano, não em vermelho.**
`--accent-cyan` para `SAIDA`, `--success` para `ENTRADA`. Vermelho é reservado para erro e para urgência crítica; consumir um item é operação rotineira, não alarme.

## Estado

| Peça | Situação |
|---|---|
| `domain`, `application`, `infrastructure`, `ui` | implementado |
| Telas | implementadas e renderizadas contra backend falso |
| **Endpoints reais** | **não existem no backend** — a camada `api` de `movimentacao` ainda não foi escrita |
| Filtro por período (`de`/`ate`) | previsto no contrato, **sem controle na tela** — falta decidir se é seletor de intervalo ou atalhos ("últimos 30 dias") |
