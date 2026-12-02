# Fase 3 — libGDX

O jogo da Fase 2 numa janela gráfica, com libGDX 1.12.1. As regras (`domain`, `application`) e o ranking em arquivo (`infrastructure`) são os mesmos arquivos da Fase 2, sem nenhuma alteração. Muda a interface: em vez do console, cinco telas desenhadas com formas e texto, um menu navegável por teclado e mouse, uma tela "Como jogar" e pausa durante a partida.

O registro completo (conceitos de libGDX, decisões, passo a passo, problemas encontrados, testes e limitações) está em [`docs/tutorial.md`](docs/tutorial.md).

## Requisitos

- JDK 17 a 21 (`java -version`). O Gradle 8.7 do wrapper não roda com JDK 22 ou mais novo.
- Placa de vídeo com OpenGL 2.0 ou superior (qualquer computador recente).
- Internet na primeira execução, para baixar o Gradle, o libGDX e o JUnit.

## Comandos

Na pasta `fases/fase-3-libgdx`:

```powershell
.\gradlew.bat --version                     # Gradle 8.7 e a JVM em uso
.\gradlew.bat clean build                   # compila os dois módulos e roda os testes (sem abrir janela)
.\gradlew.bat :core:test                    # só os testes
.\gradlew.bat :lwjgl3:run --console=plain   # abre a janela do jogo
```

Para repetir o mesmo cenário, passe uma semente (vale também `-Dmissaomarte.ranking=caminho`):

```powershell
.\gradlew.bat :lwjgl3:run --console=plain "-Dmissaomarte.semente=1"
```

O `ranking.json` é gravado nesta pasta (raiz da fase), não em `lwjgl3/`. No terminal aparece o log do ciclo de vida, com linhas como `[MissaoMarte] TelaMenu.show()`.

> Feche a janela do jogo antes de rodar `clean build`: com o jogo aberto, o Windows trava `core/build/libs/core-1.0.0.jar` e o `clean` falha.

## Como jogar

Resgate os passageiros com `C` e entregue-os na plataforma `L`, em (0,0): ao chegar lá, quem está a bordo desembarca sozinho e libera espaço. Vence quem entregar todos. Cada movimento custa 1 ponto; colisão com asteroide ou inimigo tira 1 vida e 5 pontos. A nave leva 4 passageiros no fácil, 3 no médio e 2 no difícil, então as dificuldades maiores exigem várias viagens. Regras completas: [ADR-006](../../docs/adr/ADR-006-entrega-na-base.md) e a própria tela "Como jogar".

## Controles

| Tela | Teclas e mouse |
| --- | --- |
| Menu | setas (ou `W`/`S`) escolhem, `Enter` ou `Espaço` confirmam; o mouse destaca e o clique confirma; atalhos `1` Iniciar, `2` Como jogar, `3` Ranking, `4` Resetar ranking (confirma com `S` ou cancela com `N`), `5` ou `Esc` Sair |
| Como jogar | `Enter`, `Esc` ou clique voltam ao menu |
| Nova missão | digitar o nome, `Backspace` apaga, setas `←` `→` dificuldade, setas `↑` `↓` tamanho do mapa, `Enter` decola, `Esc` volta |
| Partida | `W` `A` `S` `D` ou setas movem, `C` ou `Espaço` embarcam, `P` pausa, `Q` ou `Esc` abortam; tecla sem função não gasta turno |
| Pausa | `P`, `Enter` ou `Espaço` continuam; `Q` ou `Esc` abandonam a missão. Minimizar a janela também pausa |
| Fim da partida | `Enter`: ranking (vitória) ou menu (derrota) |
| Ranking | `Enter` ou `Esc` voltam ao menu |

## Estrutura

```text
fase-3-libgdx/
├── settings.gradle            inclui core e lwjgl3
├── build.gradle               versões (libGDX, JUnit) e configuração comum dos módulos
├── gradlew, gradlew.bat, gradle/wrapper/   wrapper 8.7
├── core/                      o jogo, sem saber em que plataforma roda
│   ├── build.gradle           java-library; gdx como api; JUnit 5
│   └── src/
│       ├── main/java/br/edu/unifor/missaomarte/
│       │   ├── domain/            idêntico à Fase 2
│       │   ├── application/       idêntico à Fase 2
│       │   ├── infrastructure/    idêntico à Fase 2
│       │   └── gdx/               jogo, telas e classes de apoio (único pacote que usa libGDX)
│       └── test/java/...          137 testes, nenhum abre janela
├── lwjgl3/                    só o lançador desktop
│   ├── build.gradle           application; backend LWJGL3 e nativos
│   └── src/main/java/br/edu/unifor/missaomarte/lwjgl3/LancadorDesktop.java
└── docs/tutorial.md
```

### Pacote `gdx`

| Classe | Papel |
| --- | --- |
| `MissaoMarteJogo` | `Game`: recebe as regras pelo construtor, cria e libera os recursos, troca e descarta telas |
| `RecursosGraficos` | câmera, `FitViewport` 800 x 600, `SpriteBatch`, `ShapeRenderer`, fonte; conversão mouse → mundo; um só `dispose()` |
| `TelaBase` | Template Method das telas: quadro, entrada, log do ciclo de vida, auxiliares de texto |
| `TelaMenu`, `TelaComoJogar`, `TelaNovaPartida`, `TelaPartida`, `TelaRanking` | as cinco telas |
| `MenuPrincipal` | opções, seleção por setas, atalhos e "qual opção está sob o mouse" (puro, testado) |
| `MapeadorTeclas` | tecla → `Comando` (puro, testado) |
| `GradeTela` | célula do mapa ↔ pixel, com o eixo y invertido (puro, testado) |
| `FormularioNovaPartida` | nome, dificuldade e tamanho do mapa da nova missão (puro, testado) |
| `RelogioPausavel` | `Clock` que para durante a pausa; a `Partida` não conta o tempo pausado (puro, testado) |
| `GuiaDoJogo` | conteúdo da tela "Como jogar", gerado das regras (puro, testado) |
| `TextosEventos` | evento do turno → texto do painel (puro, testado) |
| `AparenciaElemento` | tipo de elemento → letra e cor; legenda (puro, testado) |
| `ResultadoVitoria` | dados da vitória para a tela de ranking e a mensagem de recorde (puro, testado) |

## Testes

```powershell
.\gradlew.bat :core:test
```

137 testes JUnit 5, todos no `core`: 74 das regras, do ranking e da arquitetura (os da Fase 2 que não são de console, mais 2 do `ArquiteturaTest` ampliado) e 63 do pacote `gdx`. Nenhum cria janela nem usa OpenGL. Relatório: `core/build/reports/tests/test/index.html`.
