# Fase 6 — Tutorial do Android

Registro técnico da Fase 6. Tudo o que aparece como executado foi executado neste projeto em 06/12/2026 (Windows 11, JDK 17.0.12, Gradle 8.7, Android Gradle Plugin 8.6.1, libGDX 1.12.1, Spring Boot 3.5.16, emulador Android 15 / API 35 x86_64). O que não pôde ser verificado está na seção 7, com o motivo. Decisões resumidas no [ADR-008](../../../docs/adr/ADR-008-android-toque-e-servidor-configuravel.md).

## 1. Ponto de partida e destino

**Antes (Fase 5):** jogo só no desktop, com teclado e mouse; endereço do servidor fixo na linha de comando; servidor ouvindo só a própria máquina, sem verificação de saúde nem forma de publicação.

**Depois (Fase 6):** o mesmo `core` roda no desktop e no Android; o jogo tem modo toque (controle de celular com direcional e botões redondos, setas que repetem, tecla Voltar, caixa de texto do sistema); o endereço do servidor é escolhido e salvo dentro do jogo; o servidor tem `/api/saude`, porta por `PORT`, Dockerfile e roteiro de publicação.

| Fase 5 | Fase 6 |
| --- | --- |
| Só `core` e `lwjgl3` | + `android` (condicional ao SDK) e `tools` |
| `FitViewport` 800 x 600 | igual no desktop; `ExtendViewport` no modo toque, com os controles nas sobras dos dois lados |
| Botões pequenos no painel | iguais no desktop; no toque, controle de celular: direcional em cruz à esquerda (repete ao segurar) e botões redondos Embarcar, Abortar e Pausar à direita |
| Teclado físico para digitar | celular: caixa de texto do sistema, com as mesmas regras de digitação |
| `-Dmissaomarte.servidor` fixo | endereço salvo no jogo > padrão do lançador (`-D` no desktop, `-PservidorPadrao` no Android) > `localhost:8080` |
| Trocar de servidor: reiniciar o jogo | troca na hora; encerra a sessão |
| `Files.readString` no ranking local | `Files.readAllBytes` (o Android não tem `readString`) |
| Servidor só em 127.0.0.1:8080 | + `PORT`, `/api/saude`, encerramento gracioso, Dockerfile, DEPLOY.md |

```mermaid
flowchart LR
    subgraph cliente["cliente (um build Gradle)"]
        lwjgl3["lwjgl3: LancadorDesktop<br/>FitViewport ou modo toque"] --> core
        android["android: AndroidLauncher<br/>BuildConfig.SERVIDOR_PADRAO"] --> core
        subgraph core["core (sem nada de Android)"]
            gdx["gdx: telas, toque, TelaServidor"] --> app["application.servidor:<br/>ContaDoJogador, ServidorEscolhido,<br/>TrocaDeServidor"]
            plataforma["gdx.plataforma.PreferenciasLibgdx"] -. implementa .-> app
            rede["gdx.rede.ServidorHttp"] -. implementa .-> app
            app --> domain
        end
        tools["tools: ícone e verificador de API"]
    end
    rede -- "HTTP (debug) / HTTPS" --> servidor["servidor: API da Fase 5<br/>+ /api/saude, Dockerfile"]
```

## 2. Conceitos aplicados, com o nosso código

### Módulos e por que o core não conhece a plataforma

`core` tem o jogo inteiro e depende só da API do libGDX. `lwjgl3` e `android` são **lançadores** (*composition roots*): cada um monta as peças da sua plataforma e entrega ao `MissaoMarteJogo`. O `LancadorDesktop` escolhe o ranking em `ranking.json`, a janela e o `ModoDeEntrada` do desktop; o `AndroidLauncher` põe o ranking em `getFilesDir()` (pasta privada do app), usa `ModoDeEntrada.celular()` e o servidor padrão do `BuildConfig`. Se o `core` importasse `android.*`, o desktop não compilaria; o `ArquiteturaTest` agora verifica isso.

### Como o Android empacota o app

