# Fase 3 — Tutorial da adaptação para libGDX

Registro técnico da Fase 3: como o jogo de console da Fase 2 passou a ter uma janela gráfica com libGDX, sem mudar nenhuma regra. Comandos e saídas foram executados neste projeto (Windows 11, JDK 17.0.12, Gradle 8.7). O roteiro de validação na janela está na seção 5.

## 1. Estado de origem e destino

### Antes (Fase 2)

- Um projeto Gradle de módulo único, com plugin `application`.
- Interface de texto no pacote `console` (`JogoConsole`, `Terminal`, `RenderizadorMapa`...), iniciada por `Main`.
- 85 testes, 13 deles do console (76 antes das regras do ADR-006).

### Depois (Fase 3)

- Projeto **multi-módulo**: `core` (o jogo, independente de plataforma) e `lwjgl3` (só o lançador da janela desktop).
- `domain`, `application` e `infrastructure` copiados **sem alteração** para o `core`.
- Novo pacote `gdx` no `core`: a aplicação libGDX, cinco telas (menu, como jogar, nova missão, partida, ranking) e classes de apoio testáveis.
- Evoluções de interface que não existiam no console: menu por setas e mouse, tela "Como jogar" gerada a partir das regras e pausa (`P` ou janela minimizada) que não conta no tempo da partida.
- O console e o `Main` não fazem parte desta fase. Continuam funcionando na Fase 2.
- 137 testes, nenhum abre janela.

### Equivalências

| Fase 2 | Fase 3 |
| --- | --- |
| `Main` (monta as dependências) | `lwjgl3/LancadorDesktop` (composition root do desktop) |
| `JogoConsole` (menu e fluxo) | `MissaoMarteJogo` + `TelaMenu`, `TelaComoJogar`, `TelaNovaPartida`, `TelaPartida`, `TelaRanking` |
| menu numerado lido do teclado | `MenuPrincipal` (números, setas e mouse) + `TelaMenu` |
| `Terminal` (`Scanner` e `System.out`) | `InputProcessor` de cada tela + `RecursosGraficos` (batch, fonte, formas) |
| `InterpretadorComandos` (texto → `Comando`) | `MapeadorTeclas` (código de tecla → `Comando`) |
| `RenderizadorMapa` (mapa em caracteres) | `TelaPartida` com `ShapeRenderer` e `BitmapFont`, posicionada por `GradeTela` |
| `SimbolosConsole` (tipo → caractere) | `AparenciaElemento` (tipo → letra e cor) |
| `NarradorEventos` (evento → frase) | `TextosEventos` (evento → frase sem emoji) |
| perguntas de nome, dificuldade e tamanho | `FormularioNovaPartida` + `TelaNovaPartida` |
| estatísticas e recorde após vitória | `ResultadoVitoria` + `TelaRanking` |
| `Clock` do sistema passado à `Partida` | `RelogioPausavel`, um por partida, para a pausa |
| não existia | `GuiaDoJogo` + `TelaComoJogar` |
| `gradlew run` | `gradlew :lwjgl3:run` |

### Arquitetura antes

```mermaid
flowchart TB
    Main --> JogoConsole
    Main --> RepositorioRankingJson
    subgraph console
        JogoConsole --> Terminal
        JogoConsole --> InterpretadorComandos
        JogoConsole --> RenderizadorMapa
    end
    console --> application
    console --> domain
    application --> domain
    RepositorioRankingJson -. implementa .-> RepositorioRanking
    subgraph application
        Partida
        ServicoRanking --> RepositorioRanking{{RepositorioRanking}}
    end
```

### Arquitetura depois

```mermaid
flowchart TB
    subgraph lwjgl3["módulo lwjgl3"]
        LancadorDesktop
    end
    subgraph core["módulo core"]
        subgraph gdx["gdx (único pacote com libGDX)"]
            MissaoMarteJogo --> TelaBase
            TelaBase --> RecursosGraficos
            TelaMenu & TelaNovaPartida & TelaPartida & TelaRanking -. estendem .-> TelaBase
            TelaPartida --> MapeadorTeclas
            TelaPartida --> GradeTela
            TelaPartida --> TextosEventos
            TelaPartida --> AparenciaElemento
            TelaNovaPartida --> FormularioNovaPartida
        end
        subgraph application
            Partida
            MissaoFactory
            ServicoRanking --> RepositorioRanking{{RepositorioRanking}}
        end
        subgraph domain
            Missao
            Nave
        end
        subgraph infrastructure
            RepositorioRankingJson
        end
    end
    LancadorDesktop --> MissaoMarteJogo
    LancadorDesktop --> RepositorioRankingJson
    gdx --> application
    gdx --> domain
    application --> domain
    RepositorioRankingJson -. implementa .-> RepositorioRanking
    LibGDX[(libGDX)]
    gdx --> LibGDX
    LancadorDesktop --> LibGDX
```

