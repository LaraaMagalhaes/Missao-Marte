# Fase 3 — libGDX

O jogo da Fase 2 numa janela gráfica, com libGDX 1.12.1. As regras (`domain`, `application`) e o ranking em arquivo (`infrastructure`) são os mesmos arquivos da Fase 2, sem nenhuma alteração; muda só a interface, que deixa de ser o console e passa a ser um conjunto de telas desenhadas com formas e texto.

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

## Controles

| Tela | Teclas |
| --- | --- |
| Menu | `1` nova missão, `2` ranking, `3` limpar ranking (confirma com `S` ou cancela com `N`), `4` ou `Esc` sair |
| Nova missão | digitar o nome, `Backspace` apaga, setas `←` `→` dificuldade, setas `↑` `↓` tamanho do mapa, `Enter` decola, `Esc` volta |
| Partida | `W` `A` `S` `D` ou setas movem, `C` ou `Espaço` embarca, `Q` ou `Esc` aborta; tecla sem função não gasta turno |
| Fim da partida | `Enter`: ranking (vitória) ou menu (derrota) |
| Ranking | `Enter` ou `Esc` volta ao menu |

As regras são as da Fase 0 (ver [`docs/fase-0-comportamento.md`](../../docs/fase-0-comportamento.md)): resgatar todos os passageiros com `C` e voltar à plataforma `L` em (0,0); cada movimento custa 1 ponto; colisão tira 1 vida; Top 5 local.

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
│       │   └── gdx/               jogo, telas e conversões (único pacote que usa libGDX)
│       └── test/java/...          110 testes, nenhum abre janela
├── lwjgl3/                    só o lançador desktop
│   ├── build.gradle           application; backend LWJGL3 e nativos
│   └── src/main/java/br/edu/unifor/missaomarte/lwjgl3/LancadorDesktop.java
└── docs/tutorial.md
```

### Pacote `gdx`

| Classe | Papel |
| --- | --- |
| `MissaoMarteJogo` | `Game`: recebe as regras pelo construtor, cria e libera os recursos, troca de tela |
| `RecursosGraficos` | câmera, `FitViewport` 800 x 600, `SpriteBatch`, `ShapeRenderer`, fonte; um só `dispose()` |
| `TelaBase` | Template Method das telas: quadro, entrada, log do ciclo de vida, auxiliares de texto |
| `TelaMenu`, `TelaNovaPartida`, `TelaPartida`, `TelaRanking` | as quatro telas |
| `MapeadorTeclas` | tecla → `Comando` (puro, testado) |
| `GradeTela` | célula do mapa ↔ pixel, com o eixo y invertido (puro, testado) |
| `FormularioNovaPartida` | nome, dificuldade e tamanho do mapa da tela de nova missão (puro, testado) |
| `TextosEventos` | evento do turno → texto do painel (puro, testado) |
| `AparenciaElemento` | tipo de elemento → letra e cor; legenda (puro, testado) |
| `ResultadoVitoria` | dados da vitória para a tela de ranking e a mensagem de recorde (puro, testado) |

## Testes

```powershell
.\gradlew.bat :core:test
```

110 testes JUnit 5, todos no `core`: os 63 da Fase 2 que não são de console (regras, ranking, arquitetura) e 47 novos para o pacote `gdx`. Nenhum cria janela nem usa OpenGL. Relatório: `core/build/reports/tests/test/index.html`.