- **Manifesto** (`android/src/main/AndroidManifest.xml`): permissão `INTERNET`, atividade `AndroidLauncher` em paisagem, ícone, `usesCleartextTraffic` vindo do build.
- **`minSdk` 26** (Android 8.0): a versão mais antiga onde o app instala. **`compileSdk`/`targetSdk` 35**: a API usada para compilar e o comportamento que o Android aplica ao app.
- **ABIs**: o libGDX tem código nativo (`libgdx.so`). O APK leva uma cópia por arquitetura: `arm64-v8a` e `armeabi-v7a` (celulares) e `x86`, `x86_64` (emuladores). A tarefa `extrairNativas` tira as `.so` dos `.jar` antes do build; sem isso, o app abre e fecha na hora.
- **Assets**: `cliente/assets` entra direto no APK (`sourceSets.main.assets`), a mesma pasta que o desktop usa.

### Linguagem × API: o que o compilador converte e o que não cria

O D8 (compilador do Android) transforma recursos da **linguagem** em bytecode que o Android 8 entende: lambdas, `record`, `switch` com setas. Também reescreve alguns **métodos simples** do Java 9 a 11 (`List.of`, `String.isBlank`, `Optional.isEmpty`...): no APK aparecem 153 chamadas a métodos sintéticos `$$ExternalSyntheticBackport`. Mas ele não cria classes nem métodos que o aparelho não tem.

Para saber o que sobrou sem adivinhar, a tarefa `:android:verificarApiMinima` desmonta o APK com o `dexdump` do SDK, pega cada chamada a `java.*` e procura no `api-versions.xml` da plataforma em que versão o método apareceu. Resultado: 13.091 chamadas conferidas, e só duas fora do Android: `Files.readString` e `Files.writeString` (Java 11), usadas no ranking local. Elas **não existem nem no Android 15**: o app quebraria ao salvar uma vitória de convidado. Foram trocadas por `new String(Files.readAllBytes(...), UTF_8)` e `Files.write(..., bytes)`. Hoje a tarefa termina com "Nenhum método acima da API 26 ou inexistente no Android".

O verificador tem testes próprios (base de APIs pequena escrita no teste) e trata um falso positivo conhecido: `StringBuilder.setLength` vem de uma classe interna (`AbstractStringBuilder`) que o `api-versions.xml` não lista.

### Toque, `unproject`, ponteiros e repetição

O libGDX entrega o dedo como evento de mouse: `touchDown`, `touchDragged` e `touchUp`, com um número de **ponteiro** por dedo. A posição chega em pixels da tela; `RecursosGraficos.paraMundo` usa `viewport.unproject` para converter em unidades do mundo, descontando escala e câmera. Por isso o mesmo código funciona com mouse no desktop e com dedo no celular.

Na partida, `LayoutDeToque.controleEm(x, y)` diz qual controle foi tocado (nos botões redondos, só dentro do círculo; o miolo da cruz não conta). O `ControleDeToque` vira o mesmo `Comando` das teclas: a `Partida` não sabe de onde o comando veio. As setas entram na `RepeticaoDeToque`, que guarda o controle **por ponteiro**: segurar dá um passo a cada 0,2 s depois de 0,35 s, soltar (`touchUp`) ou escorregar para fora (`touchDragged`) para só aquele dedo. No emulador, segurar a seta por 1,2 s deu 6 movimentos (o primeiro passo mais 5 repetições), como previsto.

### Viewports

- `FitViewport(800, 600)` (desktop): mantém 4:3 e põe faixas pretas no que sobra. Nada mudou para quem joga no desktop.
- `ExtendViewport(800, 600)` (modo toque): mantém a proporção, mas **estende o mundo** na direção que sobra. Num celular de 2400 x 1080 px, o mundo vira ≈ 1333 x 600. Todas as telas ficam centralizadas, com o fundo estrelado nas laterais; na partida, as duas sobras recebem os controles: direcional à esquerda e botões de ação à direita, onde ficam os polegares.

### HTTP sem criptografia e a exceção do debug

Desde o Android 9, apps não podem usar `http://` por padrão: senha e token iriam abertos pela rede. Para testar com o servidor do computador, o build de **debug** liga `usesCleartextTraffic=true` por um *manifest placeholder*; o **release** fica com `false` e só fala HTTPS. Comprovado com o `aapt2` nos dois APKs (seção 6). No jogo, a tela "Servidor" também avisa quando o endereço usa HTTP fora da rede local.