A regra de dependência é a mesma das fases anteriores, com `gdx` no lugar de `console`: as setas só apontam para dentro (`gdx` → `application` → `domain`), e o libGDX só é conhecido pelo `gdx` e pelo `lwjgl3`. O `ArquiteturaTest` confere isso a cada build (seção 5).

## 2. Conceitos de libGDX aplicados

### O que é o libGDX e por que dois módulos

O libGDX é uma biblioteca de jogos em Java. O código do jogo usa uma API comum (`com.badlogic.gdx`: `Game`, `Screen`, `SpriteBatch`, `Gdx.input`...) e um **backend** implementa essa API para cada plataforma: LWJGL3 (Windows, Linux e macOS, com GLFW e OpenGL), Android, iOS e navegador.

Por isso o projeto tem dois módulos:

| Módulo | Depende de | Contém |
| --- | --- | --- |
| `core` | `gdx` (só a API) | regras, telas e conversões; não sabe em que plataforma roda |
| `lwjgl3` | `core`, `gdx-backend-lwjgl3`, `gdx-platform:natives-desktop` | só o `LancadorDesktop`, que cria a janela |

Na Fase 6 entra um módulo `android` ao lado do `lwjgl3`, reaproveitando o mesmo `core` sem alteração.

O `build.gradle` da raiz fixa a versão num lugar só (`gdxVersion = '1.12.1'`). Os módulos leem essa propriedade, porque API, backend e nativos precisam estar na mesma versão. O `core` usa o plugin `java-library` e declara o `gdx` como `api`, e não como `implementation`: as classes públicas do `core` estendem tipos do libGDX (`MissaoMarteJogo extends Game`), e quem usa o `core` precisa enxergá-los.

A versão 1.12.1 é a mesma do material da disciplina e já estava no cache do Gradle. A troca por uma versão mais nova fica registrada como limitação (seção 6).

### Ciclo de vida da aplicação e das telas

O backend chama os métodos da aplicação. O jogo nunca os chama diretamente.

| Método | Quando | O que o projeto faz |
| --- | --- | --- |
| `create()` | uma vez, com o OpenGL pronto | `MissaoMarteJogo` cria `RecursosGraficos` e abre o menu |
| `resize(l, a)` | janela criada ou redimensionada | `TelaBase` atualiza o viewport |
| `render()` | a cada quadro (~60 por segundo) | `Game` repassa para a tela atual, e `TelaBase` limpa, prepara a câmera e desenha |
| `pause()` / `resume()` | minimizar e restaurar; no desktop, `pause()` também vem antes de fechar | registrado no log |
| `dispose()` | uma vez, ao fechar | descarta a tela atual e libera os recursos de vídeo |

`Game` é uma `ApplicationListener` que guarda uma `Screen` atual e repassa para ela `render`, `resize`, `pause` e `resume`. `setScreen(nova)` chama `hide()` na tela que sai e `show()` + `resize()` na que entra. Cada tela é um **estado** do jogo (menu, nova missão, partida, ranking) com o próprio comportamento de entrada e desenho, e trocar de estado é trocar o objeto: é o padrão **State**, com `MissaoMarteJogo` no papel de contexto.

Log real de uma execução (`gradlew :lwjgl3:run`), ao abrir a janela:

```text
[MissaoMarte] MissaoMarteJogo.create(janela 800x600)
[MissaoMarte] TelaMenu.show()
[MissaoMarte] TelaMenu.resize(800, 600)
[MissaoMarte] MissaoMarteJogo.resize(800, 600)
[MissaoMarte] TelaMenu.resize(800, 600)
```

O `resize()` aparece **duas vezes** no início, e as duas chamadas têm origens diferentes. A primeira vem de dentro do `create()`: o `setScreen` do `Game` chama `show()` e em seguida `resize()` com o tamanho atual da janela, para a tela nova começar com o viewport certo. A segunda vem do backend LWJGL3, que avisa a aplicação do tamanho da janela logo depois de criá-la; o `Game` repassa esse aviso para a tela atual.

