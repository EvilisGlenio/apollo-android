# Progresso (passagem de turno, a mais recente no topo)

## 2026-12-22 — APK instalável com dados de exemplo
- Feito: botão "Ver com dados de exemplo" na tela "Conecte o Apollo", que abre o assets/dados-demo.json (inventado) sem token e sem passar pelo cache; aviso fixo na tela; salvar as configurações sai do exemplo. O release fechava ao abrir (IllegalAccessError) por causa do packageScope do R8: linha removida do app/build.gradle.kts. ExemploTest de unidade e de UI.
- Estado: APK release assinado (0.1) testado num emulador limpo com Android 17: 7 abas em retrato, paisagem e modo avião, sem token e com token falso; 44 testes de unidade e 10 de UI passando. Não testado: celular físico, Android mais antigo, token válido no release. A chave de assinatura fica só no PC do Evilis.
- Próximo: detalhes visuais vistos e não corrigidos: "1 categorias", data do topo quebrando em duas linhas, cartões Renda e Consumo com alturas diferentes.

## 2026-12-22 — README novo (#26)
- Feito: README reescrito com capa, prints das telas, diagrama de como funciona, como experimentar com dados fictícios e como configurar. Os prints saíram do emulador (API 37), da main eb761a6, num pacote separado (.demo) com o docs/dados-demo.json; o app com token não foi tocado. As molduras e a capa foram montadas por cima dos prints.
- Estado: só documentação e imagens, nenhum código mudou. A tela Planos ficou sem print (plano e arca entraram no dados-demo.json depois). O bash init.sh não roda na nuvem (foojay bloqueado): quem compila é o CI. Detalhes visuais vistos e não corrigidos: "Mostrar 1 categorias" e "1 feitas"; o subtítulo do topo quebra e deixa a hora sozinha; a nota do gráfico cita julho mesmo sem julho nos dados.
- Próximo: seção "Baixar e instalar" quando houver APK publicado.