### Variáveis de ambiente, endereço de escuta e verificação de saúde

O servidor lê a configuração do ambiente: `MISSAOMARTE_ENDERECO` (padrão `127.0.0.1`), `MISSAOMARTE_PORTA` (ou `PORT`, como as nuvens informam) e `MISSAOMARTE_DADOS`. Escutando em `127.0.0.1`, só a própria máquina conecta; em `0.0.0.0`, qualquer interface, inclusive o Wi-Fi. **Verificação de saúde** é uma rota simples que diz "estou no ar": `GET /api/saude` responde `{"status":"ok"}` sem token e sem tocar no banco.

### Contêiner e o Dockerfile

Um contêiner leva o programa e tudo de que ele precisa (aqui, o Java 17), isolado do resto da máquina. O `servidor/Dockerfile` tem duas etapas:

1. **compilação** (`eclipse-temurin:17-jdk`): copia primeiro o wrapper e o `build.gradle`, para o Docker reaproveitar o download das dependências enquanto eles não mudam; tira o CRLF do `gradlew` (vindo do Windows); gera o JAR com nome fixo;
2. **execução** (`eclipse-temurin:17-jre`): só o JRE e o JAR, um usuário `missao` sem privilégios, `MISSAOMARTE_ENDERECO=0.0.0.0`, banco em `/dados` (volume) e porta 8080.

### Port and Adapter nesta fase

| Porta (application) | Adaptadores |
| --- | --- |
| `PreferenciasDeTexto` | `PreferenciasLibgdx` (jogo), `PreferenciasEmMemoria` (testes), `PreferenciasTemporarias` (capturas) |
| `VerificadorDeServidor` | `ServidorHttp` (`GET /api/saude`) |
| `ServidorRanking` (Fase 5) | `ServidorHttp`, agora lendo o endereço a cada chamada; `ServidorFalso`; `ServidorAlternavel` |

## 3. Segurança

**Tratado:**

| Ameaça | Tratamento |
| --- | --- |
| Endereço malformado ou malicioso digitado | `EnderecoServidor` valida na criação: IPv4 até 255 ou nome, porta 1–65535; `http://x/a@b`, espaço, barra e `@` são recusados |
| O que fica gravado no aparelho | só máquina, porta e HTTPS (`ServidorEscolhido` grava 3 chaves; teste garante que não há chave de senha ou token); senha e token só em memória; valor salvo inválido é ignorado |
| HTTP em produção | `usesCleartextTraffic=false` no release; aviso na tela para HTTP fora da rede local |
| Token usado em outro servidor | trocar de servidor encerra a sessão; o logout vai ao servidor que emitiu o token |
| Injeção pelo parâmetro de build | `-PservidorPadrao` validado por expressão regular **antes** de virar constante Java; tentativa com aspas e `;` derruba o build |
| Senha exposta na tela | caixa do sistema com teclado de senha, vazia ao abrir; no jogo, só asteriscos |
| Contêiner | usuário sem privilégios; só o JRE na imagem final; banco fora da imagem (volume) |

**Não tratado:** HTTPS de ponta a ponta (depende do provedor ou de certificado próprio); força bruta no login; assinatura do APK de release e publicação na loja; pontuação falsificada pelo cliente; dados perdidos em nuvem gratuita (sistema de arquivos efêmero).

## 4. Decisões de projeto

- **Versões:** AGP 8.6.1, o mais novo compatível com o Gradle 8.7 que todas as fases usam e com suporte à API 35. O enunciado sugere o mesmo; o servidor continua no Spring Boot 3.5 do ADR-007, e não no 4.1 do professor.
- **Módulo `android` condicional:** quem não tem o SDK compila o desktop. Testado escondendo o `local.properties` (seção 6).
- **Modo toque no desktop** (`-Dmissaomarte.toque=true`): testa o toque com o mouse, sem aparelho. Sem a opção, o desktop é o da Fase 5; a ferramenta de capturas do desktop fez exatamente as mesmas chamadas ao servidor que na Fase 5.
- **Servidor com mudanças mínimas:** rotas da Fase 5 iguais (os 26 testes antigos passam sem mudança); só `/api/saude`, configuração e empacotamento.
- **Padrões:**