Ao fechar a janela no desktop, o backend pausa a aplicação antes de destruí-la. Log real da mesma execução, ao fechar a janela no menu:

```text
[MissaoMarte] MissaoMarteJogo.pause()
[MissaoMarte] TelaMenu.pause()
[MissaoMarte] MissaoMarteJogo.dispose()
[MissaoMarte] TelaMenu.hide()
[MissaoMarte] TelaMenu.dispose()
```

`pause()` vem antes de `dispose()`. Dentro do `dispose()` do jogo, o `Game` esconde a tela atual (`hide()`) e o `MissaoMarteJogo` a descarta (`dispose()`) antes de liberar os recursos de vídeo. O processo terminou com código 0, sem exceções.

Quem libera o quê:

| Recurso | Por que precisa de `dispose()` | Quem cria | Quem libera |
| --- | --- | --- | --- |
| `SpriteBatch` | buffer de vértices e shader na placa de vídeo | `RecursosGraficos` | `RecursosGraficos.dispose()` |
| `ShapeRenderer` | idem | `RecursosGraficos` | idem |
| `BitmapFont` | textura com as letras | `RecursosGraficos` | idem |
| telas | não guardam recurso de vídeo; o `dispose()` só registra no log | cada tela que navega | `MissaoMarteJogo.irPara()` (tela que sai) e `MissaoMarteJogo.dispose()` (tela atual) |

O `Game` do libGDX chama `hide()` na tela que sai, mas **não** o `dispose()`. Por isso existe `irPara(tela)`: troca de tela e descarta a anterior, para que o ciclo de vida de cada tela termine de fato.

### Câmera e viewport

Todas as telas desenham num **mundo de 800 x 600 unidades**, qualquer que seja o tamanho da janela. A `OrthographicCamera` define essa área, e o `FitViewport` decide como encaixá-la na janela: escala o mundo para o maior tamanho que caiba **mantendo a proporção 4:3** e deixa faixas vazias onde sobra espaço. Num `resize()`, `viewport.update(l, a, true)` recalcula a escala e centraliza a câmera.

Antes de desenhar, a cada quadro, `RecursosGraficos.prepararQuadro()` chama `viewport.apply()` e passa `camera.combined` ao `SpriteBatch` e ao `ShapeRenderer`. Sem essa matriz eles desenhariam em pixels da janela, e o texto e as formas sairiam do lugar ao redimensionar.

### Por que desenhar 60 vezes se o jogo é por turnos

O libGDX chama `render()` continuamente, e é assim que a tela se mantém visível, o cursor do nome pisca e o tempo de partida no painel avança. Mas o **estado do jogo** só muda dentro de `keyDown`, uma vez por tecla válida: `TelaPartida.teclaNoTurno` chama `Partida.executar(comando)` e guarda as mensagens. O `render()` só lê o estado e o desenha. É o mesmo modelo do console, em que cada linha digitada era um turno.

Tecla sem comando (`MapeadorTeclas` devolve vazio) não chama `executar`: não custa ponto e não move os inimigos, como "Comando inválido" no console.

### Texto e formas

- `ShapeRenderer` desenha os quadrados das células e dos elementos (`ShapeType.Filled`) e as linhas da grade (`ShapeType.Line`).
- `BitmapFont` desenha letras e painéis. O `y` passado ao `draw` é o **topo** do texto; para centralizar uma letra na célula, `TelaPartida.letraCentralizada` sobe meia altura medida com `GlyphLayout`.
- `SpriteBatch` e `ShapeRenderer` nunca ficam abertos ao mesmo tempo: `TelaBase.formas(...)` e `TelaBase.textos(...)` fazem `begin()` e `end()` em volta de cada bloco.
- A fonte padrão (`lsans-15`) tem os acentos do português, mas não tem emojis. Por isso os textos da janela são acentuados e não usam 🚀🏆✨ como o console.

## 3. Decisões de projeto

### O ranking já estava em `application`

O enunciado pede para mover a porta do ranking de `infrastructure` para `application` e criar um serviço com a regra. Neste projeto isso **já foi feito na Fase 1** (ADR-001): `RepositorioRanking` e `RegistroRanking` estão em `application.ranking`, a regra do Top 5 está em `ServicoRanking`, e só `RepositorioRankingJson` fica em `infrastructure`. Nesta fase o arquivo não mudou. As telas usam o mesmo `ServicoRanking` que o console usava, sem copiar a regra. O limite continua 5, que é a regra da Fase 0 seguida desde o início (ADR-002), e não 10.

