---
name: abrir-pr
description: Revisar o diff com um subagente de contexto limpo, conferir tamanho e CI local, gravar o selo de review e abrir o PR do app Apollo. Use sempre que for abrir um PR neste repositório.
---

1. Confirme que o Evilis pediu o PR. Sem pedido, pare aqui.
2. Garanta que está na branch da issue, com tudo commitado (`git status` limpo).
3. Rode `bash init.sh`. Vermelho: conserte antes de seguir.
4. Rode `bash .claude/hooks/tamanho-pr.sh`. Acima de 400 linhas: proponha como dividir e pare.
5. Review: chame UM subagente (Agent, tipo general-purpose) com contexto limpo. Passe só o pedido da issue, o `AGENTS.md` e a saída de `git diff origin/main...HEAD`, sem a sua opinião. Peça bugs, regra do AGENTS quebrada (dados reais em fixture, escrita no vault, dependência nova), cálculo divergente do painel web e teste faltando, cada achado com arquivo:linha e gravidade.
6. Corrija o que for real, commite e volte ao passo 3. O que não for corrigir, responda no corpo do PR.
7. Grave o selo: `git rev-parse HEAD > "$(git rev-parse --git-dir)/review-ok"`.
8. Faça push da branch e abra o PR com: resumo, issue (`Closes #N`), como testei (comandos e o que vi no emulador), achados do review e o que ficou de fora.
9. Atualize o `progress.md` com o link do PR.