| Padrão | Onde | Observação |
| --- | --- | --- |
| Port and Adapter | `PreferenciasDeTexto`, `VerificadorDeServidor` | seção 2 |
| Value Object | `EnderecoServidor`, `AreaDeToque` | imutáveis, validados na criação, comparados por valor |
| Composition Root | `LancadorDesktop`, `AndroidLauncher` | único lugar que escolhe implementações por plataforma |
| Template Method | `TelaBase.alinhamento()`, `atalhoDeSom()`, `pedirTexto()` | a base define o fluxo; cada tela ajusta um passo |
| Adapter (de teclas) | `TeclasEquivalentes` | **parece** um Adapter do GoF, mas é só uma função de tradução; a tela continua recebendo teclas |
| Estado da chamada | `ChamadaAoServidor` (Fase 5), reutilizada no "Testar conexão" | `enum` com `switch`, não o State do GoF |

## 5. Passo a passo

| Commit | O que fez |
| --- | --- |
| `docs(fase-5): registra o teste manual...` | fechou a pendência da Fase 5 |
| `chore(fase-6): cria a Fase 6...` | cópia de cliente e servidor; hashes iguais; 206 + 26 testes |
| `feat(android): módulo android condicional...` | módulo, nativas, manifesto, ícone; APK abriu no emulador |
| `feat(tools): verificador de APIs...` | `verificarApiMinima`, que achou `Files.readString`/`writeString` |
| `fix(infrastructure): ranking local sem Files.readString...` | correção; verificador sem pendências |
| `feat(servidor): /api/saude público, porta por PORT, Dockerfile...` | servidor publicável |
| `feat(cliente): endereço do servidor validado...` | `EnderecoServidor`, `ServidorEscolhido`, `TrocaDeServidor` |
| `feat(cliente): adaptador HTTP lê o endereço escolhido...` | lançadores e `ServidorHttp` dinâmico |
| `feat(cliente): tela Servidor...` | tela e formulário |
| `feat(cliente): modo toque com mundo estendido...` | viewport, controles, repetição, Voltar |
| `feat(cliente): caixa de texto do sistema no celular...` | teclado nativo |
| `feat(android): HTTP sem criptografia só no debug...` | placeholder e `-PservidorPadrao` |
| `feat(cliente): capturarTelas em modo toque...` | partida vencida só com toques e capturas |

### Problemas reais encontrados

| Problema | Causa | Solução |
| --- | --- | --- |
| "Your project path contains non-ASCII characters" ao aplicar o plugin do Android | o repositório fica em `Minha-Versão` | `android.overridePathCheck=true` no `gradle.properties`; o build, o Lint e o APK funcionaram nesse caminho |
| A suposição de que só precisaria trocar `List.of`, `isBlank`... | o D8 reescreve esses métodos; o problema real eram outros | verificador no APK: o que quebrava era `Files.readString`/`writeString`, ausentes até no Android 15 |
| Verificador dizendo "0 problemas" na primeira versão | métodos ausentes da base eram ignorados | passou a acusar "não existe no Android"; teste cobre o caso |
| Falso positivo em `StringBuilder.setLength` | herdado de classe interna que a base não lista | exceção documentada e testada |
| `docker build` interrompido duas vezes na etapa das dependências | motor do Docker sem memória (VM de 4 GB num PC de 8 GB com emulador aberto) | registrado como não verificado, com o comando para refazer |
| Servidor da Fase 6 não subia na 8080 | a porta estava ocupada pelo servidor da Fase 5 do teste manual | validação na porta 8081 (`MISSAOMARTE_PORTA`), sem encerrar o processo da usuária |
| Teste de conexão capturado antes da resposta | o nome inexistente só falha no tempo limite (5 s) | espera de 400 quadros no roteiro |
| Parâmetros com espaço e aspas quebravam o `gradlew.bat` no Git Bash | o `cmd` do Windows separa o caminho com espaços | validação testada com `ORG_GRADLE_PROJECT_servidorPadrao` |
| No emulador, `input text` foi parar no jogo e não na caixa | a tecla Voltar fechou a caixa antes | o próprio formulário aplicou a regra (porta com no máximo 5 dígitos); o fluxo foi refeito com o campo em foco |
| Tutorial de caneta do teclado do emulador abriu no meio do teste | recurso do Gboard do emulador | fechado com Voltar; não é do jogo |