### Conversão de coordenadas numa classe própria (`GradeTela`)

No jogo o y cresce para baixo (`CIMA` faz `y - 1`) e no libGDX cresce para cima. Se cada tela fizesse essa conta, o erro "a nave sobe quando aperto para baixo" poderia aparecer em qualquer lugar. A conversão fica numa classe só, sem libGDX, testada como Java puro (GRASP **Pure Fabrication**). Ela também calcula o tamanho da célula para o raio escolhido, centraliza a grade e já faz o caminho inverso, de ponto da tela para célula, que servirá ao toque no Android.

### Tecla → comando fora das telas (`MapeadorTeclas`)

A tela não decide qual tecla faz o quê; ela pergunta ao `MapeadorTeclas` e entrega o `Comando` à `Partida`. A `Partida` não sabe se o comando veio de um teclado, de um toque ou de um teste (GRASP **Indirection** e **Protected Variations**). Trocar ou acrescentar teclas não mexe em regra nenhuma, e o mapeamento é testado sem janela.

### Mais lógica em classes puras

O enunciado pede no mínimo os testes de tecla e de coordenada. Foram extraídas também `FormularioNovaPartida`, `TextosEventos`, `AparenciaElemento` e `ResultadoVitoria`: tudo o que tem decisão (limite do nome, tamanho mínimo do mapa por dificuldade, mensagem de recorde, legenda) ficou fora das telas e coberto por testes. As telas só repassam teclas e desenham.

### Regras de entrega na plataforma (ADR-006)

Durante a revisão da Fase 3 a equipe comparou o projeto com o enunciado da Fase 1 e encontrou exigências que a Fase 0 não cumpria: desembarque na base liberando a capacidade, vitória só com todos entregues, indicadores que fecham com o total, capacidade coerente com a dificuldade e colisão que tira pontos. Elas foram implementadas **na Fase 1** e copiadas para as Fases 2 e 3, de modo que as três continuam com as mesmas regras ([ADR-006](../../../docs/adr/ADR-006-entrega-na-base.md)). Na Fase 3 isso exigiu apenas: o texto do novo evento em `TextosEventos` (o compilador acusou a falta, porque o `switch` é exaustivo), o indicador "Entregues" no painel e a capacidade na tela de nova missão.

### Pausa sem mexer na regra (`RelogioPausavel`)

A `Partida` mede a duração com o `Clock` que recebe no construtor (DIP, desde a Fase 1). Para pausar, a tela de nova missão cria um `RelogioPausavel` por partida e o entrega à `Partida` e à `TelaPartida`. `P` congela o relógio e bloqueia os turnos; minimizar a janela também, porque `TelaPartida.pause()` é chamado pelo ciclo de vida. Resultado: o tempo pausado não entra na duração nem no ranking, e nenhuma classe de `application` mudou. Pausar não virou `Comando`: é uma ação da interface, não da regra.

### "Como jogar" gerado das regras (`GuiaDoJogo`)

O texto da tela não tem números escritos à mão. `GuiaDoJogo` lê pontos iniciais, quantidades e capacidade de `Dificuldade`, a penalidade de `Partida.PENALIDADE_COLISAO`, o valor de cada passageiro da própria classe, as teclas do `MapeadorTeclas` e o tamanho do ranking de `ServicoRanking.LIMITE`. Se uma regra mudar, o guia acompanha, e o `GuiaDoJogoTest` confere os valores.

### Menu por setas e mouse (`MenuPrincipal`)

A seleção, a volta nas pontas, os atalhos de 1 a 5 e a pergunta "qual opção está sob este ponto" ficam em `MenuPrincipal`, em unidades do mundo. A tela só converte a posição do mouse com `viewport.unproject` (`RecursosGraficos.paraMundo`), o que desconta a escala e as faixas do `FitViewport`, e desenha a faixa destacada. A mesma conta servirá ao toque no Android. A numeração mudou em relação ao console para incluir "Como Jogar": 1 Iniciar, 2 Como Jogar, 3 Ranking, 4 Resetar, 5 Sair.

### Tamanho do mapa escolhido pelo jogador

