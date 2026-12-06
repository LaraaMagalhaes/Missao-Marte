# Arquitetura

## Antes: Fase 0

Todo o fluxo fica em métodos estáticos de `Main` (569 linhas): leitura do teclado, desenho do mapa, regras de turno, criação do cenário e leitura/gravação do `ranking.json`. As classes de modelo existem, mas `Main` decide quase tudo por elas.

```mermaid
flowchart LR
    Teclado([Scanner]) --> Main
    Main --> Tela([System.out])
    Main --> Arquivo[(ranking.json)]
    Main --> Missao
    Main --> Nave
    Main --> Passageiro
    Main --> Asteroide
    Main --> Inimigo
    Missao --> Nave
```

| Responsabilidade | Onde estava | Onde ficou |
| --- | --- | --- |
| Ler teclado e menu | `Main.main`, `Main.lerLinha` | `console.JogoConsole`, `console.Terminal` |
| Traduzir `w/a/s/d/c/q` | `Main.jogarPartida` (`char cmd`) | `console.InterpretadorComandos` → `application.Comando` |
| Regras do turno | `Main.jogarPartida` | `application.Partida.executar` |
| Pontuação inicial e quantidades | `Main.definirPontuacaoInicial`, `Main.criarNovaMissao` (`switch`/`if`) | `domain.Dificuldade` (uma tabela) |
| Criação do cenário | `Main.criarNovaMissao`, `Main.posicaoOcupada` | `application.MissaoFactory` |
| Validação do cenário | não existia | construtor de `domain.Missao` |
| Movimento do inimigo | `Inimigo.mover(Random, ...)` | `domain.EstrategiaMovimento` / `MovimentoAleatorio` |
| Desenho do mapa e legenda | `Main.desenharMapa` (`instanceof`) | `console.RenderizadorMapa`, `console.SimbolosConsole` |
| Mensagens de turno | `printf` no meio das regras | `application.EventoPartida` + `console.NarradorEventos` |
| Regras do ranking (Top 5) | `Main.isTopScore` e `stream` em `jogarPartida` | `application.ranking.ServicoRanking` |
| JSON do ranking | `Main.loadRanking`, `saveRanking`, `parseRankingJson` | `infrastructure.ranking.RepositorioRankingJson`, `JsonRanking` |
| Montagem das dependências | misturada ao fluxo | `Main` (composition root) |

## Depois: Fases 1 e 2

```mermaid
flowchart TB
    subgraph console["console (entrada e saída de texto)"]
        JogoConsole --> Terminal
        JogoConsole --> InterpretadorComandos
        JogoConsole --> RenderizadorMapa
        JogoConsole --> NarradorEventos
    end
    subgraph application["application (casos de uso)"]
        Partida
        MissaoFactory
        ServicoRanking
        RepositorioRanking{{"RepositorioRanking (interface)"}}
        ServicoRanking --> RepositorioRanking
    end
    subgraph domain["domain (regras, Java puro)"]
        Missao
        Nave
        Passageiro
        Perigo
        Dificuldade
    end
    subgraph infrastructure["infrastructure (detalhes técnicos)"]
        RepositorioRankingJson
    end
    Main --> JogoConsole
    Main --> RepositorioRankingJson
    console --> application
    console --> domain
    application --> domain
    RepositorioRankingJson -. implementa .-> RepositorioRanking
```

### Regra de dependência

| Camada | Pode importar | Não pode importar |
| --- | --- | --- |
| `domain` | `java.*` | qualquer outra camada, libGDX, Spring |
| `application` | `java.*`, `domain` | `console`, `infrastructure`, libGDX, Spring |
| `infrastructure` | `java.*`, `domain`, `application` | `console` |
| `console` | `java.*`, `domain`, `application` | `infrastructure` |
| `Main` | tudo | — |

A regra é verificada por `ArquiteturaTest`, que lê os `import` do código-fonte e falha se `domain` ou `application` dependerem de algo proibido, ou se alguma camada fora do `console` usar `System.out`, `System.in` ou `Scanner`.

### Domínio

