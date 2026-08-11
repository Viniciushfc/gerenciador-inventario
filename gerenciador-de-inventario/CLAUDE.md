# Gerenciador de Inventário

Inventário doméstico: registra o que entra e o que sai dos itens da casa e gera a lista do que falta comprar. Java 21 + Spring Boot 4.1, Maven.

## Como este projeto trabalha: Spec Driven Development

**O spec vem antes do código. Sempre.**

Cada módulo tem um `spec/SPEC.md` que vive dentro do próprio pacote do módulo. Ele não é documentação escrita depois pra explicar o código — ele é a fonte da verdade que o código implementa. Quando os dois divergem, **o spec está certo e o código está errado**, até que alguém decida conscientemente o contrário e atualize o spec.

### O ciclo

```
1. LER      o SPEC.md do módulo afetado (e o dos módulos vizinhos que ele toca)
2. ATUALIZAR o spec com a mudança pretendida — incluindo o "por quê"
3. IMPLEMENTAR o código conforme o spec atualizado
4. TESTAR    cada regra de negócio do spec tem teste que a nomeia
5. VERIFICAR ./mvnw test — inclui o teste de arquitetura
```

Pular o passo 2 é o erro que mata SDD. Se você implementou algo que o spec não descreve, o spec ficou desatualizado no instante do commit e a próxima sessão vai partir de informação falsa.

### Onde ficam as coisas

| O quê | Onde |
|---|---|
| Visão geral da arquitetura | `docs/ARQUITETURA.md` |
| Modelo de domínio e regras | `docs/DOMINIO.md` |
| Spec de um módulo | `src/main/java/.../inventario/<modulo>/spec/SPEC.md` |
| Skill que reidrata o contexto de um módulo | `.claude/skills/modulo-<nome>/SKILL.md` |

Os `spec/` ficam dentro do pacote Java de propósito: o spec e o código que ele governa se movem juntos, aparecem no mesmo diff e ninguém precisa lembrar de procurar em `docs/`. Markdown dentro de `src/main/java` é ignorado pelo compilador e não entra no jar.

## Antes de mexer em qualquer módulo

Invoque a skill do módulo (`/modulo-catalogo`, `/modulo-movimentacao`, `/modulo-reposicao`). Ela carrega o spec, as fronteiras e as decisões já tomadas — inclusive as que foram rejeitadas e por quê. Isso evita refazer discussão encerrada.

## Regras de arquitetura — inegociáveis

Detalhes em `docs/ARQUITETURA.md`. O resumo operacional:

1. **A fronteira é o módulo.** `catalogo`, `movimentacao`, `reposicao`, `shared`.
2. **Um módulo só enxerga o `application` dos outros.** Nunca importe `domain`, `infrastructure` ou `api` de outro módulo.
3. **Dependência aponta pra dentro.** `api`/`infrastructure` → `application` → `domain`. `domain` não importa Spring.
4. **Sem ciclos entre módulos.**
5. **`shared` não conhece módulo nenhum.**

`ArquiteturaTest` quebra o build se qualquer uma dessas for violada. Quando ele falhar, não contorne o teste — reveja o design.

## Estilo de código

Código Limpo, aplicado com julgamento e não como ritual:

- **Nomes revelam intenção.** `quantidadeDisponivel`, não `qtd`. `registrarSaida`, não `processar`. O nome do domínio em português, consistente com `docs/DOMINIO.md`.
- **Funções pequenas, um nível de abstração.** Se um método mistura "validar regra de negócio" com "montar SQL", são dois métodos.
- **Sem comentário que repete o código.** Comentário explica *por que*, nunca *o quê*. Se precisa explicar o *o quê*, renomeie.
- **Erros por exceção, não por código de retorno.** Nunca retorne `null` pra sinalizar ausência — `Optional` ou exceção.
- **Objetos de domínio protegem seus invariantes.** Se `Item.saldo` nunca pode ser negativo, quem garante isso é `Item`, não o service.
- **Teste nomeia a regra.** `naoDeveRegistrarSaidaQuandoSaldoInsuficiente()` — o nome do teste é a regra do spec em código.

## Comandos

```bash
./mvnw spring-boot:run     # sobe a aplicação
./mvnw test                # testes, incluindo o de arquitetura
./mvnw clean verify        # build completo
```
