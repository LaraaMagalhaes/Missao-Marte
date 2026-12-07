# Fase 6 — Android

O mesmo jogo da Fase 5 rodando no **desktop** e no **Android**, com o mesmo `core`: controles por toque, caixa de texto do celular, o endereço do servidor configurável dentro do jogo e o servidor pronto para ser publicado (Wi-Fi local ou contêiner).

Regras e camadas preservadas: `domain` idêntico ao da Fase 5 (18 arquivos, SHA-1); em `application` só entraram arquivos novos; em `infrastructure` mudou um arquivo (ranking local sem `Files.readString`, que não existe no Android). Decisões em [ADR-008](../../docs/adr/ADR-008-android-toque-e-servidor-configuravel.md); registro completo em [`docs/tutorial.md`](docs/tutorial.md).

![Partida no emulador com os controles de toque](docs/evidencias/android-02-partida-controles.png)

## Estrutura

```text
fase-6-android/
  cliente/
    core/        o jogo inteiro (domain, application, infrastructure, gdx), sem nada de Android
      application/servidor/   + EnderecoServidor, ServidorEscolhido, TrocaDeServidor, portas novas
      gdx/toque/              LayoutDeToque, RepeticaoDeToque, ControleDeToque (puros, testados)
      gdx/plataforma/         PreferenciasLibgdx
      gdx/                    + TelaServidor, FormularioServidor, ModoDeEntrada, TeclasEquivalentes
    lwjgl3/      lançador desktop (com -Dmissaomarte.toque=true para testar o toque com o mouse)
    android/     AndroidLauncher, manifesto, ícone; só entra no build se houver Android SDK
    tools/       gerador do ícone e verificador de APIs do Android
  servidor/      API da Fase 5 + /api/saude + Dockerfile + DEPLOY.md
  docs/          tutorial.md e evidencias/
```

## Requisitos

- JDK 17 a 21. Desktop: OpenGL 2.0.
- Android (só para gerar o APK): Android SDK com a plataforma 35 e o build-tools 34.0.0. Crie `cliente/local.properties` (não é versionado) com barras normais no caminho:

  ```properties
  sdk.dir=C:/Users/<seu usuário>/AppData/Local/Android/Sdk
  ```

  ou defina `ANDROID_HOME`. **Sem o SDK, o módulo `android` fica de fora e o desktop compila normalmente.**
- Para testar no Android: um emulador do Android Studio (API 26 ou mais nova) ou celular com depuração USB.

## Como executar

**Servidor** (terminal 1), na pasta `servidor`:

```powershell
.\gradlew.bat test                        # 27 testes
.\gradlew.bat bootRun --console=plain     # http://localhost:8080
```

**Desktop** (terminal 2), na pasta `cliente`:

```powershell
.\gradlew.bat clean build                                     # 278 testes; com SDK, gera também os APKs
.\gradlew.bat :lwjgl3:run --console=plain                     # como na Fase 5
.\gradlew.bat :lwjgl3:run "-Dmissaomarte.toque=true" --console=plain   # modo toque, janela 1200 x 540
.\gradlew.bat :lwjgl3:run "-Dmissaomarte.toque=true" "-Dmissaomarte.janela=max" --console=plain   # maior janela que cabe no monitor
```

> No PowerShell, opções `-D...` e `-P...` com ponto no nome precisam de aspas: sem elas, o PowerShell corta `-Dmissaomarte.toque=true` no ponto e o Gradle responde "Task '.toque=true' not found".

**Android**, na pasta `cliente`, com o emulador aberto (ou o celular ligado):

```powershell
.\gradlew.bat :android:assembleDebug
```
```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r android\build\outputs\apk\debug\android-debug.apk
```

O APK vem com o servidor padrão `http://10.0.2.2:8080` (o computador, visto de dentro do emulador). Para outro padrão:

| Situação | Comando |
| --- | --- |
| Emulador (padrão) | `.\gradlew.bat :android:assembleDebug` |
| Celular no mesmo Wi-Fi do PC | `.\gradlew.bat :android:assembleDebug "-PservidorPadrao=http://192.168.0.10:8080"` (o IP do PC) |
| Celular no cabo USB | padrão `http://localhost:8080` e `adb reverse tcp:8080 tcp:8080` |
| Servidor na nuvem | `"-PservidorPadrao=https://seu-servico.exemplo.com"` |

Valor fora do formato `http(s)://máquina[:porta]` derruba o build. Em qualquer caso, o jogador pode trocar o endereço no jogo: botão **Servidor** no menu ou na tela de conta.

Outras tarefas:

```powershell
.\gradlew.bat :android:verificarApiMinima   # procura no APK métodos do Java ausentes no Android 8.0
.\gradlew.bat :tools:gerarIcone             # redesenha o ícone em android/src/main/res/mipmap-*
.\gradlew.bat :lwjgl3:capturarTelas "-Dmissaomarte.toque=true"   # capturas do modo toque (servidor no ar)
```

## Controles

