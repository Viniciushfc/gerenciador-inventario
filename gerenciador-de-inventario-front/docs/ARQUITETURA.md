# Arquitetura do front

## Decisão central

**A fronteira é o módulo, não a camada** — a mesma decisão do backend, pelo mesmo motivo.

Abrir `src/` e ver `components/`, `hooks/`, `services/` diz qual framework está em uso e nada sobre o que o sistema faz. Aqui a raiz do código grita o domínio: `catalogo`, `movimentacao`, `reposicao`. As camadas existem, mas **dentro** de cada módulo.

Os nomes dos módulos são idênticos aos do backend de propósito. Uma mudança de domínio atravessa os dois repositórios pela mesma pasta.

```
src/
├── app/         rotas do Next (App Router) — casca fina
└── modules/
    ├── shared/          kernel comum — não conhece nenhum módulo
    ├── catalogo/        o que existe na casa
    ├── movimentacao/    o que entra e o que sai
    └── reposicao/       o que falta comprar
```

## Anatomia de um módulo

Todo módulo tem a mesma forma. A previsibilidade é o que permite abrir um módulo que você não escreveu e saber onde as coisas estão.

```
<modulo>/
├── spec/             especificação viva (markdown)
├── domain/           tipos e regras puras — sem React, sem fetch
├── application/      casos de uso: o que a tela pode pedir
├── infrastructure/   adapters: fala com a API via shared/http
├── ui/               componentes React do módulo
└── index.ts          fronteira pública
```

### A regra de dependência

As setas apontam **para dentro**.

```
ui ───────────┐
              ├──▶ application ──▶ domain
infrastructure ┘
```

| Camada | Pode importar | Nunca importa |
|---|---|---|
| `domain` | nada além do JS padrão e `shared/domain` | React, `fetch`, `shared/http`, DTOs da API |
| `application` | `domain`, ports que ela declara | `ui`, `fetch` direto |
| `infrastructure` | `application`, `domain`, `shared/http` | `ui` |
| `ui` | `application`, `domain` | `infrastructure` |

O ponto sutil, igual ao do backend: `application` declara o que precisa (a interface), `infrastructure` fornece a implementação que fala HTTP. É isso que permite testar um caso de uso sem servidor no ar.

### O que é público em um módulo

Um módulo expõe **apenas o que está em `index.ts`** — que re-exporta `domain` e `application`. `infrastructure` e `ui` são privados.

Na prática: se `movimentacao` precisa listar itens para o seletor, ela **não** importa `catalogo/infrastructure/ItemHttp`. Ela chama o caso de uso publicado em `catalogo`.

```ts
import { listarItens } from '@/modules/catalogo';        // ✅
import { ItemHttp } from '@/modules/catalogo/infrastructure/ItemHttp';  // ❌
```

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

┌───────────┐
│ reposicao │  ◀── consome read model pronto; não depende de ninguém além de shared
└───────────┘
```

- `shared` não depende de módulo nenhum. Se precisar, o design está errado.
- `catalogo` é o núcleo. Não conhece `movimentacao` nem `reposicao`.
- `movimentacao` → `catalogo` (escolher o item).
- `reposicao` não depende de `catalogo`: o backend já entrega a lista agrupada e classificada.
- **Nenhum ciclo.**

## O papel de `src/app`

O App Router é **transporte de rota, não lugar de lógica**. Um arquivo em `app/` deve:

1. ler parâmetros da URL;
2. chamar um caso de uso de um módulo;
3. renderizar um componente do `ui` daquele módulo.

Regra de negócio, chamada de API e montagem de estado não moram ali. Se um `page.tsx` passar de umas poucas dezenas de linhas, provavelmente engoliu algo que pertence a um módulo.

```
app/
├── layout.tsx                              shell: sidebar + navegação
├── navegacao.tsx                           client component: só marca o link ativo
├── error.tsx, not-found.tsx
├── page.tsx                                → reposicao (a pergunta que motivou o projeto)
├── itens/
│   ├── page.tsx                            → catalogo
│   ├── novo/page.tsx                       → catalogo
│   └── [identificador]/
│       ├── editar/page.tsx                 → catalogo
│       └── extrato/page.tsx                → movimentacao
├── categorias/page.tsx                     → catalogo
└── movimentacoes/
    ├── page.tsx                            → movimentacao
    └── nova/page.tsx                       → movimentacao
```

`/itens/[identificador]/extrato` mora sob `itens` na URL mas renderiza componente de `movimentacao`: a URL segue o recurso que a pessoa tem em mãos (o item), e o módulo dono do extrato é quem sabe desenhá-lo. `app/` é justamente a camada onde essa costura é permitida.

## Como a fronteira é garantida

No backend, `ArquiteturaTest` (ArchUnit) quebra o build quando uma regra é violada. **O front ainda não tem equivalente** — hoje a fronteira depende de revisão, o que a experiência diz que não basta: um `import` distraído derruba o design em trinta segundos.

Pendência aberta, em ordem de preço:

1. Regra de ESLint `no-restricted-imports` proibindo `@/modules/*/infrastructure` e `@/modules/*/ui` fora do próprio módulo — barato, cobre o caso mais comum.
2. `eslint-plugin-boundaries` para o grafo inteiro — mais completo, custa uma dependência.

Até isso existir, a checagem é manual e mora na skill de cada módulo.

## Decisões

**D-01 — Next.js com App Router.**
Server Components deixam a listagem inicial vir pronta do servidor, sem cascata de spinners. As extensões de cache do `fetch` (`revalidate`, `tags`) são o que o `shared/http` expõe em `OpcoesDaChamada`.

**D-02 — Sem biblioteca externa no momento.**
Nem cliente HTTP, nem framework de estilo, nem gerenciador de estado. O projeto é doméstico e vai ficar parado entre sessões; cada dependência é superfície de atualização e de quebra. Estilo por CSS Modules sobre os tokens de cor de `docs/DESIGN-SYSTEM.md`, ambos nativos do Next.
*Reversível: se uma tela pedir Tailwind ou o cache de servidor pedir React Query, a decisão se revisita com o motivo escrito aqui.*

**D-03 — Português no código, seguindo `docs/DOMINIO.md` do backend.**
`quantidadeSugerida`, não `suggestedQuantity`. A linguagem ubíqua atravessa os dois repositórios. Verbos HTTP (`get`, `post`) continuam em inglês: são nomes de protocolo, não de domínio.

**D-04 — Um módulo por módulo do backend, com o mesmo nome.**
*Considerado um único módulo `inventario` no front, já que a UI é pequena.* Rejeitado: a UI cresce por tela, e telas se agrupam exatamente pelos mesmos três assuntos. Nomes iguais também tornam óbvio qual spec do backend ler.

**D-05 — `Pagina<T>` e erros próprios na borda.**
O front não consome `content`/`totalElements` nem `ErroResponse` direto. `shared/http` traduz. Uma mudança de configuração do backend não deve atravessar até o componente.