O console perguntava o tamanho do mapa, e a janela mantém isso: setas `↑` `↓` na tela de nova missão, a partir do mínimo que a dificuldade exige (`MissaoFactory.raioMinimo`, a mesma regra que impede o travamento da Fase 0). O máximo na janela é 10 (21 x 21 células). O domínio aceita até 50, mas com mais células a letra deixa de caber; esse é um limite da interface, registrado em `FormularioNovaPartida.RAIO_MAXIMO_NA_TELA`.

### Padrões: o que segue o padrão e o que só se parece

| Padrão ou princípio | Onde | Avaliação |
| --- | --- | --- |
| **State** | `MissaoMarteJogo` (contexto) e as cinco telas (estados); `irPara` troca o estado | Segue: cada estado tem entrada e desenho próprios, e a troca é feita pelos próprios estados |
| **Template Method** | `TelaBase.render()` é final e chama `desenhar()`; `show()` chama `criarEntrada()` | Segue: o esqueleto fica na base, e os passos variáveis, nas subclasses |
| **Injeção de dependência** (manual) | `MissaoMarteJogo(fabrica, ranking, relogio)`, montado em `LancadorDesktop` | Segue, sem framework: o jogo não cria suas dependências |
| **Composition root** | `LancadorDesktop` | Segue: único lugar que escolhe classes concretas |
| **Pure Fabrication** (GRASP) | `GradeTela`, `MapeadorTeclas`, `FormularioNovaPartida`, `MenuPrincipal`, `GuiaDoJogo` | Segue: classes que não representam nada do domínio e existem para tirar responsabilidade das telas |
| **Decorator** (GoF) | `RelogioPausavel` envolve outro `Clock` | Segue: é um `Clock`, recebe um `Clock` e acrescenta a pausa sem que a `Partida` perceba a diferença |
| **Controller** (GRASP) | `TelaPartida` recebe a entrada e delega à `Partida` | Segue na entrada; a mesma classe também desenha, então não é um controlador "puro" |
| **Adapter** | `MapeadorTeclas` | **Só se parece**: converte um formato em outro, mas não implementa uma interface-alvo existente para encaixar uma classe incompatível. É uma tabela de tradução |
| **Observer** | `InputAdapter` registrado em `Gdx.input` | **É do libGDX**, não do projeto: as telas só se inscrevem. O Observer do próprio jogo (eventos → som) fica para a Fase 4 |
| **SRP** | `RecursosGraficos` (recursos), `TelaBase` (ciclo e desenho), telas (fluxo de cada estado) | `TelaBase` depende só de `RecursosGraficos`, e não do jogo inteiro |
| **DIP** | `ServicoRanking` → `RepositorioRanking`; o jogo recebe o serviço pronto | Mantido das fases anteriores |

## 4. Passo a passo

Cada passo virou um commit pequeno, que compila (ver `git log -- fases/fase-3-libgdx`):

1. **Esqueleto multi-módulo.** Criar `settings.gradle` (`include 'core', 'lwjgl3'`), o `build.gradle` da raiz com `gdxVersion` e a configuração comum, `core/build.gradle` e `lwjgl3/build.gradle`; copiar o wrapper 8.7 da Fase 2. Conferido com `gradlew projects` (dois módulos) e `gradlew :lwjgl3:dependencies` (backend e nativos na versão 1.12.1).
2. **Copiar as camadas.** `domain`, `application` e `infrastructure` para `core/src/main/java`, e os testes delas para `core/src/test/java`. Os 13 testes de console ficaram na Fase 2. Resultado: 63 testes passando, 32 fontes idênticos por hash.
3. **Regra de dependência.** O `ArquiteturaTest` ganhou dois testes: nenhum `com.badlogic` fora do `gdx`, e `infrastructure` só com `java`, `domain` e `application`.
4. **Classes puras**, cada uma com seus testes e commit: `MapeadorTeclas`, `GradeTela`, `TextosEventos`, `AparenciaElemento`, `FormularioNovaPartida`.
5. **Base gráfica.** `RecursosGraficos` e `TelaBase`.
6. **Telas.** `MissaoMarteJogo` com menu e ranking; depois `TelaPartida`; depois `TelaNovaPartida` e a opção 1 do menu.
7. **Lançador.** `LancadorDesktop` no `lwjgl3`. `gradlew clean build`: 110 testes.
8. **Execução.** `gradlew :lwjgl3:run "-Dmissaomarte.semente=1"`: a janela abriu e o log registrou o ciclo da seção 2. A equipe validou o roteiro na janela (seção 5).
9. **Revisão de conformidade.** Comparação com os enunciados das Fases 1 a 3 do professor; regras de entrega implementadas na Fase 1 e sincronizadas nas Fases 2 e 3 (ADR-006). `core` ressincronizado: 121 testes.
10. **Painel e nova missão** com "Entregues", capacidade e viagens.
11. **Pausa.** `RelogioPausavel` (com testes) e depois a pausa na `TelaPartida`.
12. **Como jogar.** `GuiaDoJogo` (com testes) e `TelaComoJogar`.
13. **Menu navegável.** `MenuPrincipal` (com testes), `RecursosGraficos.paraMundo` e a nova `TelaMenu`. 137 testes.

