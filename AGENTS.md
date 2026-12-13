# Apollo Android

App Android (Kotlin + Jetpack Compose) que mostra as finanças do Apollo no celular. Responda em português.

## Rotina de sessão
1. Ler `progress.md`, `features.json` e `git log --oneline -20`.
2. `bash init.sh`. Se a base estiver quebrada, consertar isso primeiro.
3. Pegar UMA funcionalidade com `passes: false` (ou a combinada) e fazer só ela.
4. Verificar de ponta a ponta: teste de unidade para regra de dados e, para tela, teste de UI do Compose no emulador (`./gradlew connectedDebugAndroidTest`) ou conferência no aparelho comparando com o `dashboard.html`. Só compilar não conta. No fim, `bash init.sh stop`.
5. Só então mudar `passes: true` (e preencher `issue`, se houver).
6. Atualizar `progress.md` (feito/estado/próximo), deixar o repo limpo e fazer commit na branch da issue (nunca na main; sem issue, não commitar e anotar no progress).

Antes de entregar (igual ao CI): `bash init.sh` verde.

## Fluxo
- Issue antes do código. Uma issue por funcionalidade; o id vai no campo `issue` do `features.json`.
- Branch `feat/<id-da-funcionalidade>` ou `fix/<assunto>` a partir da main.
- PR de até ~400 linhas alteradas (sem contar `features.json`, `progress.md` e arquivos gerados). Passou disso: dividir em PRs menores antes de abrir.
- Review antes do PR, sempre pela skill `abrir-pr`: um subagente de contexto limpo revisa o diff; os achados são corrigidos ou respondidos; só então a skill grava o selo `.git/review-ok` com o SHA do HEAD. O hook `.claude/hooks/pr-review-gate.sh` bloqueia `gh pr create` sem o selo do HEAD atual.
- CI (`.github/workflows/ci.yml`) roda `bash init.sh` em todo push e PR. PR só é mergeado com o CI verde.
- Push e PR só quando o Evilis pedir. Merge é sempre dele.

## Comandos
- `bash init.sh`: build debug, compila os testes de UI e roda os testes de unidade. `bash init.sh stop`: para o daemon do Gradle.
- `./gradlew connectedDebugAndroidTest`: testes de UI no emulador. Atenção: no fim ele desinstala o app, e o token salvo vai junto; no emulador com token, instale por cima (installDebug + installDebugAndroidTest) e rode com `adb shell am instrument -w com.evilis.apollo.test/androidx.test.runner.AndroidJUnitRunner`.
- `./gradlew installDebug`: instala no aparelho/emulador conectado.

## Estrutura
- `data/Dados.kt`: modelos `@Serializable` do `dados.json`. Campo novo no Python = campo novo aqui, com valor padrão.
- `data/Calculos.kt`: formatação pt-BR e regras portadas do JavaScript do painel (KPIs, fase do teto, dívida).
- `data/Github.kt`: token no Keystore e download pela API de conteúdo do GitHub (ETag).
- `data/ApolloRepository.kt`: cache em `noBackupFilesDir`.
- `ui/`: `ApolloViewModel` e uma tela por aba. `MainActivity.kt`: barra superior, abas, configurações.
- `app/src/test/resources/dados-exemplo.json`: fixture inventada para os testes.

## Regras
- Os dados vêm do `dados.json` que o `dashboard.py` do vault grava (repo privado `EvilisGlenio/apollo-finance-assistant`). O app só lê. Nunca escrever no vault pelo app.
- A regra de negócio fica no Python. O app só repete contas de exibição que o painel web também faz; ao portar uma, citar de onde veio e cobrir em `DadosTest`.
- Dados financeiros reais da família: nunca colocar valores reais, token ou o `dados.json` real no repositório, em logs ou em fixtures.
- Sem dependência nova sem necessidade clara; as versões seguem as do TodoList (`gradle/libs.versions.toml`).
- Push/PR só quando o Evilis pedir. Sem abstração "para depois".
