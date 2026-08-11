@AGENTS.md

# Gerenciador de Inventário — Front

Interface do inventário doméstico: cadastrar itens, registrar o que entra e o que sai, e mostrar a lista do que falta comprar. Next.js 16 (App Router), React 19, TypeScript.

O backend vive em `../gerenciador-de-inventario` (Java 21 + Spring Boot 4.1) e é a fonte da verdade do domínio.

> `AGENTS.md`, importado acima, é gerado pelo próprio Next: esta versão tem mudanças que quebram compatibilidade com o que você aprendeu. Antes de escrever código de framework (rotas, layouts, cache, Server Actions), leia o guia em `node_modules/next/dist/docs/`.

## Como este projeto trabalha: Spec Driven Development

**O spec vem antes do código. Sempre.** — a mesma regra do backend.

Cada módulo tem um `spec/SPEC.md` dentro do próprio módulo. Ele não é documentação escrita depois para explicar o código — é a fonte da verdade que o código implementa. Quando os dois divergem, **o spec está certo e o código está errado**, até que alguém decida conscientemente o contrário e atualize o spec.

### O ciclo

```
1. LER      o SPEC.md do módulo afetado (e o dos módulos vizinhos que ele toca)
2. ATUALIZAR o spec com a mudança pretendida — incluindo o "por quê"
3. IMPLEMENTAR o código conforme o spec atualizado
4. VERIFICAR npx tsc --noEmit && npm run lint && npm run build
```

Pular o passo 2 é o erro que mata SDD. Se você implementou algo que o spec não descreve, o spec ficou desatualizado no instante do commit e a próxima sessão vai partir de informação falsa.

### Onde ficam as coisas

| O quê | Onde |
|---|---|
| Visão geral da arquitetura | `docs/ARQUITETURA.md` |
| Contrato com o backend | `docs/CONTRATO-API.md` |
| Paleta e tokens de cor | `docs/DESIGN-SYSTEM.md` |
| Spec de um módulo | `src/modules/<modulo>/spec/SPEC.md` |
| Spec do cliente HTTP | `src/modules/shared/http/spec/SPEC.md` |
| Skill que reidrata o contexto de um módulo | `.claude/skills/modulo-<nome>/SKILL.md` |

Os `spec/` ficam dentro do módulo de propósito: o spec e o código que ele governa se movem juntos, aparecem no mesmo diff e ninguém precisa lembrar de procurar em `docs/`.

## Antes de mexer em qualquer módulo

Invoque a skill do módulo (`/modulo-http`, `/modulo-catalogo`, `/modulo-movimentacao`, `/modulo-reposicao`). Ela carrega o spec, as fronteiras e as decisões já tomadas — inclusive as rejeitadas e por quê. Isso evita refazer discussão encerrada.

Para criar um módulo novo: `/novo-modulo`.

## Regras de arquitetura — inegociáveis

Detalhes em `docs/ARQUITETURA.md`. O resumo operacional:

1. **A fronteira é o módulo.** `catalogo`, `movimentacao`, `reposicao`, `shared`.
2. **Um módulo só enxerga o `index.ts` dos outros.** Nunca importe `infrastructure` ou `ui` de outro módulo.
3. **Dependência aponta para dentro.** `ui`/`infrastructure` → `application` → `domain`. `domain` não importa React nem `fetch`.
4. **Sem ciclos entre módulos.**
5. **`shared` não conhece módulo nenhum.**
6. **Só `shared/http` chama a rede.** Um `fetch` em qualquer outro lugar é erro de design.
7. **`src/app` é casca.** Rota lê parâmetro, chama caso de uso, renderiza componente. Nada mais.

O backend tem `ArquiteturaTest` quebrando o build quando uma dessas cai. **Aqui ainda não existe equivalente** — a checagem é manual até a regra de ESLint entrar (pendência registrada em `docs/ARQUITETURA.md`).

## Estilo de código

Código Limpo, aplicado com julgamento e não como ritual:

- **Nomes revelam intenção,** em português, seguindo `docs/CONTRATO-API.md`. `quantidadeSugerida`, não `qtd` nem `suggestedQuantity`. Verbos HTTP (`get`, `post`) ficam em inglês — são nomes de protocolo.
- **Funções pequenas, um nível de abstração.** Se uma função mistura "decidir a regra" com "montar a URL", são duas.
- **Sem comentário que repete o código.** Comentário explica *por quê*, nunca *o quê*. Se precisa explicar o *o quê*, renomeie.
- **Erro é exceção, não valor de retorno.** Nunca devolva `null` ou `{ erro }` para sinalizar ausência ou falha.
- **`domain` é puro.** Sem React, sem rede, sem `window`. Se precisa de um deles, está na camada errada.
- **Componente burro por padrão.** Regra de negócio dentro do componente é regra que não dá para reaproveitar nem verificar.
- **Cor só por token.** Nenhum hexadecimal em CSS Module. Ver `docs/DESIGN-SYSTEM.md`.
- **Sem dependência nova sem decisão registrada.** Ver D-02 em `docs/ARQUITETURA.md`.

## Comandos

```bash
npm run dev              # sobe o front em http://localhost:3000
npm run build            # build de produção
npm run lint             # ESLint
npx tsc --noEmit         # checagem de tipos
```

O backend sobe em `../gerenciador-de-inventario` com `./mvnw spring-boot:run` (porta 8080).

## Configuração

`.env.local` (copie de `.env.example`):

```
API_URL=http://localhost:8080
```

Sem essa variável, o padrão é `http://localhost:8080`. Ela é usada pelo servidor do Next — chamadas server-side e o proxy `/api/*` do `next.config.ts`; no navegador a chamada é relativa, e é assim que o CORS fica resolvido sem tocar no backend.

O prefixo `/api/v1` já está na `baseUrl` do cliente — não repita no caminho da chamada.
