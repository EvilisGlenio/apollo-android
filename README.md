# Apollo (Android)

App Android que mostra as finanças do Apollo: o mesmo conteúdo do `dashboard.html`, no celular. É só leitura.

## De onde vêm os dados

O Apollo não tem API. O `dashboard.py` do vault grava um `dados.json` com tudo o que o painel mostra, e o `salvar.py` sobe esse arquivo para o repositório privado `EvilisGlenio/apollo-finance-assistant`. O app baixa só esse arquivo pela API de conteúdo do GitHub, guarda uma cópia no aparelho (fora do backup) e usa o `ETag` para não baixar de novo quando nada mudou.

## Configurar

1. No GitHub, crie um **fine-grained personal access token** com acesso só ao `apollo-finance-assistant` e permissão **Contents: Read-only**.
2. No app, abra **Configurações do GitHub** no menu, confira repositório e branch e cole o token.
3. Toque em **Salvar e atualizar**. Puxe a tela para baixo para atualizar depois.

O token é criptografado com o Android Keystore, como no TodoList.

## Telas (v1)

- **Visão geral:** resumo do mês, dinheiro nas contas, renda, consumo, dívida ou meta de agora, gráfico renda × consumo, saldos, a receber e tarefas.
- **Orçamento:** gasto × teto por categoria no mês escolhido e para onde vai o dinheiro.
- **Metas:** meta de agora, próximas, conquistadas e dívidas atrasadas.
- **Lançamentos:** busca, filtro por mês e "só consumo".

## Desenvolvimento

`bash init.sh` compila e roda os testes. O fluxo de trabalho com agentes está no `AGENTS.md` (rotina de sessão), o que falta no `features.json` e a passagem de turno no `progress.md`.