### Problemas encontrados

| Problema | Causa | Solução |
| --- | --- | --- |
| O teste de arquitetura passaria mesmo vazio? | Um teste que nunca falha não prova nada | Prova: um `Intruso.java` com `import com.badlogic.gdx.Gdx` foi posto no `domain`; dois testes falharam apontando o arquivo; o intruso foi removido |
| Emojis do console não apareceriam na janela | A fonte `lsans-15` não tem esses glifos, e o `BitmapFont` simplesmente não desenha o que não conhece, sem erro | `TextosEventos` sem emojis. O teste `GlifosFontePadrao` lê a lista de caracteres do `lsans-15.fnt` dentro do jar do libGDX e confere cada letra de cada texto, sem OpenGL |
| Dúvida se a fonte padrão tinha acentos (o material de referência usa textos sem acento) | — | Conferido no próprio `.fnt`: ã, ç, é, í, ó, ú, õ, â, ê, ô, à estão lá. Textos acentuados |
| Dois testes de `FormularioNovaPartida` falharam na primeira execução | Erros nos próprios testes: "Conceição" menos duas letras é "Conceiç"; e o 16º caractere de "Comandante Lara da Silva" era um espaço, removido pelo `trim` | Expectativas corrigidas; o limite do nome passou a ser testado com um nome sem espaço na borda |
| Caixa de fim de partida planejada semitransparente | O `ShapeRenderer` só respeita o alfa com o *blending* do OpenGL ligado | Caixa opaca. Transparência e efeitos ficam para a Fase 4 |
| O `Game` não descarta telas | `setScreen` chama `hide()`, mas nunca `dispose()` da tela anterior | `MissaoMarteJogo.irPara()` troca e descarta; `dispose()` do jogo descarta a tela atual |
| Evento novo sem texto na janela | A sincronização com o ADR-006 trouxe `PASSAGEIROS_ENTREGUES` | O compilador recusou o `switch` de `TextosEventos` até o evento ganhar texto: a decisão de não usar `default` funcionou como previsto |
| "5º colocado" apareceria como "5 colocado" | O `GuiaDoJogoTest` mostrou que a fonte padrão não tem o "º" | Texto trocado para "último colocado" |
| Mensagens do turno podiam encostar na legenda | Painel com uma linha por indicador deixava pouco espaço | Indicadores agrupados em menos linhas; espaço das mensagens quase dobrou |
| `clean build` falhou com "Unable to delete ... core-1.0.0.jar" | Uma janela do jogo estava aberta e o Windows trava o jar em uso | Fechar o jogo antes do `clean`; sem `clean`, `:core:test` roda normalmente. Aviso no README |

## 5. Testes e evidências

### Testes

137 testes em 22 classes, todos no `core`, nenhum com janela ou OpenGL.

