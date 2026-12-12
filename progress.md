# Progresso (passagem de turno, a mais recente no topo)

## 2026-12-12 — repositório, CI e issues
- Feito: repositório privado EvilisGlenio/apollo-android criado e main publicada; pasta do PC ligada ao git e aberta no Android Studio. Primeiro run do GitHub Actions na main passou (bash init.sh: compila com o AGP e roda os testes), então `ci` ficou passes:true. Tasks viraram as issues #1 a #11 (milestones "v1 — MVP" e "v2") no Project "Apollo Android" (https://github.com/users/EvilisGlenio/projects/3); o campo `issue` do features.json aponta para #2 a #11 (a #1 é a tarefa do vault, sem item no features.json; `dados-parser` e `ci` não têm issue). Esta mudança foi na branch chore/vincular-issues, sem issue, a pedido do Evilis.
- Estado: app compila no CI; `bash init.sh` ainda não foi rodado no PC. O CI só dispara em push na main e em PR, não em push de outras branches. A #1 (merge do dados.json no vault do Apollo) bloqueia a #2 e o teste de ponta a ponta das telas.
- Próximo: Evilis faz o merge da branch app-android-dados-json no vault e roda dashboard.py + salvar.py; depois a #2 (dados-github) com token real no aparelho.

## 2026-12-11 — esqueleto e harness criados
- Feito: projeto criado a partir do TodoList (AGP 9.5.3, Kotlin 2.2.10, Compose BOM 2026.02.01, minSdk 26). Camada de dados (Dados, Calculos, Github com ETag e token no Keystore, ApolloRepository com cache). Telas v1 escritas: Visão geral, Orçamento, Metas, Lançamentos, com barra inferior, puxar para atualizar e tema claro/escuro. Harness no formato da Forja (AGENTS.md, features.json, progress.md, init.sh).
- Estado: DadosTest (8 testes) passou numa build JVM separada e o parser leu o dados.json real (933 lançamentos) sem erro. O app inteiro AINDA NÃO foi compilado com o Android Gradle Plugin. Sem git iniciado. O dados.json só existe depois do merge da branch app-android-dados-json no vault e de rodar dashboard.py + salvar.py. Gráficos em Compose puro (sem Vico).
- Próximo: `git init` + primeiro commit; `bash init.sh` no PC e corrigir o que aparecer; depois a funcionalidade dados-github.
