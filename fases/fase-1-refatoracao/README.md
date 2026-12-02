# Fase 1 — Refatoração em camadas

O jogo de console reorganizado em `domain`, `application`, `console` e `infrastructure`. As regras são as da Fase 0, com os ajustes que o enunciado da Fase 1 exige: desembarque na plataforma, vitória por entrega, capacidade por dificuldade e colisão com perda de pontos ([ADR-006](../../docs/adr/ADR-006-entrega-na-base.md)). A compilação ainda é manual, com `javac`; o Gradle entra na Fase 2.

O registro completo da refatoração (problemas, passo a passo, SOLID, GRASP, padrões, diagramas, limitações e o roteiro executado) está em [`docs/tutorial.md`](docs/tutorial.md).

## Executar

Requer JDK 17 ou mais novo no `PATH`.

```powershell
.\build.ps1          # compila em out\
.\build.ps1 -Run     # compila e joga
```

No Linux ou macOS: `./build.sh` e `./build.sh --run`.

Se o PowerShell bloquear o script, libere só para a sessão atual: `Set-ExecutionPolicy -Scope Process Bypass`.

O `ranking.json` é criado nesta pasta. Para repetir o mesmo cenário, passe uma semente:

```powershell
java "-Dmissaomarte.semente=42" -cp out br.edu.unifor.missaomarte.Main
```

## Estrutura

```text
src/br/edu/unifor/missaomarte/
├── Main.java                      monta as dependências e inicia o console
├── domain/                        regras e entidades (Java puro)
│   ├── Missao, Nave, Mapa, Posicao, Direcao, Dificuldade
│   ├── ElementoMapa, TipoElemento, PlataformaPouso
│   ├── Passageiro, Professor, Engenheiro, Astronauta
│   └── Perigo, Asteroide, Inimigo, EstrategiaMovimento, MovimentoAleatorio
├── application/                   casos de uso
│   ├── Partida, Comando, ResultadoTurno, EventoPartida, TipoEvento
│   ├── EstadoPartida, ResumoPartida, MissaoFactory
│   └── ranking/ ServicoRanking, RepositorioRanking, RegistroRanking, RankingIndisponivelException
├── infrastructure/ranking/        RepositorioRankingJson, JsonRanking
└── console/                       JogoConsole, Terminal, InterpretadorComandos,
                                   RenderizadorMapa, SimbolosConsole, NarradorEventos
```

## Roteiro de validação manual

| Passo | Esperado |
| --- | --- |
| Menu: opções 2, 9 e 4 | Ranking vazio, "Opção inválida", saída |
| Partida em cada dificuldade | Pontos iniciais 30/20/45, quantidades 4-1-1, 5-2-2, 5-3-3 e capacidade 4/3/2 |
| `c` fora e sobre um passageiro | "Nenhum passageiro nesta posição." / "+N pontos" |
| Andar contra a borda | A nave não sai, mas perde 1 ponto |
| Colidir com asteroide | −1 vida e −5 pontos |
| Nave cheia | Aviso para levar os passageiros à plataforma |
| Voltar a (0,0) com passageiros | Desembarque; "Entregues" aumenta e a nave fica vazia |
| Todos entregues | Vitória, estatísticas e entrada no Top 5 |
| Linha de status | A bordo + Entregues + Restantes = total |
| Ranking e reset | Lista atualizada; reset pede confirmação |
| `q` e Ctrl+Z/Ctrl+D na partida | Missão abortada sem gravar ranking |
| Tamanho 1 no difícil | Aviso e mapa ampliado para 2 |

Arquitetura, princípios e decisões: [`docs/arquitetura.md`](../../docs/arquitetura.md) e [`docs/adr/`](../../docs/adr).