| Classe | Testes | O que cobre |
| --- | ---: | --- |
| `ArquiteturaTest` | 5 | `domain` só com Java; `application` sem `gdx`, `infrastructure` e libGDX; `infrastructure` sem interface; nenhum `com.badlogic` fora do `gdx`; regras sem `System.out`/`Scanner` |
| `domain.*` (7 classes) | 32 | iguais à Fase 2: posição, mapa, nave (com desembarque), passageiros, dificuldade (com capacidade), missão (entrega e indicadores), movimento aleatório |
| `application.PartidaTest` | 16 | igual à Fase 2: turno completo, pontuação, colisão com perda de pontos, entrega parcial, vitória por entrega e derrota |
| `application.MissaoFactoryTest` | 7 | igual à Fase 2, com capacidade por dificuldade |
| `application.ranking.ServicoRankingTest` | 6 | igual à Fase 2: só vitórias, Top 5, empate, recorde, limpar |
| `infrastructure.ranking.*` (2 classes) | 8 | iguais à Fase 2: JSON, arquivo real com `@TempDir` |
| `gdx.MapeadorTeclasTest` | 12 | letras do console, setas, Espaço e Esc; teclas sem comando (E, X, P, Enter, 1, Shift...) não geram turno; ajuda cita a pausa e é desenhável; todo comando tem tecla |
| `gdx.GradeTelaTest` | 8 | x crescente, **y invertido**, `CIMA` sobe na tela, centro da célula, grade centralizada em área retangular, ponto → célula, ponto fora, área inválida |
| `gdx.TextosEventosTest` | 14 | frases de embarque, colisão (com os 5 pontos) e entrega; todo evento tem texto e a fonte desenha todas as letras dele; a conferência reconhece acentos e recusa emoji |
| `gdx.AparenciaElementoTest` | 4 | mesmas letras do console, cores distintas, cor devolvida é cópia, legenda gerada dos tipos e desenhável |
| `gdx.FormularioNovaPartidaTest` | 8 | padrões do console, digitar e apagar com acento, teclas de controle recusadas, espaços, limite de 16, ciclo de dificuldade, limites do mapa, dificuldade maior amplia o mapa |
| `gdx.ResultadoVitoriaTest` | 3 | sem recorde anterior, novo recorde, recorde a ser batido |
| `gdx.RelogioPausavelTest` | 4 | acompanha a base sem pausa; parado na pausa e descontado ao retomar; chamadas repetidas; duração da `Partida` ignora a pausa |
| `gdx.GuiaDoJogoTest` | 4 | dificuldades com os números da tabela; pontos reais dos passageiros e penalidade; controles e símbolos; todo o texto desenhável |
| `gdx.MenuPrincipalTest` | 6 | ordem e números; setas com volta nas pontas; atalhos de 1 a 5; ponto sobre cada opção; faixas contínuas cobrindo o texto; clique fora não escolhe |

```text
> .\gradlew.bat :core:compileJava :core:test :lwjgl3:compileJava --rerun-tasks
BUILD SUCCESSFUL in 10s
```

(137 testes. O `clean build` completo foi executado antes da revisão, com 110 testes; depois dela, a janela aberta travou o jar e o `clean` não pôde apagar a pasta, ver "Problemas encontrados".)

### Fontes copiados

Os 32 arquivos de `domain`, `application` e `infrastructure` em `core/src/main/java` são idênticos aos de `fase-2-gradle/src/main/java` (SHA-1 comparado arquivo a arquivo; nenhuma diferença). Entre os testes copiados, só `ArquiteturaTest.java` difere, alterado de propósito (seção 4, passo 3). Arquivos novos: os 17 do pacote `gdx`, o `LancadorDesktop` e os 10 arquivos de teste do `gdx`. A comparação foi refeita depois da sincronização com o ADR-006.

Busca por `com.badlogic` em `core/src/main/java` fora de `gdx/`: nenhum resultado. O mesmo é verificado automaticamente pelo `ArquiteturaTest`.

### Roteiro de validação