```mermaid
classDiagram
    class ElementoMapa {
        <<interface>>
        +posicao() Posicao
        +tipo() TipoElemento
    }
    class Perigo {
        <<interface>>
        +atinge(Posicao) boolean
    }
    class EstrategiaMovimento {
        <<interface>>
        +proximaPosicao(Posicao, Mapa) Posicao
    }
    class Passageiro {
        <<abstract>>
        +nome() String
        +pontuacao() int
    }
    ElementoMapa <|-- Perigo
    ElementoMapa <|.. Passageiro
    ElementoMapa <|.. Nave
    ElementoMapa <|.. PlataformaPouso
    Passageiro <|-- Professor
    Passageiro <|-- Engenheiro
    Passageiro <|-- Astronauta
    Perigo <|.. Asteroide
    Perigo <|.. Inimigo
    Inimigo --> EstrategiaMovimento
    EstrategiaMovimento <|.. MovimentoAleatorio
    Missao --> Mapa
    Missao --> Nave
    Missao --> PlataformaPouso
    Missao --> "*" Passageiro
    Missao --> "*" Asteroide
    Missao --> "*" Inimigo
    Nave --> "*" Passageiro : a bordo
```

`Missao` guarda cada passageiro em exatamente um lugar (superfície, a bordo ou entregue), o que garante que os indicadores fecham com o total (ADR-006). `Posicao`, `Mapa`, `Asteroide` e `PlataformaPouso` são `record` (imutáveis). `Dificuldade`, `Direcao` e `TipoElemento` são `enum`.

### Um turno

```mermaid
sequenceDiagram
    participant J as JogoConsole
    participant I as InterpretadorComandos
    participant P as Partida
    participant M as Missao
    participant N as NarradorEventos
    J->>I: interpretar("d")
    I-->>J: Comando.DIREITA
    J->>P: executar(DIREITA)
    P->>M: nave().mover(DIREITA, mapa)
    P->>M: desembarcarNaPlataforma()
    P->>M: moverInimigos()
    P->>M: naveAtingidaPorPerigo()
    P->>M: todosEntregues() / todosEmbarcados()
    P-->>J: ResultadoTurno(eventos, estado)
    J->>N: mensagem(evento)
    N-->>J: texto
```

## Fase 3: interface libGDX

O `console` dá lugar ao pacote `gdx`, e o projeto vira dois módulos Gradle: `core` (todas as camadas mais o `gdx`) e `lwjgl3` (só o lançador desktop). `domain`, `application` e `infrastructure` são os mesmos arquivos da Fase 2. Decisões em [ADR-005](adr/ADR-005-libgdx-multimodulo.md) e detalhes em [`fases/fase-3-libgdx/docs/tutorial.md`](../fases/fase-3-libgdx/docs/tutorial.md).

```mermaid
flowchart TB
    subgraph lwjgl3["módulo lwjgl3"]
        LancadorDesktop
    end
    subgraph core["módulo core"]
        subgraph gdx["gdx (libGDX)"]
            MissaoMarteJogo
            Telas["TelaMenu, TelaComoJogar, TelaNovaPartida,<br/>TelaPartida, TelaRanking"]
            Puras["MenuPrincipal, MapeadorTeclas, GradeTela,<br/>FormularioNovaPartida, RelogioPausavel, GuiaDoJogo,<br/>TextosEventos, AparenciaElemento, ResultadoVitoria"]
            MissaoMarteJogo --> Telas
            Telas --> Puras
        end
        application
        domain
        infrastructure
    end
    LancadorDesktop --> MissaoMarteJogo
    LancadorDesktop --> infrastructure
    gdx --> application
    gdx --> domain
    application --> domain
    infrastructure -. implementa porta de .-> application
```

| Camada | Pode importar | Não pode importar |
| --- | --- | --- |
| `domain` | `java.*` | qualquer outra camada, libGDX |
| `application` | `java.*`, `domain` | `gdx`, `infrastructure`, libGDX |
| `infrastructure` | `java.*`, `domain`, `application` | `gdx`, libGDX |
| `gdx` | `java.*`, `domain`, `application`, libGDX | `infrastructure` |
| `lwjgl3.LancadorDesktop` | tudo | — |