| Tela | Toque (celular ou modo toque) | Teclado (desktop) |
| --- | --- | --- |
| Todas | botão de som no canto; **Voltar** do Android = `Esc` | `M` som, `Esc` volta |
| Menu | toque na opção; botão **Servidor** no canto | `1` a `6`, setas, `Enter`, `F3` servidor |
| Entrar / criar conta | toque no campo abre a **caixa de texto do sistema** (senha com teclado de senha, começando vazia) | digitar, `Tab`, `F2`, `F3`, `Enter` |
| Servidor | toque nos campos, **HTTPS**, **Testar conexão**, **Salvar**, **Padrão**, **Voltar** | digitar, `Tab`, `F2` HTTPS, `F5` testa, `Enter` salva, `F6` padrão |
| Partida | **direcional em cruz à esquerda** (segure para repetir); **Embarcar**, **Abortar** e **Pausar** redondos à direita; toque numa célula anda até ela, na nave embarca | `W A S D` ou setas, `C`, `P`, `Q`/`Esc` |
| Controle Bluetooth | direcional = setas, **A** embarca, **B** = `Esc` | — |

Telas 16:9 ou 4:3 não têm sobra suficiente dos lados: a partida usa os botões pequenos do painel, como no desktop.

## Testar pelo iPad (Sunshine + Moonlight)

Sem celular com cabo de dados, dá para jogar o modo toque com o dedo transmitindo o PC para um iPad: o Sunshine (no PC) envia a tela e o Moonlight (no iPad) devolve os toques como mouse.

1. No Moonlight do iPad, em **Settings**, deixe **Touch Mode** em **Touchscreen** (o dedo vira o mouse no ponto tocado; em Trackpad, o dedo move o cursor como num notebook).
2. No PC, com o servidor no ar se for jogar conectado, abra o jogo pela pasta `cliente`, na maior janela 20:9 que cabe no monitor:
   ```powershell
   .\gradlew.bat :lwjgl3:run "-Dmissaomarte.toque=true" "-Dmissaomarte.janela=max" --console=plain
   ```
   Não maximize a janela: num monitor 16:9 ela fica sem sobra dos lados e os controles grandes somem. Um tamanho fixo (`-Dmissaomarte.janela=1800x810`) também vale; se for maior que o monitor, o jogo encolhe na mesma proporção e avisa no terminal.
3. No iPad, abra o **Desktop** no Moonlight. Se a janela ficar pequena, **pinça** dá zoom e **dois dedos** movem a imagem.
4. Para digitar o nome ou a senha, toque no campo e abra o teclado do iPad com **três dedos** na tela.
5. Para sair da transmissão, deslize a partir da **borda esquerda** do iPad.

Segurar uma seta funciona: o Moonlight troca o botão esquerdo pelo direito depois de 0,65 s parado, e o jogo trata esse direito como o mesmo dedo segurando. Dois dedos ao mesmo tempo não viram dois toques (o Moonlight usa para gestos). Este caminho foi preparado a partir do código do Moonlight e de testes de unidade; o teste no iPad está **pendente**.

## Servidor: publicação

Roteiro completo em [`servidor/DEPLOY.md`](servidor/DEPLOY.md): Wi-Fi local (`MISSAOMARTE_ENDERECO=0.0.0.0`, regra de firewall só para rede privada, IP do PC, `adb reverse`) e contêiner na nuvem (`PORT`, verificação de saúde em `/api/saude`, volume em `/dados`, HTTPS pelo provedor). Mudanças no servidor, sem alterar as rotas da Fase 5:

| Mudança | Para quê |
| --- | --- |
| `GET /api/saude` público → `{"status":"ok"}` | "Testar conexão" do jogo e verificação de saúde da nuvem |
| Porta: `MISSAOMARTE_PORTA`, senão `PORT`, senão 8080 | provedores de nuvem informam a porta em `PORT` |
| Encerramento gracioso e JAR `missao-marte-servidor.jar` | parar o contêiner sem cortar requisições; nome fixo para o Dockerfile |
| `Dockerfile` em duas etapas, usuário sem privilégios, `/dados` em volume | publicar em quem roda contêineres |

## Limitações

- **Celular real não testado**: os cabos disponíveis só carregam. Tudo o que é de Android foi verificado no emulador (API 35, x86_64); a compatibilidade com o Android 8.0 foi conferida no APK, não num aparelho com Android 8.
- **Transmissão para o iPad não verificada** neste registro: depende do iPad da usuária (roteiro acima).
- **Controle Bluetooth não verificado** com um controle real (só o mapeamento, em teste de unidade).
- **HTTP só no debug**: o release só aceita HTTPS, e não há HTTPS de ponta a ponta sem um provedor ou certificado.
- **APK de release sem assinatura** e nenhuma publicação na loja; as bibliotecas nativas do libGDX 1.12.1 podem não atender à exigência de páginas de 16 KB da Play Store.
- **Imagem Docker não gerada**: o `docker build` foi iniciado, mas o motor do Docker caiu por falta de memória nesta máquina (ver o tutorial, seção 6). O servidor foi validado como JAR com as mesmas variáveis.
- **Publicação na nuvem não feita**; planos gratuitos costumam apagar o banco H2 e dormir sem uso (o primeiro acesso pode passar dos 5 s do jogo).
- Itens da Fase 5 continuam: pontuação não verificável pelo servidor, sem limite de tentativas de login, sem fila de reenvio.