| # | Passo | Resultado |
| --- | --- | --- |
| 1 | `gradlew --version` | Gradle 8.7, JVM 17.0.12 |
| 2 | `gradlew clean build` | `BUILD SUCCESSFUL`, 110 testes (antes da revisão); 137 testes depois dela, com `:core:test` |
| 3 | `gradlew :lwjgl3:run`: janela abre; log mostra `create()`, `show()` e `resize()` do menu | Conferido (log da seção 2) |
| 4 | Menu: todas as opções; resetar limpa o ranking | Validado em 02/12/2026 na versão anterior (opções 1 a 4). **Revalidar** com a numeração nova (1 a 5), setas e mouse |
| 5 | Nova missão: digitar, apagar com Backspace, mudar dificuldade e mapa, Esc volta | Validado manualmente em 02/12/2026 |
| 6 | Partida: `W` sobe na tela; tecla sem função não gasta turno | Coberto por `GradeTelaTest` e `MapeadorTeclasTest`; validado manualmente em 02/12/2026 |
| 7 | Embarcar com e sem passageiro na célula | Regra coberta por `PartidaTest`; validado manualmente em 02/12/2026 |
| 8 | Entregar passageiros na plataforma; a bordo + entregues + na superfície = total | Regra coberta por `MissaoTest` e `PartidaTest`. **Revalidar** na janela (o indicador "Entregues" é novo) |
| 9 | Colidir com um perigo: −1 vida e −5 pontos | Regra coberta por `PartidaTest`. **Revalidar** na janela (antes da revisão a colisão não tirava pontos) |
| 10 | Vitória → ranking; derrota → menu | Validado manualmente em 02/12/2026 |
| 11 | Redimensionar e minimizar: proporção mantida; log com `resize()`, `pause()`, `resume()` | Validado manualmente em 02/12/2026 |
| 12 | Fechar: log com `pause()` antes de `dispose()` | Conferido (log da seção 2): `pause()` → `dispose()` → `hide()` e `dispose()` da tela; saída sem erro |
| 13 | `ranking.json` na pasta da fase após uma vitória | Validado manualmente em 02/12/2026 |
| 14 | Nenhum `com.badlogic` fora de `gdx` e `lwjgl3` | Conferido por busca e por `ArquiteturaTest` |
| 15 | Fases anteriores intactas | As Fases 1 e 2 mudaram de propósito na revisão (ADR-006), em commits próprios; a Fase 2 continua idêntica à Fase 1 e o `core` às duas, por hash |
| 16 | Pausa: `P` congela turnos e tempo; `P` retoma; Q na pausa volta ao menu; minimizar pausa | Tempo coberto por `RelogioPausavelTest`. **Validar** na janela |
| 17 | Como jogar: opção 2 abre a tela; Enter, Esc ou clique voltam | Conteúdo coberto por `GuiaDoJogoTest`. **Validar** na janela |
| 18 | Menu com setas e mouse: destaque acompanha o mouse, clique confirma | Geometria coberta por `MenuPrincipalTest`. **Validar** na janela, inclusive com a janela redimensionada |

Os passos 4 a 11 e 13 exigem jogar na janela. A equipe os executou em 02/12/2026, na versão anterior à revisão, e todos funcionaram como descrito (sem logs anexados). Os passos marcados com **Revalidar** e **Validar** dependem das mudanças da revisão e ainda precisam ser feitos na janela. Para repetir: rode `.\gradlew.bat :lwjgl3:run --console=plain "-Dmissaomarte.semente=1"`, siga a tabela e compare o log do terminal com o da seção 2. Com a semente 1, nível fácil e mapa 3, a sequência `d s c d d s s c a a w a a a w w w w w c a s c d d d s s` (a mesma da Fase 2) vence a partida sem colisões, com 56 pontos.

## 6. Limitações e próximos passos

1. **Visual com formas e letras.** Quadrados coloridos e a fonte padrão. Na Fase 4 eles dão lugar a sprites, e a troca fica concentrada em `AparenciaElemento`, que hoje devolve letra e cor.
2. **Sem som e sem animação.** A nave pula de célula em célula e as colisões não têm efeito. Na Fase 4, os eventos que `ResultadoTurno` já devolve (embarque, colisão, vitória, derrota) disparam sons e efeitos, e a interpolação da nave fica na tela, sem tocar nas regras.
3. **Fonte bitmap ampliada.** Títulos usam a `lsans-15` em escala 2 a 2,6 e ficam levemente borrados. A Fase 4 pode gerar fontes do tamanho certo (FreeType) ou usar uma fonte bitmap maior.
4. **Sem transparência.** O *blending* não está ligado, então as caixas são opacas. Na Fase 4, efeitos como o piscar da nave ao colidir vão exigir `Gdx.gl.glEnable(GL20.GL_BLEND)`.
5. **Mapa limitado a 21 x 21 na janela.** O domínio aceita até 101 x 101. Uma câmera com rolagem ou zoom permitiria mapas maiores.
6. **Telas sem testes automatizados.** As classes de decisão são testadas, mas as telas em si (desenho e navegação) dependem de OpenGL e só são validadas manualmente (seção 5).
7. **Mouse só no menu.** A partida é jogada pelo teclado. `MenuPrincipal.opcaoEm`, `GradeTela.posicaoEm` e `RecursosGraficos.paraMundo` já preparam os controles de toque da Fase 6.
8. **libGDX 1.12.1.** Há versões mais novas. Atualizar é uma linha no `build.gradle` da raiz, mas exige reexecutar o roteiro inteiro.
9. **Pausa congela o tempo, não o mundo.** Como o jogo é por turnos, nada se move sem tecla. Na Fase 4, com animações, a pausa também precisará congelar as interpolações.
