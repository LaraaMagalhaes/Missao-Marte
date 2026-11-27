# Fase 1 — Refatoração em camadas

O jogo de console reorganizado em `domain`, `application`, `console` e `infrastructure`, com as mesmas regras da Fase 0. A compilação ainda é manual, com `javac`; o Gradle entra na Fase 2.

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
| Partida em cada dificuldade | Pontos iniciais 30/20/45 e quantidades 4-1-1, 5-2-2, 5-3-3 |
| `c` fora e sobre um passageiro | "Nenhum passageiro nesta posição." / "+N pontos" |
| Andar contra a borda | A nave não sai, mas perde 1 ponto |
| Colidir com asteroide | −1 vida, pontos inalterados |
| Embarcar todos fora de (0,0) | Aviso para voltar à plataforma |
| Voltar a (0,0) com todos | Vitória, estatísticas e entrada no Top 5 |
| Ranking e reset | Lista atualizada; reset pede confirmação |
| `q` e Ctrl+Z/Ctrl+D na partida | Missão abortada sem gravar ranking |
| Tamanho 1 no difícil | Aviso e mapa ampliado para 2 |

Arquitetura, princípios e decisões: [`docs/arquitetura.md`](../../docs/arquitetura.md) e [`docs/adr/`](../../docs/adr).