## 6. Testes e evidências

### Testes

Cliente: **278** (275 do `core`, 69 deles novos, e 3 do `tools`). Servidor: **27** (26 da Fase 5 e 1 novo). Nenhum abre janela, usa OpenGL, rede ou o SDK do Android.

| Classe | Testes | O que cobre |
| --- | ---: | --- |
| `EnderecoServidorTest` | 20 | URL montada (sem porta padrão), normalização e igualdade, 14 máquinas inválidas (IP > 255, espaço, `/`, `@`, hífen na ponta...), porta fora da faixa, `deUrl` (http, https, sem porta, com caminho ou usuário), redes privadas, aviso de HTTP |
| `ServidorEscolhidoTest` | 4 | precedência; leitura preguiçosa e uma só; salvar e restaurar gravando só 3 chaves, sem senha nem token; valor salvo inválido ignorado |
| `TrocaDeServidorTest` | 3 | trocar encerra a sessão e revoga no servidor antigo; mesmo endereço não desconecta; restaurar o padrão também encerra |
| `FormularioServidorTest` | 5 | começa no atual; caracteres e limites; definir texto; montar com validação; apagar e carregar |
| `LayoutDeToqueTest` | 9 | contém o ponto, inclusive bordas; em 4 larguras, setas na sobra da esquerda, ações na da direita, ≥ 40 unidades e nada sobreposto (círculos comparados como círculos); formato de controle (Embarcar maior e mais baixo, Abortar na diagonal, Pausar acima); 16:9 e 4:3 sem layout; centro de cada botão, canto fora do círculo e miolo da cruz; botão vira comando, só setas repetem, não há botão de som |
| `RepeticaoDeToqueTest` | 5 | atraso e intervalo; soltar por ponteiro; ações não repetem; um passo por quadro e troca de seta; `continuar` (toque longo do Moonlight) segue no intervalo, sem passo extra |
| `TamanhoDaJanelaTest` | 18 | `-Dmissaomarte.janela`: `LxA` com `x` ou `X`; 13 textos recusados (formato, negativos, abaixo de 400x300, acima de 7680); sem opção; padrões 800x600 e 1200x540; encolher para caber no monitor (1800x810 → 1350x607 num notebook 1366x768) e maior janela da proporção que cabe |
| `TeclasEquivalentesTest` | 2 | Voltar vale Esc; A embarca, B aborta, direcional = setas |
| `FormularioContaTest`, `FormularioNovaPartidaTest` | +1 cada | definir texto com as mesmas regras; nome da conta não muda |
| `ArquiteturaTest` | +1 | nenhuma camada do core importa `android.*` |
| `VerificadorDeApiAndroidTest` (tools) | 3 | versão no método, na classe e nas interfaces; ausente × desconhecido; linhas do dexdump |
| `SaudeApiTest` (servidor) | 1 | `/api/saude` 200 sem token; `/api/ranking` e `/api/partidas/minhas` continuam 401 |

```text
> .\gradlew.bat clean build        (cliente, sem local.properties e sem ANDROID_HOME)
Android SDK não encontrado: o módulo android ficou de fora (veja o README da Fase 6).
BUILD SUCCESSFUL in 1m 21s          259 testes, 0 falhas   (medido antes dos ajustes para o Moonlight)

> .\gradlew.bat clean build :android:verificarApiMinima    (cliente, com o SDK)
Chamadas ao Java conferidas no APK: 13118 (mínimo: API 26)
Nenhum método acima da API 26 ou inexistente no Android.
BUILD SUCCESSFUL in 42s             278 testes, 0 falhas; APKs de debug e release; Lint: 0 erros, 2 avisos

> .\gradlew.bat clean test          (servidor)
BUILD SUCCESSFUL                    27 testes, 0 falhas
```