Um turno na janela segue o mesmo caminho do console, trocando só as pontas:

```mermaid
sequenceDiagram
    participant T as TelaPartida
    participant K as MapeadorTeclas
    participant P as Partida
    participant X as TextosEventos
    T->>K: comandoPara(Keys.D)
    K-->>T: Optional(DIREITA)
    T->>P: executar(DIREITA)
    P-->>T: ResultadoTurno(eventos, estado)
    T->>X: texto(evento)
    X-->>T: frase do painel
    Note over T: render() redesenha o estado a cada quadro,<br/>mas só keyDown muda o estado
```

## Fase 5: servidor e ranking global

Dois programas independentes, cada um com o seu build Gradle. O servidor (Spring Boot) não conhece nenhuma classe do jogo; o cliente fala com ele por HTTP através de uma porta da aplicação. Decisões em [ADR-007](adr/ADR-007-servidor-e-token-opaco.md); detalhes em [`fases/fase-5-servidor-ranking/docs/tutorial.md`](../fases/fase-5-servidor-ranking/docs/tutorial.md).

```mermaid
flowchart LR
    subgraph cliente["cliente (libGDX)"]
        Telas["gdx: TelaConta, TelaRankingGlobal,<br/>TelaHistorico, TelaPartida"] --> Conta["application.servidor.ContaDoJogador"]
        Conta --> Porta{{"ServidorRanking (porta)"}}
        ServidorHttp["gdx.rede.ServidorHttp<br/>Gdx.net + postRunnable"] -. implementa .-> Porta
    end
    ServidorHttp -- "JSON, Authorization: Bearer" --> Interceptador
    subgraph servidor["servidor (Spring Boot)"]
        Interceptador["auth.InterceptadorDeToken"] --> Controllers["controllers"]
        Controllers --> Servicos["serviços: regras"]
        Servicos --> Repositorios["repositórios JPA"]
    end
    Repositorios --> H2[(H2 em arquivo)]
```

| Camada no cliente | Pode importar | Novidade da Fase 5 |
| --- | --- | --- |
| `application.servidor` | `java.*`, `domain`, `application` | porta, conta e tipos de dados; sem `java.net` (o `ArquiteturaTest` confere) |
| `gdx.rede` | o mesmo do `gdx` | adaptador HTTP e conversão de JSON com o libGDX |

| Pacote no servidor | Responsabilidade |
| --- | --- |
| `usuario` | cadastro, nome único, hash BCrypt |
| `auth` | login, token opaco (hash no banco, 2 h), interceptor, logout |
| `partida` | registro e histórico do dono do token |
| `ranking` | melhor vitória por jogador, Top 10 |
| `erro` | `ProblemDetail` para todas as respostas de erro |

Um fim de partida de quem está conectado:

```mermaid
sequenceDiagram
    participant T as TelaPartida
    participant C as ContaDoJogador
    participant H as ServidorHttp
    participant S as Servidor
    T->>C: destino(resumo)
    C-->>T: SERVIDOR
    T->>C: enviarPartida(resumo, resposta)
    C->>H: enviarPartida(sessao, partida, resposta)
    H->>S: POST /api/partidas (thread de rede)
    Note over T: a tela continua desenhando:<br/>"Enviando resultado..."
    S-->>H: 201
    H->>T: Gdx.app.postRunnable → resposta.sucesso()
    Note over T: "Resultado enviado ao servidor."
```

## Fase 6: Android e servidor configurável

O mesmo `core` passa a ter dois lançadores, e o cliente ganha os módulos `android` (só com Android SDK) e `tools`. Decisões em [ADR-008](adr/ADR-008-android-toque-e-servidor-configuravel.md); detalhes em [`fases/fase-6-android/docs/tutorial.md`](../fases/fase-6-android/docs/tutorial.md).

