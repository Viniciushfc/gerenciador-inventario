---
name: novo-modulo
description: Cria um novo módulo do inventário seguindo o padrão do projeto — estrutura de pacotes, spec inicial e skill de contexto. Use ao adicionar um domínio novo (financeiro, lote/validade, locais de armazenamento, acesso/usuários, sessão de compra) ou quando pedirem "criar um módulo".
---

# Criar um módulo novo

Módulos deste projeto têm todos a mesma forma. Antes de criar um, confirme que ele merece existir.

## 1. Antes de criar: isto é mesmo um módulo?

Um módulo novo se justifica quando o candidato tem **domínio próprio** — vocabulário, regras e ciclo de vida que não são de nenhum módulo existente.

Não é módulo:
- um endpoint a mais sobre dados que já são de outro módulo → é caso de uso lá;
- uma tabela auxiliar sem regra própria → é `domain` de quem a usa;
- utilitário técnico compartilhado → é `shared`, e só depois de duplicar em dois módulos.

Se depois de criar o módulo ele só faria sentido junto de outro, os dois eram um só.

**Verifique o grafo:** o módulo novo pode depender de existentes, mas nenhum existente pode passar a depender dele. Se precisar, você inverteu a direção — reveja antes de escrever código.

## 2. Estrutura

```
src/main/java/com/github/viniciushfc/inventario/<modulo>/
├── spec/             SPEC.md
├── domain/           entidades, enums, regras puras — sem Spring
├── application/       casos de uso + API pública do módulo
├── infrastructure/   repositórios JPA, adapters de port
└── api/              controllers + DTOs
```

Todas as cinco pastas, sempre — mesmo que alguma comece vazia. A previsibilidade é o que faz um módulo desconhecido ser navegável.

## 3. Escreva o `spec/SPEC.md` **antes** do código

Use os specs existentes como molde. As seções são fixas:

```markdown
# Módulo `<nome>`
> Uma linha: o que este módulo faz.

## Propósito
## Fronteira          ← depende de / é dependido por / não conhece / API pública
## Modelo (`domain`)  ← tabela de campos com invariantes
## Casos de uso (`application`)
## Regras             ← <PREFIXO>-01, -02... cada uma vira teste
## API REST (`api`)   ← rotas + exemplo de request/response
## Decisões           ← D-01... incluindo o que foi REJEITADO e por quê
## Estado             ← checklist do que está implementado
```

A seção **Decisões** é a que faz o SDD funcionar em sessões futuras. Registre as alternativas descartadas com o motivo — sem isso, a próxima sessão reabre discussão encerrada e às vezes desfaz a decisão sem saber.

## 4. Crie a skill do módulo

`.claude/skills/modulo-<nome>/SKILL.md`, com frontmatter `name` e `description` (a description precisa citar os termos que a pessoa usaria — é por ela que a skill é encontrada). Conteúdo:

1. onde está o spec;
2. as fronteiras do módulo;
3. **o que é fácil errar aqui** — a parte de maior valor: as armadilhas concretas, não princípios genéricos;
4. o que fazer ao terminar.

## 5. Registre no resto do projeto

- `docs/ARQUITETURA.md` → grafo de dependência entre módulos
- `docs/DOMINIO.md` → linguagem ubíqua e, se saiu de lá, remova de "Fora de escopo"
- `ArquiteturaTest` → adicione o módulo à lista de fatias verificadas
- `README.md` → tabela de módulos

## 6. Regras que o módulo novo herda

- Só expõe `application`. `domain`, `infrastructure` e `api` são privados.
- Dependência aponta pra dentro: `api`/`infrastructure` → `application` → `domain`.
- `domain` não importa Spring.
- Nenhum ciclo entre módulos.
- Referência a entidade de outro módulo é por `UUID`, nunca `@ManyToOne`.

`./mvnw test` precisa passar antes de considerar o módulo criado.