## 2026-12-13 — Ícone (#11)
- Feito: ícone adaptativo próprio no lugar do robô do template: fundo azul da marca (#1240E0) e, em branco, o sol (Apolo) com três barras subindo. Tudo dentro da zona segura de 66dp. O mesmo desenho serve de ícone monocromático (ícones tematizados do Android 13+). Nome no launcher continua "Apollo".
- Estado: PR 24. Conferido no emulador (API 37, máscara redonda): claro e escuro sem corte nem borrão, nome "Apollo" inteiro; tematizado ("Minimal", só na tela inicial) legível, desenho menor. O desenho estava ~1dp à esquerda do centro: deslocado 1dp para a direita. icone passes:true. Com isso a v2 (#8–#11) está completa.
- Próximo: pendências do Evilis (#2 teste de token errado, #6 rolagem no celular real).

## 2026-12-13 — Futuro (#9), parte 2: tela
- Feito: aba Futuro no item Mais, só leitura: chamada (verde se o dinheiro dura, vermelho se acaba), gráfico em Canvas com patrimônio, investido e caminho ideal tracejado, linha da aposentadoria, marcadores dos projetos ligados e as vistas 10 anos / 20 anos / Até aposentar / Tudo; valores do Futuro.md; projetos por prioridade com "Cabe"/"Falta" e "desligado". Teste de UI com hoje = dez/2026.
- Estado: PR 23 (empilhado sobre o 22). Conferido no emulador contra a aba Futuro do painel: chamada (R$ 1.056.409, R$ 1.058/mês, acaba aos 68, faltam R$ 978/mês), gráfico de 30 a 95 anos com a linha da aposentadoria aos 65, vista 10 anos (30 a 40, sem a linha), valores do Futuro.md e as três colunas de projetos ("Falta ~R$ 2.651", "desligado") batem; 9 testes de UI passando. O chip "Tudo" ficava cortado na borda: a fileira de chips agora quebra linha (FlowRow). futuro passes:true.
- Próximo: #11 (ícone e nome no launcher).

## 2026-12-13 — Futuro (#9), parte 1: contas
- Feito: campo futuro no Dados (perfil com os padrões do painel, alguns vindos do Planos.md, e projetos); FuturoCalc.kt porta o JS da aba Futuro (fuPadrao, fuOcorrencias, fuSim, fuNecessario, texto de #fu-call, colunas de projetos com "Cabe"/"Falta"), só leitura. FuturoTest com valores do próprio JS rodado em node sobre o fixture, que ganhou um futuro inventado (nas duas cópias).
- Estado: a tela vem na parte 2, em outro PR.
- Próximo: parte 2, a tela da aba Futuro no item Mais.

## 2026-12-13 — Planos (#8), parte 2: tela
- Feito: aba Planos no item Mais: passos (✓ feito, ● agora, ○ depois), números do plano, gráfico de reserva e carteira em Canvas com a linha tracejada do 1º marco, "E se a gente cortar mais?" e carteira ARCA. Teste de UI com hoje = dez/2026.
- Estado: PRs 20 (parte 1) e 21 (parte 2, empilhado), CI verde. Conferido no emulador contra a aba Planos do painel: 8 passos, 5 números, subtítulo, gráfico (reserva até mar/2027, carteira cruzando o 1º marco), 5 linhas de cortes com a nota e as 4 fatias ARCA batem; 7 testes de UI passando. Símbolo dos passos com largura fixa (o ✓ desalinhava o texto). planos passes:true.
- Próximo: #9 (Futuro).

## 2026-12-13 — Planos (#8), parte 1: contas
- Feito: campos plano e arca no Dados; Planos.kt porta o JS "nosso plano" do painel (simCarteira, quando, reservaEm, passos, números, gráfico, cortes, ARCA, anos), com o mês de hoje como parâmetro. PlanosTest com valores tirados do próprio JS rodado em node sobre o fixture. O fixture tinha a reserva real do plano: trocado por um plano inventado completo (nas duas cópias).
- Estado: a tela vem na parte 2, em outro PR (limite de 400 linhas).
- Próximo: parte 2, a tela da aba Planos (passos, números, gráfico, cortes, ARCA) no item Mais.

## 2026-12-13 — Gastos planejados (#10)
- Feito: primeira aba da v2. Barra de baixo ganhou o item "Mais" (⋯) com as abas que não cabem; Gastos planejados é a primeira. Cada linha do Gastos planejados.md vira um cartão com prioridade, item, status (verde com "feito", como o painel), área · valor e observação, na ordem do arquivo. Fixture ganhou uma segunda linha completa (nas duas cópias). Teste de unidade e teste de UI.
- Estado: PR 19, CI verde. Conferido no emulador: 20 cartões na ordem do painel, cores de prioridade e "feito", menu Mais, rolagem mantida ao trocar de aba, 5 testes de UI passando. "Lançamentos" cortava na barra com 5 itens: rótulos em labelSmall. Item "~~…~~" do vault aparece riscado e sem a marcação; crases somem (o painel mostra cru). planejados passes:true.
- Próximo: #8 (Planos).

## 2026-12-13 — Testes de UI (#7)
- Feito: AbasTest (androidTest) abre cada aba com o dados-exemplo.json, sem rede, e confere um número calculado em cada uma (caixa, frase do mês, total do orçamento, percentual da meta, resumo e busca dos lançamentos). O fixture tem cópia em androidTest/assets; o FixtureTest garante que as duas são iguais. init.sh agora também compila os testes de UI (assembleDebugAndroidTest), então o CI pega erro de compilação neles.
- Estado: PR 18. Os 4 testes passaram no emulador (Medium Phone API 37), instalados por cima e rodados com am instrument para não desinstalar o app com o token. Com o Espresso 3.5.1 os 4 caíam com NoSuchMethodException InputManager.getInstance (API 37): subiu para 3.7.0. ui-testes passes:true. O emulador travou depois de ~8 h ligado e precisou de boot a frio.
- Próximo: rodar no emulador; depois a v2 (#8–#11).

## 2026-12-13 — Lançamentos (#6)
- Feito: aba Lançamentos portada do JS do painel (drawLanc) para Calculos.kt: abre no mês do último lançamento, filtros de mês, conta, tipo e categoria (ordem pt-BR), busca em descrição, categoria e conta, "Só consumo" (despesa e estorno), mais recentes primeiro e resumo "N lançamentos · entradas · saídas". Sem o corte de 500: a lista é preguiçosa. Testes no DadosTest.
- Estado: PR 17, CI verde. Conferido no emulador contra o painel: abertura em dez/26, busca "mercado", todos os meses (933, último 07/07), só consumo (entradas − saídas = consumo da Visão geral) e listas em ordem pt-BR batem. lancamentos passes:true. A rolagem com 933 itens não trava, mas engasga no emulador com build debug (~80% dos quadros atrasados): falta conferir num celular de verdade, por isso a #6 continua aberta. Trocar de aba zerava os filtros: agora cada aba guarda o estado (rememberSaveableStateHolder no MainActivity). Há lançamento com data depois do ultimo_lancamento (14/12 com topo "até 10/12"): vem do dados.json, o painel mostra igual.
- Próximo: Evilis confere a rolagem no celular; depois #7 (testes de UI).

## 2026-12-13 — Metas (#5)
- Feito: aba Metas portada do JS do painel (#meta-hero, #l-metas, #l-conq, #t-div) para Calculos.kt: percentual com Math.round, meta feita só pelo status "conclu…", hero com Falta/Prazo/Ritmo/Depois, linhas "atual de alvo · N%" ou "valor a definir", conquistadas com valor e dia e subtítulo "N de M metas", dívidas com Venceu, Negociado sem parêntese e "quitada em dd/mm · valor". Testes no DadosTest.
- Estado: PR 16, CI verde. Conferido no emulador contra a aba Metas do painel: hero (pct, Falta, Prazo, Ritmo, Depois), próximas metas na ordem, conquistadas "N de M metas" na ordem, dívidas quitadas em verde e o 41% da Visão geral batem. metas passes:true. O fixture tinha a dívida com valores reais; trocados por inventados.
- Próximo: #6 (Lançamentos).

## 2026-12-13 — Orçamento (#4)
- Feito: aba Orçamento portada do JS do painel (drawTetos/drawCat) para Calculos.kt: meses do seletor a partir de nov/26, nota "Total: … no teto (transição|pós-bolsa). Vermelho = acima do teto.", botão "Mostrar N categorias ainda sem gasto" e "Para onde vai o dinheiro" como média mensal dos meses completos (top 10 + "outras (N)"), antes era a parte do mês escolhido. Testes no DadosTest.
- Estado: conferido no emulador em dez/26 contra o painel: mês, nota do total, 20 categorias com gasto/teto e vermelho, zerados e "Para onde vai o dinheiro" batem. Segundo teto (abr/2027) coberto em teste. orcamento passes:true. Chip dos zerados foi para a linha de baixo (quebrava em duas linhas ao lado do botão).
- Próximo: #5 (Metas).

## 2026-12-13 — Visão geral (#3)
- Feito: painel web gerado do mesmo dados.json (9dca463) e comparado com o app no emulador: frase do mês, dinheiro nas contas, renda, consumo, sobra e meta de agora batem; saldos e a receber também. Legendas alinhadas ao painel: "N contas com saldo", "N pendentes · M feitas" nas tarefas e a nota do gráfico (sobra do mês, * mês em andamento), com testes no DadosTest.
- Estado: build desta branch conferida no emulador: frase, legendas, gráfico ago/26 a dez/26* com sobra colorida e nota, tarefas, tema claro e escuro (modo escuro do sistema). visao-geral passes:true. Ressalva: no escuro o verde/vermelho da sobra tem contraste ~3,9:1 (já era assim).
- Próximo: #4 (Orçamento). Depois, clarear Bom/Ruim no tema escuro.

## 2026-12-12 (noite) — dados-github no emulador
- Feito: #1 fechada (dados.json na main do vault, 9dca463). App rodado no emulador Medium Phone API 37 com token real: "Conecte o Apollo" sem token; Visão geral com "Lançamentos até 10/12/2026"; segunda atualização mostra "Nada mudou"; em modo avião abre a cópia salva. O aviso offline mostrava o erro cru do Android em inglês; agora `mensagemDeErro` (data/Erros.kt) traduz para "Sem internet." etc., com ErrosTest.
- Estado: dados-github ainda passes:false: falta ver no emulador a frase nova em modo avião ("Sem internet. Mostrando a última cópia salva.") e 401/403/404 na tela (testar token errado apaga o token salvo, então fica para o Evilis).
- Próximo: Evilis testa token errado; depois marcar dados-github e seguir para #3 (Visão geral bate com o dashboard.html).

## 2026-12-12 — repositório, CI e issues
- Feito: repositório privado EvilisGlenio/apollo-android criado e main publicada; pasta do PC ligada ao git e aberta no Android Studio. Primeiro run do GitHub Actions na main passou (bash init.sh: compila com o AGP e roda os testes), então `ci` ficou passes:true. Tasks viraram as issues #1 a #11 (milestones "v1 — MVP" e "v2") no Project "Apollo Android" (https://github.com/users/EvilisGlenio/projects/3); o campo `issue` do features.json aponta para #2 a #11 (a #1 é a tarefa do vault, sem item no features.json; `dados-parser` e `ci` não têm issue). Esta mudança foi na branch chore/vincular-issues, sem issue, a pedido do Evilis.
- Estado: app compila no CI; `bash init.sh` ainda não foi rodado no PC. O CI só dispara em push na main e em PR, não em push de outras branches. A #1 (merge do dados.json no vault do Apollo) bloqueia a #2 e o teste de ponta a ponta das telas.
- Próximo: Evilis faz o merge da branch app-android-dados-json no vault e roda dashboard.py + salvar.py; depois a #2 (dados-github) com token real no aparelho.

## 2026-12-11 — esqueleto e harness criados
- Feito: projeto criado a partir do TodoList (AGP 9.5.3, Kotlin 2.2.10, Compose BOM 2026.02.01, minSdk 26). Camada de dados (Dados, Calculos, Github com ETag e token no Keystore, ApolloRepository com cache). Telas v1 escritas: Visão geral, Orçamento, Metas, Lançamentos, com barra inferior, puxar para atualizar e tema claro/escuro. Harness no formato da Forja (AGENTS.md, features.json, progress.md, init.sh).
- Estado: DadosTest (8 testes) passou numa build JVM separada e o parser leu o dados.json real (933 lançamentos) sem erro. O app inteiro AINDA NÃO foi compilado com o Android Gradle Plugin. Sem git iniciado. O dados.json só existe depois do merge da branch app-android-dados-json no vault e de rodar dashboard.py + salvar.py. Gráficos em Compose puro (sem Vico).
- Próximo: `git init` + primeiro commit; `bash init.sh` no PC e corrigir o que aparecer; depois a funcionalidade dados-github.