### Inspeção do APK

Arquivo completo: [`evidencias/apk-inspecao.txt`](evidencias/apk-inspecao.txt). Resumo: `sdkVersion 26`, `targetSdkVersion 35`, só `android.permission.INTERNET`, `native-code: arm64-v8a armeabi-v7a x86 x86_64`, 21 assets (sons, sprites, ui), 5 ícones; `usesCleartextTraffic` **true** no debug e **false** no release; `-PservidorPadrao` inválido (aspas e `;`, espaço, caminho com `@`, porta 99999) derruba o build e o válido aparece no `BuildConfig`.

### Servidor publicável

[`evidencias/servidor-saude-curl.txt`](evidencias/servidor-saude-curl.txt): JAR iniciado com `MISSAOMARTE_ENDERECO=0.0.0.0` e `PORT=9090` respondeu `{"status":"ok"}` por `localhost` e pelo IP da máquina na rede, e `/api/ranking` sem token continuou 401.

**Docker: iniciado, não concluído.** Com o Docker Desktop 29.8.2 ligado, `docker build -t missao-marte-servidor .` baixou as imagens base (`eclipse-temurin:17-jdk` e `17-jre`, cerca de 4 minutos) e executou as primeiras etapas (cópia do wrapper e do `build.gradle`, retirada do CRLF do `gradlew`). Na etapa que baixa o Gradle e as dependências dentro do contêiner, a conexão com o motor do Docker caiu ("error reading from server: EOF"). Uma segunda tentativa passou de 10 minutos nessa mesma etapa e foi interrompida; em seguida o motor respondeu "500 Internal Server Error". A máquina virtual do Docker tinha 4 GB, num computador de 8 GB que rodava também o emulador e o Gradle. Por isso a imagem **não foi gerada nem executada**; o servidor foi validado como JAR com as mesmas variáveis de ambiente que o Dockerfile usa.

### Desktop em modo toque

`.\gradlew.bat :lwjgl3:capturarTelas "-Dmissaomarte.toque=true"`, com o servidor da Fase 6 no ar. O roteiro **toca** (pelo mesmo `touchDown` do dedo) no botão Servidor, na opção do menu, em "Fácil", no "-" do mapa, em "Decolar!" e no direcional e nos botões de ação, e vence a partida da semente 1 (56 pontos, 24 movimentos) **só com toques**.

| Arquivo | Momento |
| --- | --- |
| `t01-menu-toque.png` | menu centralizado no mundo estendido, botão Servidor |
| `t02-servidor.png` | tela Servidor |
| `t03-servidor-aviso-http.png` | `jogo.exemplo.com` com HTTP: aviso |
| `t04-servidor-teste-falhou.png` | "Testar conexão" num nome que não responde: falha, sem travar |
| `t05-servidor-teste-ok.png` | padrão restaurado e teste com sucesso |
| `t06-nome-em-edicao.png` | clique no campo do nome: borda destacada e "Digite seu nome pelo teclado do computador" |
| `t07` a `t11` | nova missão por toques, partida com o direcional à esquerda e os botões redondos à direita, três a bordo, vitória, ranking |

`01` a `24`: o roteiro do desktop da Fase 5, refeito sem o modo toque contra o servidor da Fase 6. As chamadas ao servidor foram as mesmas da Fase 5 (4 cadastros, 9 partidas, histórico, ranking, logout, senha errada e duas falhas de conexão de propósito).

### Transmissão para o iPad (Sunshine + Moonlight)

Sem celular com cabo de dados, outra forma de jogar com o dedo é transmitir o desktop em modo toque para um iPad: o **Sunshine** (no PC) envia a tela e o **Moonlight** (no iPad) devolve os toques como mouse. O jogo não sabe que é um iPad: para ele, é o modo toque do desktop com o mouse fazendo o papel do dedo.

O que o Moonlight do iPad faz com o dedo, lido no código dele (`Limelight/Input/AbsoluteTouchHandler.m`, modo **Touchscreen**):