```mermaid
flowchart TB
    LancadorDesktop["lwjgl3: LancadorDesktop<br/>ModoDeEntrada.desktop() ou toqueNoDesktop()"] --> Jogo
    AndroidLauncher["android: AndroidLauncher<br/>ModoDeEntrada.celular(), BuildConfig.SERVIDOR_PADRAO"] --> Jogo
    subgraph core
        Jogo["gdx.MissaoMarteJogo"] --> Telas["telas: TelaPartida + gdx.toque,<br/>TelaServidor, TelaConta..."]
        Telas --> Troca["application.servidor.TrocaDeServidor"]
        Troca --> Escolhido["ServidorEscolhido<br/>(salvo > padrão > localhost)"]
        Troca --> Conta["ContaDoJogador"]
        Escolhido --> Prefs{{"PreferenciasDeTexto"}}
        PreferenciasLibgdx -. implementa .-> Prefs
        ServidorHttp["gdx.rede.ServidorHttp"] -. "lê o endereço a cada chamada" .-> Escolhido
    end
```

| Camada | Pode importar | Novidade |
| --- | --- | --- |
| `domain`, `application`, `infrastructure`, `gdx` | o mesmo de antes | nenhuma importa `android.*` (`ArquiteturaTest`) |
| `android` | tudo | só o `AndroidLauncher`: a plataforma escolhe as implementações |
| `tools` | Java | gerador de ícone e verificador de APIs do APK, fora do jogo |

O que muda por plataforma fica no lançador (pasta do ranking local, servidor padrão, modo de entrada); o que muda por tela fica em classes puras testadas (`LayoutDeToque`, `RepeticaoDeToque`, `TeclasEquivalentes`, `FormularioServidor`).

## SOLID

| Princípio | Onde | Como | Limite |
| --- | --- | --- | --- |
| SRP | `Partida`, `RenderizadorMapa`, `ServicoRanking`, `RepositorioRankingJson` | Cada uma muda por um motivo: regra de turno, aparência no console, regra do Top 5, formato do arquivo | `JogoConsole` ainda concentra menu, prompts e fluxo da partida no console |
| OCP | `EstrategiaMovimento`, `Passageiro`, `RepositorioRanking` | Novo inimigo, novo passageiro ou nova persistência entram como nova classe | Novo tipo de passageiro exige um valor em `TipoElemento` e um símbolo em `SimbolosConsole` (decisão consciente, ver ADR-003) |
| LSP | `Professor`, `Engenheiro`, `Astronauta`; implementações de `EstrategiaMovimento` | A regra usa `Passageiro.pontuacao()` sem verificar a classe; `Inimigo.mover` recusa estratégia que devolve posição fora do mapa, protegendo o contrato | — |
| ISP | `ElementoMapa`, `Perigo`, `EstrategiaMovimento`, `RepositorioRanking` | Interfaces pequenas; quem só precisa desenhar usa `posicao()` e `tipo()` | `RepositorioRanking` tem `limpar()`, que o fluxo de partida não usa |
| DIP | `ServicoRanking` → `RepositorioRanking`; `Partida` → `Clock`; `MissaoFactory` → `Random` | A regra recebe abstrações pelo construtor; `Main` escolhe as implementações | `MissaoFactory` cria `MovimentoAleatorio` diretamente |

## GRASP

| Padrão | Classe e método | Por quê |
| --- | --- | --- |
| Controller | `Partida.executar(Comando)` | Primeiro objeto fora da interface a receber a ação do jogador; o mesmo é usado pelo console (Fase 2) e pela `TelaPartida` (Fase 3) |
| Information Expert | `Missao.naveAtingidaPorPerigo()`, `Nave.mover()`, `Mapa.contem()` | Cada pergunta é respondida por quem tem os dados |
| Creator | `MissaoFactory.criar()` | Tem os dados de inicialização (dificuldade, mapa, sorteio) para criar nave, passageiros e perigos |
| Polymorphism | `Passageiro.pontuacao()`, `EstrategiaMovimento.proximaPosicao()` | Substitui `instanceof` e `switch` por tipo |
| Pure Fabrication | `ServicoRanking`, `RenderizadorMapa`, `InterpretadorComandos` | Classes sem correspondente no "mundo do jogo", criadas para manter coesão |
| Indirection / Protected Variations | `RepositorioRanking`, `EventoPartida` | Isolam a regra de onde o ranking é guardado e de como o resultado é mostrado |
| Low Coupling / High Cohesion | Regra de dependência entre camadas | `domain` não conhece nada além de Java |

