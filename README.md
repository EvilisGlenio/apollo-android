<p align="center">
  <img src="docs/img/capa.png" alt="Apollo: as finanças da casa no celular, com as telas Orçamento, Visão geral e Futuro" width="100%">
</p>

<p align="center">
  <a href="https://github.com/EvilisGlenio/apollo-android/actions/workflows/ci.yml"><img src="https://github.com/EvilisGlenio/apollo-android/actions/workflows/ci.yml/badge.svg?branch=main" alt="Situação do CI"></a>
  <img src="https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.2">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose com Material 3">
  <img src="https://img.shields.io/badge/Android-8.0%2B-34A853?logo=android&logoColor=white" alt="Android 8.0 ou mais novo">
</p>

O **Apollo** é um app Android que mostra as finanças da casa no celular: quanto tem nas contas, para onde o dinheiro foi, quanto falta para cada meta e se a aposentadoria fecha. É **só leitura** e, depois da primeira atualização, **abre sem internet**. O app repete as contas de um painel web que já existia.

> Todas as imagens desta página usam [dados fictícios](docs/dados-demo.json).

## Telas

| Visão geral | Orçamento | Metas |
|:---:|:---:|:---:|
| <img src="docs/img/visao.png" alt="Tela Visão geral" width="250"> | <img src="docs/img/orcamento.png" alt="Tela Orçamento" width="250"> | <img src="docs/img/metas.png" alt="Tela Metas" width="250"> |
| Resumo do mês, dinheiro nas contas, renda, consumo e a meta de agora | Quanto já foi gasto e quanto resta do teto de cada categoria | Quanto falta, o prazo e o ritmo por mês para chegar lá |

| Lançamentos | Futuro | Gastos planejados |
|:---:|:---:|:---:|
| <img src="docs/img/lancamentos.png" alt="Tela Lançamentos" width="250"> | <img src="docs/img/futuro.png" alt="Tela Futuro" width="250"> | <img src="docs/img/planejados.png" alt="Tela Gastos planejados" width="250"> |
| Busca e filtros por mês, conta, tipo e categoria | Simulação da aposentadoria e dos projetos da família | O que falta comprar ou consertar, por prioridade |

A aba **Planos** completa o app: os passos do plano, a reserva mês a mês, a carteira e os marcos de investimento.

<table>
  <tr>
    <td align="center"><img src="docs/img/visao-grafico.png" alt="Gráfico de renda e consumo por mês" width="250"></td>
    <td align="center"><img src="docs/img/visao-escuro.png" alt="Visão geral no tema escuro" width="250"></td>
  </tr>
  <tr>
    <td align="center">Renda × consumo, com a sobra de cada mês</td>
    <td align="center">Tema claro e escuro</td>
  </tr>
</table>

## Como funciona

O Apollo não tem servidor. As finanças ficam em arquivos de texto num repositório privado, e um script gera um único `dados.json` com tudo o que o painel mostra. O app baixa só esse arquivo.

```mermaid
flowchart LR
    A["Vault privado<br>CSV e notas"] -->|dashboard.py| B["dados.json"]
    B -->|salvar.py| C["Repositório<br>privado no GitHub"]
    C -->|"API de conteúdo<br>token só de leitura"| D["App Apollo"]
    D --> E["Cópia no aparelho<br>para abrir sem internet"]
```

- **Economia de dados:** o app manda o `ETag` da última cópia, e o GitHub só devolve o arquivo quando ele mudou.
- **Privacidade:** o token é criptografado com o Android Keystore. A cópia dos dados fica fora do backup do Android.
- **Só leitura:** o app nunca escreve no repositório dos dados.

## Experimentar com dados fictícios

Você precisa do Android Studio, do `adb` no PATH e de um emulador ou aparelho com Android 8.0 ou mais novo. Depois do clone, abra a pasta uma vez no Android Studio, para ele configurar o SDK. Os comandos são para um terminal bash; no Git Bash do Windows, rode antes `export MSYS_NO_PATHCONV=1`.

```bash
git clone https://github.com/EvilisGlenio/apollo-android.git
cd apollo-android
./gradlew installDebug

adb push docs/dados-demo.json /data/local/tmp/dados.json
adb shell "run-as com.evilis.apollo sh -c 'mkdir -p no_backup && cp /data/local/tmp/dados.json no_backup/dados.json && rm -f no_backup/dados.etag'"
```

Feche o app, se estiver aberto, e abra de novo. Ele mostra os dados fictícios sem token e sem internet. Se você já salvou um token, o app baixa os seus dados de novo ao abrir com internet.

## Usar com os seus dados

1. No GitHub, crie um **fine-grained personal access token** com acesso só ao repositório que tem o `dados.json` e permissão **Contents: Read-only**.
2. No app, abra **Configurações do GitHub** no menu ☰, troque o repositório pelo seu (`dono/repositório`), confira a branch e cole o token.
3. Toque em **Salvar e atualizar**. Depois, puxe a tela para baixo sempre que quiser atualizar.

O `dados.json` fica na raiz do repositório e segue o formato de [`Dados.kt`](app/src/main/java/com/evilis/apollo/data/Dados.kt). O [arquivo de exemplo](docs/dados-demo.json) serve de ponto de partida.

## Por dentro do código

| Onde | O que tem |
|---|---|
| [`data/`](app/src/main/java/com/evilis/apollo/data) | Leitura do `dados.json`, download, cópia local e as contas portadas do painel |
| [`ui/`](app/src/main/java/com/evilis/apollo/ui) | Uma tela por aba, o `ApolloViewModel` e o tema |
| [`MainActivity.kt`](app/src/main/java/com/evilis/apollo/MainActivity.kt) | Barra superior, abas e configurações |
| [`src/test`](app/src/test) e [`src/androidTest`](app/src/androidTest) | Testes das contas e testes de cada aba no emulador |

O app usa Kotlin, Jetpack Compose com Material 3, coroutines e `kotlinx.serialization`. Os gráficos são desenhados em Compose, sem biblioteca de gráficos.

## Desenvolvimento

```bash
bash init.sh                          # compila e roda os testes de unidade, igual ao CI
./gradlew connectedDebugAndroidTest   # testes de tela; no fim, desinstala o app do emulador
```

O fluxo de trabalho com agentes está no [`AGENTS.md`](AGENTS.md), as funcionalidades no [`features.json`](features.json) e o histórico no [`progress.md`](progress.md).