| Gesto no iPad | O que chega ao PC | Efeito no jogo |
| --- | --- | --- |
| tocar | mouse vai ao ponto e aperta o botão esquerdo | igual ao toque do celular: seta, botão, campo ou célula |
| segurar parado | aos **0,65 s** solta o esquerdo e aperta o **direito** (clique direito do toque longo) | antes, a seta segurada parava de repetir aí; agora o direito sobre uma seta **continua** a repetição (`RepeticaoDeToque.continuar`), sem passo extra; ações e mapa ignoram o direito |
| arrastar | botão esquerdo apertado enquanto move | sair da seta para de repetir, como no celular |
| dois ou mais dedos | não viram mouse (rolagem, zoom, teclado) | segurar duas setas ao mesmo tempo **não** funciona por aqui |

`-Dmissaomarte.janela=max` abre a maior janela da proporção do modo que cabe no monitor principal, e `-Dmissaomarte.janela=LxA` pede um tamanho fixo. No primeiro teste, `1800x810` num notebook de 1366 x 768 abriu maior que a tela: o Windows cortou a janela, o conteúdo saiu do centro e os botões da direita sumiram (a medição anterior só conferia o tamanho pedido, não se cabia). Correção: o lançador lê a área de trabalho do monitor (`glfwGetMonitorWorkarea`, 1366 x 720 aqui), desconta a moldura e encolhe o pedido na mesma proporção. Medido depois: `1800x810` e `max` abriram com área de desenho de 1350 x 607, moldura de (7, 25) a (1359, 664), inteira na tela; `50x50` avisou e abriu 1200 x 540. Nessa largura sobram cerca de 267 unidades do mundo de cada lado, acima das 200 que os controles grandes exigem (conta do `LayoutDeToque`; a tela da partida nesse tamanho não foi capturada). A sobra de cada lado precisa ter ao menos 200 unidades do mundo para os controles grandes aparecerem: com a janela maximizada num monitor 16:9, a partida usa os botões pequenos do painel.

**Pendente:** o teste no iPad em si não foi feito por quem escreveu este registro, porque depende do iPad e da conexão da usuária. A correção do toque longo foi conferida por teste de unidade e pelo código-fonte do Moonlight, não no aparelho.

### No emulador (Android 15, API 35)

APK de debug instalado no emulador `Pixel_6` e usado por toques do `adb` (`input tap`, `input text`, `keyevent`), contra o servidor da Fase 6 no computador (`10.0.2.2:8081`):

| Arquivo | O que mostra |
| --- | --- |
| `android-01-menu-toque.png` | menu em 2400 x 1080, conteúdo centralizado, fundo nas laterais |
| `android-02-partida-controles.png` | partida com o mapa e o painel no meio, direcional em cruz à esquerda e Embarcar, Abortar e Pausar redondos à direita |
| `android-03-seta-segurada.png` | 1 toque no braço direito da cruz + seta para cima segurada 1,2 s: a nave sobe até a borda (6 movimentos) |
| `android-12-nome-caixa-do-sistema.png` | toque no nome da Nova Missão abre a caixa "Nome do piloto" do Android |
| `android-06-senha-caixa-do-sistema.png` | caixa de texto do Android para a senha, só com pontos |
| `android-04-servidor-teste-ok.png` | "Servidor respondeu em http://10.0.2.2:8081" (HTTP do debug funcionando) |
| `android-05-servidor-salvo.png` | salvo; depois de fechar e abrir o app, continua "salvo neste aparelho" |
| `android-07-menu-conectado.png` | conta criada pelas caixas de texto do sistema (`POST /api/usuarios 201`, `POST /api/auth/login 200`) |
| `android-08-derrota-enviada.png` | partida jogada só com toques, perdida, "Resultado enviado ao servidor" (`POST /api/partidas 201`) |
| `android-09-historico.png` | histórico com a derrota |
| `android-10-ranking-global.png` | ranking global com os jogadores criados pelo desktop: o mesmo servidor nos dois |
| `android-11-troca-encerra-sessao.png` | "Padrão restaurado. Você saiu da conta." e logout no servidor antigo (`POST /api/auth/logout 204`) |