## Padrões de projeto

| Padrão | Classes | Problema resolvido |
| --- | --- | --- |
| Strategy (GoF) | `EstrategiaMovimento`, `MovimentoAleatorio`, `Inimigo` | O movimento do inimigo varia sem alterar `Inimigo` ou `Missao`; base da Fase 7 |
| Repository / Ports and Adapters | `RepositorioRanking` / `RepositorioRankingJson`; `ServidorRanking` / `ServidorHttp` (Fase 5) | A regra não conhece arquivo nem HTTP; os testes usam adaptadores em memória |
| Fábrica simples | `MissaoFactory` | Concentra a criação do cenário. Não é o Factory Method do GoF: não há subclasses decidindo o produto |
| Value Object | `Posicao`, `Mapa`, `RegistroRanking`, `ResumoPartida` | Valores imutáveis comparados por conteúdo |
| Injeção de dependência pelo construtor | `Main` | Um só lugar escolhe implementações concretas; testes injetam falsos (`RepositorioRankingEmMemoria`, `RelogioAjustavel`, `Random` com semente) |

`Dificuldade` reúne os parâmetros em constantes de `enum`. É uma tabela de configuração, não um Strategy: não há comportamento trocável.

## Pontos de extensão para as próximas fases

| Fase | O que reaproveita | O que entra |
| --- | --- | --- |
| 3 — libGDX (feita) | `domain`, `application` e `infrastructure` inteiros, copiados para `core` | Telas que traduzem tecla → `Comando` (`MapeadorTeclas`) e desenham a partir de `ElementoMapa.tipo()` (`AparenciaElemento`) |
| 4 — Interface gráfica | `ResultadoTurno.eventos()` | Sons e efeitos disparados por `TipoEvento`, sem duplicar regra na tela |
| 5 — Servidor (feita) | `ResumoPartida` (vira `PartidaParaEnvio`), `RepositorioRanking` e `ServicoRanking` (ranking local do convidado, sem mudança) | Porta `ServidorRanking` e `ContaDoJogador` em `application.servidor`, adaptador `ServidorHttp` no `gdx.rede`, projeto Spring Boot separado |
| 6 — Android (feita) | `Comando`, `Botao`/`PainelDeBotoes`, `CliqueNaGrade`, porta `ServidorRanking` | Lançador Android; `ControleDeToque` → `Comando` em classes puras; `ServidorEscolhido` e `PreferenciasDeTexto` para o endereço do servidor |
| 7 — Evolução | `EstrategiaMovimento` | Nova estratégia de inimigo (ex.: patrulheiro) e testes de regressão com semente fixa |

## Limitações conhecidas

1. `Partida.missao()` devolve a `Missao` real: o renderizador só lê, mas tecnicamente poderia chamar `nave().mover()`. Uma interface somente de leitura resolveria, ao custo de mais tipos.
2. `MissaoFactory` decide que todo inimigo usa `MovimentoAleatorio`. Na Fase 7, a escolha da estratégia por dificuldade deve sair para um parâmetro ou tabela.
3. `EventoPartida` usa um único `record` com campos opcionais (`passageiro`, `valor`). É simples de consumir com `switch`, mas o campo nulo exige atenção.
4. O leitor JSON é próprio, para manter o jogo sem dependências. Na Fase 3 ele foi mantido no `core`, em `infrastructure`: usar a classe `Json` do libGDX levaria o libGDX para fora do pacote `gdx` (ADR-005).
5. O sorteio de posições livres repete até achar uma célula vaga. Funciona porque `MissaoFactory.comporta()` garante espaço, mas fica lento se o mapa estiver quase cheio.
