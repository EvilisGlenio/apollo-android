# Progresso (passagem de turno, a mais recente no topo)

## 2026-12-11 — esqueleto e harness criados
- Feito: projeto criado a partir do TodoList (AGP 9.5.3, Kotlin 2.2.10, Compose BOM 2026.02.01, minSdk 26). Camada de dados (Dados, Calculos, Github com ETag e token no Keystore, ApolloRepository com cache). Telas v1 escritas: Visão geral, Orçamento, Metas, Lançamentos, com barra inferior, puxar para atualizar e tema claro/escuro. Harness no formato da Forja (AGENTS.md, features.json, progress.md, init.sh).
- Estado: DadosTest (8 testes) passou numa build JVM separada e o parser leu o dados.json real (933 lançamentos) sem erro. O app inteiro AINDA NÃO foi compilado com o Android Gradle Plugin. Sem git iniciado. O dados.json só existe depois do merge da branch app-android-dados-json no vault e de rodar dashboard.py + salvar.py. Gráficos em Compose puro (sem Vico).
- Próximo: `git init` + primeiro commit; `bash init.sh` no PC e corrigir o que aparecer; depois a funcionalidade dados-github.