Tecla Voltar (`keyevent 4`): na partida, abandonou e voltou ao menu; no menu, encerrou o jogo (`MissaoMarteJogo.dispose()` no log).

### Comparação por hash (Fase 5 → Fase 6)

```text
domain:         18 iguais, nenhum diferente, nenhum novo
application:    20 iguais, nenhum diferente; novos: EnderecoInvalidoException, EnderecoServidor,
                PreferenciasDeTexto, ServidorEscolhido, TrocaDeServidor, VerificadorDeServidor
infrastructure: RepositorioRankingJson diferente (Files.readString → readAllBytes), justificado acima
fases 0 a 5:    0 alterações (git status)
```

Arquivos do `gdx` alterados e por quê: `RecursosGraficos` (dois viewports e alinhamento), `FundoEstrelado` (cobre o mundo estendido), `TelaBase` (alinhamento, Voltar e controle, caixa de texto), `TelaPartida` (controles grandes, repetição, Esc no fim), `TelaMenu` e `TelaConta` (botão Servidor, caixa de texto), `TelaNovaPartida` (caixa de texto para o nome), `FormularioConta` e `FormularioNovaPartida` (definir texto), `ServidorHttp` (endereço por chamada, verificação), `MissaoMarteJogo` (configuração do servidor e modo de entrada, captura da tecla Voltar).

## 7. O que não foi verificado

| Item | Por quê | Como verificar |
| --- | --- | --- |
| Celular de verdade | os cabos disponíveis só carregam; a depuração por Wi-Fi não foi feita | ativar a depuração USB ou por Wi-Fi, `adb install -r android-debug.apk` e repetir a tabela do emulador |
| Android 8.0 rodando o app | só há emulador API 35 | a compatibilidade foi conferida no APK (`verificarApiMinima` e Lint); para ver rodando, criar um emulador API 26 no Android Studio |
| Controle Bluetooth | sem controle | parear um controle e usar direcional, A e B na partida |
| Acesso pelo Wi-Fi a partir de outro aparelho | não houve outro aparelho com rede de dados | seguir o caminho A do `DEPLOY.md` e abrir `/api/saude` no navegador do celular |
| Imagem Docker gerada e rodando | o motor do Docker caiu durante o build nesta máquina (seção 6) | com o Docker Desktop aberto e só ele rodando: `docker build -t missao-marte-servidor .` e `docker run --rm -p 8080:8080 -v missao-marte-dados:/dados missao-marte-servidor`, depois abrir `http://localhost:8080/api/saude` |
| Publicação na nuvem | não exigida | caminho B do `DEPLOY.md` |
| Toque com vários dedos ao mesmo tempo | o `adb input` simula um dedo por vez | a classe de repetição é testada por ponteiro; no aparelho, segurar duas setas |
| Jogo transmitido para o iPad (Sunshine + Moonlight) | depende do iPad da usuária; o toque longo foi corrigido pelo código do Moonlight e por teste de unidade | seguir o roteiro do README da fase (seção "Testar pelo iPad") e segurar uma seta por mais de 1 s: a nave deve continuar andando |

## 8. Limitações e próximos passos

1. **HTTPS de ponta a ponta:** hoje só pelo provedor de nuvem. Um certificado próprio no Tomcat permitiria testar o release na rede local (Fase 7 ou depois).
2. **Assinatura e publicação:** o release sai sem assinatura; publicar exigiria uma chave (fora do repositório) e, provavelmente, libGDX 1.13 ou mais novo pelas páginas de 16 KB.
3. **Ranking por dificuldade:** o global mistura fácil, médio e difícil (vem da Fase 5); uma melhoria na Fase 7 com a mesma porta.
4. **Reenvio offline:** se o celular perder a rede no fim da partida, o resultado se perde; guardar a partida pendente em `PreferenciasDeTexto` e reenviar ao abrir.
5. **Layout para tablets e telas 16:9 ou 4:3:** sem sobra suficiente dos lados, a partida usa os botões pequenos do painel; um layout com os controles sobrepostos ao mapa resolveria.
6. **Menus pequenos para o dedo:** as opções do menu ficam com cerca de 27 dp num celular 20:9; aumentá-las no modo toque.
