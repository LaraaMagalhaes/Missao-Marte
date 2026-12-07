# ADR-008: Android no mesmo core, modo toque com mundo estendido e servidor configurável no jogo

- Status: aceita
- Data: 06/12/2026

## Contexto

A Fase 6 leva o jogo ao celular reaproveitando o código, com controles por toque, o endereço do servidor configurável dentro do jogo e o servidor pronto para ser publicado. O desktop precisa continuar como na Fase 5, inclusive em máquinas sem o Android SDK, e `domain` não pode mudar.

## Decisão

### Módulo Android

| Tema | Decisão |
| --- | --- |
| Versões | Android Gradle Plugin **8.6.1** (o mais novo que roda no Gradle 8.7 de todas as fases e compila para a API 35), `compileSdk`/`targetSdk` **35**, `minSdk` **26** (Android 8.0, primeira versão com `java.nio.file` e `java.time`, usados pelo core) |
| Módulo condicional | `settings.gradle` só inclui `android` se houver `sdk.dir` no `local.properties` (não versionado) ou `ANDROID_HOME`. Sem SDK, o desktop compila e testa como antes |
| Escrito à mão | sem o gdx-liftoff do plano: o módulo é pequeno e assim fica com as mesmas versões e convenções do projeto |
| Assets | `sourceSets.main.assets` aponta para `cliente/assets`, a mesma pasta do desktop; nada é duplicado |
| Nativas | tarefa `extrairNativas` tira as `.so` dos `.jar` do libGDX para as 4 ABIs (`armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64`) antes do `preBuild` |
| Manifesto | só `INTERNET`, paisagem (`sensorLandscape`), `configChanges` para girar ou abrir o teclado não recriar a partida, `allowBackup=false` |
| Ícone | desenhado por código (`tools/GeradorDeIcone`, `gradlew :tools:gerarIcone`), em 5 densidades |
| HTTP | `usesCleartextTraffic` vem de um *manifest placeholder*: `true` só no **debug**; o **release** aceita só HTTPS |
| Servidor padrão | `-PservidorPadrao` vira `BuildConfig.SERVIDOR_PADRAO`, validado por expressão regular **antes** (protocolo, máquina e porta 1–65535; nada de aspas, barras invertidas, espaço, caminho ou usuário). Padrão `http://10.0.2.2:8080`, o computador visto do emulador |
| Caminho com acento | o AGP recusa caminhos não ASCII (`Minha-Versão`); `android.overridePathCheck=true` no `gradle.properties`, com o build testado nesse caminho |

### Compatibilidade com a API 26

O compilador do Android (D8) converte recursos da **linguagem** (lambdas, `record`, `switch`) e reescreve alguns métodos simples (`List.of`, `String.isBlank`, `Optional.isEmpty`...), mas não cria **APIs** que o aparelho não tem. Para não depender de suposição, a tarefa `:android:verificarApiMinima` (`tools/VerificadorDeApiAndroid`) desmonta o APK com o `dexdump` do SDK e procura cada chamada do Java no `api-versions.xml` da plataforma. Ela achou `Files.readString`/`Files.writeString`, que **não existem em nenhuma versão do Android**. A correção foi trocar por `Files.readAllBytes`/`Files.write` no `RepositorioRankingJson`: a única mudança em `infrastructure`. `domain` e os arquivos antigos de `application` ficaram idênticos.

### Toque e tela

