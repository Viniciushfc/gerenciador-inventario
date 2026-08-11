# Design system

Os tokens vivem em `src/app/globals.css`. Este documento diz **o que cada um significa** — a regra que decide qual usar, e não a lista de hexadecimais, que o CSS já tem.

## Regra que vale antes de todas

**Nenhum componente escreve cor literal.** Nem `#4F46C8`, nem `rgb(...)`, nem `red`. Só `var(--token)`.

Hexadecimal solto em CSS Module é cor que não acompanha uma mudança de paleta e que ninguém encontra em uma busca — porque ninguém lembra do valor exato seis meses depois. Se a cor de que você precisa não existe como token, ou você está usando o token errado, ou falta um token — e aí ele entra aqui junto com o motivo.

## Identidade

| Token | Uso |
|---|---|
| `--primary` | ação principal da tela. **Uma por tela.** |
| `--primary-hover` | estado hover/active da ação principal |
| `--secondary` | ação de apoio que ainda precisa de peso visual |
| `--accent` | destaque pontual: item selecionado, anel de foco |
| `--accent-cyan` | contraponto ao roxo — gráfico, saída de estoque, indicador neutro |

`--primary` marcando três botões na mesma tela não destaca nenhum. Se a tela parece precisar disso, o que ela precisa é de hierarquia.

## Estrutura

| Token | Uso |
|---|---|
| `--sidebar` | navegação lateral. Único fundo escuro do sistema. |
| `--background` | fundo da aplicação — o cinza-azulado que faz o branco do cartão aparecer |
| `--surface` | cartão, tabela, modal: o que "flutua" sobre o fundo |
| `--border` | divisória e contorno de campo |

`--background` e `--surface` são o par que dá profundidade sem sombra pesada. Cartão branco sobre fundo branco precisa de borda forte para existir; sobre `--background` ele se separa sozinho.

## Tipografia

| Token | Uso |
|---|---|
| `--text-primary` | texto que se lê: nome do item, saldo, título |
| `--text-secondary` | texto de apoio: rótulo, legenda, placeholder, unidade |
| `--text-on-dark` | texto sobre `--sidebar` e sobre botão primário |
| `--text-on-dark-muted` | apoio sobre fundo escuro |

`--text-secondary` sobre `--background` passa em AA para texto normal. Não use para texto pequeno em cima de cor saturada.

## Estados do estoque

Aqui a cor **é informação**, não decoração. O mapeamento é direto no enum `Urgencia` do módulo `reposicao`:

| Urgência | Condição | Token | Leitura |
|---|---|---|---|
| `CRITICA` | `saldoAtual == 0` | `--danger` | acabou |
| `ALTA` | `saldoAtual <= estoqueMinimo * 0.5` | `--warning` | acaba antes da próxima compra |
| `NORMAL` | `saldoAtual < estoqueMinimo` | `--info` | está na hora |
| — | `saldoAtual >= estoqueMinimo` | `--success` | em dia, fora da lista |

E no módulo `movimentacao`:

| Tipo | Token |
|---|---|
| `ENTRADA` | `--success` |
| `SAIDA` | `--accent-cyan` |

**Cor nunca é o único sinal.** Daltonismo vermelho-verde é comum, e a lista de reposição é lida com pressa. Todo estado carrega também texto ou ícone — é por isso que o badge de urgência escreve "Crítica", não só pinta de vermelho.

## Derivados

Nascem dos tokens acima com `color-mix`, não como uma segunda tabela de hexadecimais para manter sincronizada na mão:

| Token | Para quê |
|---|---|
| `--primary-soft`, `--success-soft`, `--warning-soft`, `--danger-soft`, `--info-soft` | fundo de badge, faixa de alerta, linha destacada |
| `--focus-ring` | anel de foco de teclado |
| `--radius-sm/md/lg` | 6px campo e badge · 10px botão · 16px cartão |
| `--shadow-sm/md` | elevação de cartão · de menu e modal |

O texto do badge usa a cor **cheia** sobre o fundo `-soft`. Exceção: `--warning` puro não passa contraste sobre fundo claro, então o texto do badge de tom `alerta` é escurecido com `color-mix` — está em `Badge.module.css`.

O `Badge` recebe `tom`, não urgência: `tom="perigo"`, nunca `urgencia="CRITICA"`. Quem traduz domínio em tom é o módulo dono, e é o que mantém `shared/ui` reutilizável (regra S-03).

## Decisões

**DS-01 — Tokens em CSS puro, não em objeto TypeScript.**
Cor é apresentação; CSS Modules já carrega tudo sem JavaScript e sem re-render. Um `tema.ts` obrigaria componente de servidor a virar cliente só para pintar.

**DS-02 — Nomes dos tokens em inglês, código em português.**
A paleta chegou nomeada (`--primary`, `--surface`, `--danger`) e renomear introduziria uma tradução que ninguém pediu. A linguagem ubíqua do domínio — `saldo`, `estoqueMinimo`, `urgencia` — continua em português, como manda `docs/CONTRATO-API.md`. A fronteira é clara: token de cor é vocabulário de design, não de domínio.

**DS-03 — `color-mix` em vez de variações fixas.**
Fundo de badge derivado da própria cor de origem. Trocar `--danger` arrasta `--danger-soft` junto. Custo: `color-mix` exige navegador de 2023 em diante — aceitável para uso doméstico em navegador atualizado.

**DS-04 — Sem modo escuro por enquanto.**
A paleta veio só na versão clara, e o scaffold do Next trazia um `prefers-color-scheme: dark` que invertia fundo e texto — brigando com ela. Foi removido: um modo escuro inventado aqui seria identidade decidida por acaso.
*Quando entrar, entra como `[data-tema="escuro"]` redefinindo os mesmos tokens — nenhum componente muda. `--sidebar` já é escuro e serve de ponto de partida.*

**DS-05 — Sem framework de estilo.**
Coerente com D-02 de `docs/ARQUITETURA.md`. CSS Modules já dá escopo por componente, e os tokens dão consistência. Tailwind resolveria a mesma coisa com uma dependência e um segundo vocabulário de cor concorrendo com estes tokens.

## Estado

| Peça | Situação |
|---|---|
| Tokens em `globals.css` | aplicado |
| Base: `body`, links, foco visível, seleção | aplicado |
| Metadata e `themeColor` do app | aplicado |
| Componentes de `shared/ui` | implementados: `Botao`, `Badge`, `Cartao`, `Campo`/`Entrada`/`Selecao`/`AreaDeTexto`, `Tabela`, `Paginacao`, `EstadoVazio`, `FaixaDeErro`, `Carregando`, `CabecalhoDaPagina` |
| Escala de espaçamento e tipografia | **não definida** — os valores nos CSS Modules ainda são pontuais. Vira token quando a repetição justificar. |
| Contraste conferido | `--text-secondary` sobre `--background` e o badge de urgência alta. O resto ainda não foi medido. |
| Layout responsivo | sidebar vira faixa horizontal abaixo de 780px; tabelas rolam dentro do próprio container. **Não testado em aparelho real** |
