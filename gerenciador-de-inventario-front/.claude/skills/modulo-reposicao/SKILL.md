---
name: modulo-reposicao
description: Carrega o contexto do módulo reposicao do front (lista do que falta comprar) antes de qualquer alteração nele. Use ao mexer em lista de compras, itens abaixo do mínimo, urgência, agrupamento por categoria, ou qualquer coisa em src/modules/reposicao.
---

# Módulo `reposicao` (front)

Você vai mexer na tela que é a razão de existir do sistema: o que preciso comprar. Carregue o contexto antes de escrever qualquer linha.

## 1. Leia os specs

```
src/modules/reposicao/spec/SPEC.md
docs/CONTRATO-API.md
../gerenciador-de-inventario/src/main/java/com/github/viniciushfc/inventario/reposicao/spec/SPEC.md
```

⚠️ **No backend, este módulo só tem spec — nenhuma linha de código.** Nada responde em `/reposicao` hoje. Se a tarefa exige dados reais, o trabalho começa no backend.

## 2. Fronteiras deste módulo

- Depende só de `shared`. **Não conhece** `catalogo` nem `movimentacao`: consome um read model pronto.
- **Somente leitura.** Nenhum `POST`, `PUT` ou `DELETE`. Se a tarefa pede escrever algo, ela pertence a outro módulo — ou é uma decisão de spec a tomar antes (ver "A decidir": marcar item como já pego).

## 3. O que é fácil errar aqui

**Reordenar a lista na tela.** A ordem vem do backend: categoria alfabética, e dentro do grupo urgência desc, depois nome asc. Não é estética — a lista é lida caminhando pelos corredores do mercado, e o mais urgente vem primeiro para o caso de faltar tempo. Reordenar desfaz uma decisão de domínio.

**Recalcular urgência ou quantidade sugerida.** O backend classifica e calcula. Repetir a conta aqui cria duas verdades que divergem no dia em que o limiar mudar.

**Esquecer que esta tela é usada em pé, no mercado, com uma mão.** Alvos grandes, contraste alto, nada que dependa de hover. É a única tela do sistema com esse requisito; as outras são de mesa.

**Tratar lista vazia como erro.** Lista vazia é a melhor resposta possível: não falta nada. Merece uma tela própria, não um estado vazio genérico.

## 4. Ao terminar

1. Atualize o `SPEC.md` — seção **Estado** e as perguntas de "A decidir" que você respondeu, com o porquê.
2. `npx tsc --noEmit && npm run lint && npm run build`.

Se você implementou algo que o spec não descreve, o trabalho não acabou.