- `ModoDeEntrada` (decidido pelo lançador): desktop comum, desktop com `-Dmissaomarte.toque=true` (janela 1200 x 540, mouse no papel do dedo) ou celular (toque e caixa de texto do sistema).
- Desktop comum: `FitViewport` 800 x 600, como sempre. Modo toque: `ExtendViewport` 800 x 600, que estende o mundo na largura que sobra (≈ 1333 x 600 num celular 20:9). Todas as telas ficam centralizadas; na partida, as sobras dos dois lados recebem os controles.
- `LayoutDeToque` (puro) imita um controle de celular: direcional em cruz à esquerda e botões redondos à direita (Embarcar grande e mais baixo, Abortar menor na diagonal, Pausar acima), sem sobreposição e com tamanho de referência para 20:9 que diminui até 75% em telas menos largas. O som fica no botão do canto, como em todas as telas. Sem sobra suficiente (16:9, 4:3), a partida usa os botões pequenos do painel lateral, os mesmos do desktop.
- `RepeticaoDeToque` (puro): só as setas repetem, por ponteiro, depois de 0,35 s e a cada 0,2 s, no máximo um passo por quadro. Cada repetição é um turno e gasta 1 ponto, como uma tecla.
- Jogo transmitido para tablet (Sunshine + Moonlight): o modo Touchscreen do Moonlight iOS solta o botão esquerdo e aperta o direito quando o dedo fica parado 0,65 s. Na partida, o direito sobre uma seta continua a repetição (`RepeticaoDeToque.continuar`), sem passo extra; ações e mapa ignoram o direito. `-Dmissaomarte.janela=LxA` (validado, 400x300 a 7680x7680) ou `max` aumenta a janela para a transmissão; o tamanho sempre encolhe, na mesma proporção, para caber na área de trabalho do monitor principal, porque o Windows corta uma janela maior que a tela e os controles de um lado somem.
- `TeclasEquivalentes`: Voltar do Android vale `Esc` (voltar, abandonar a partida, sair no menu); botão A do controle vale `C` (embarcar) e B vale `Esc`. O jogo captura a tecla Voltar (`setCatchKey`).
- Caixa de texto nativa (`getTextInput`): senha com o teclado de senha e começando vazia; a resposta volta à thread do jogo por `postRunnable`, e os formulários aplicam as mesmas regras da digitação a cada caractere.

### Servidor configurável no jogo

| Peça | Papel |
| --- | --- |
| `EnderecoServidor` | valor imutável validado na criação (IPv4 até 255 ou nome, porta 1–65535); recusa `http://x/a@b`, espaço, barra, `@` |
| `PreferenciasDeTexto` (porta) / `PreferenciasLibgdx` | grava só máquina, porta e HTTPS, nunca senha nem token |
| `ServidorEscolhido` | precedência: salvo > padrão do lançador > `localhost:8080`; leitura preguiçosa (as Preferences só existem depois do `create()`); valor salvo inválido é ignorado |
| `TrocaDeServidor` | trocar de endereço encerra a sessão (o logout vai para o servidor antigo) |
| `VerificadorDeServidor` | "Testar conexão" com `GET /api/saude` no endereço ainda não salvo |
| `ServidorHttp` | lê o endereço a cada chamada: a troca vale na hora, sem recriar o adaptador |

### Servidor publicável (mudanças mínimas, rotas antigas iguais)

`GET /api/saude` público (`{"status":"ok"}`, sem tocar no banco); porta por `MISSAOMARTE_PORTA` ou, na falta, `PORT`; encerramento gracioso; JAR com nome fixo; `Dockerfile` em duas etapas, com usuário sem privilégios e `/dados` em volume; `DEPLOY.md` com Wi-Fi local e contêiner na nuvem.

## Alternativas consideradas

- **Spring Boot Actuator (`/actuator/health`), como no plano da equipe.** Mais uma dependência e um endereço fora de `/api`; o enunciado e o "Testar conexão" pedem uma rota simples. Ficou `/api/saude`.
- **Retrato e paisagem.** O jogo foi desenhado em 4:3 deitado; em retrato, o mapa e o painel não caberiam com tamanho legível. Paisagem fixa.
- **Trocar `List.of` etc. em `domain` à mão.** Quebraria a regra do hash, e o verificador provou que o D8 já resolve esses casos.
- **Encerrar o servidor de outra fase que ocupava a porta 8080 durante a validação.** Era um processo da usuária; o servidor da Fase 6 foi validado na porta 8081, o que também exercitou `MISSAOMARTE_PORTA`.

## Consequências

- Os avisos do Lint (2, nenhum erro) ficam registrados: orientação fixa (`DiscouragedApi`) e `allowBackup` sem regras de extração (`DataExtractionRules`).
- Bibliotecas nativas do libGDX 1.12.1 provavelmente não estão alinhadas para aparelhos com páginas de 16 KB, exigência recente da Play Store; não afeta o emulador nem o APK de debug. O app não é publicado na loja.
- APK de release sem assinatura: serve para inspecionar o manifesto, não para instalar.
- Botões do menu ficam com cerca de 27 dp num celular 20:9 (abaixo dos 48 dp recomendados), mas são largos; os controles da partida, num celular 20:9 de 1080 px e 420 dpi, ficam com cerca de 44 dp por braço da cruz, 66 dp no Embarcar, 49 dp no Abortar e 38 dp no Pausar (menor de propósito, por ser pouco usado e ficar longe do polegar).
