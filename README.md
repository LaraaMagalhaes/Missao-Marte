# Missão Marte Unifor

Evolução do jogo Missão Marte, de uma aplicação Java de console até um jogo gráfico multiplataforma com servidor de ranking. Projeto Integrador de Arquitetura de Sistemas (T200), Unifor, 2026.

Cada fase fica na própria pasta e nunca é alterada depois de concluída: a fase seguinte começa como cópia da anterior.

## Estado das fases

| Fase | Pasta | Conteúdo | Situação |
| --- | --- | --- | --- |
| 0 — Console original | [`fases/fase-0-console`](fases/fase-0-console) | Código original da disciplina, sem alteração e com crédito; scripts de build | Documentada |
| 1 — Refatoração | [`fases/fase-1-refatoracao`](fases/fase-1-refatoracao) | Camadas `domain`, `application`, `console`, `infrastructure`; entrega na plataforma ([ADR-006](docs/adr/ADR-006-entrega-na-base.md)); build com `javac`; [tutorial com roteiro executado](fases/fase-1-refatoracao/docs/tutorial.md) | Pronta para revisão |
| 2 — Gradle | [`fases/fase-2-gradle`](fases/fase-2-gradle) | Mesmo código da Fase 1 com Gradle Wrapper 8.7, 85 testes JUnit 5 e [tutorial da migração](fases/fase-2-gradle/docs/tutorial.md) | Pronta para revisão |
| 3 — libGDX | [`fases/fase-3-libgdx`](fases/fase-3-libgdx) | Janela libGDX com módulos `core` e `lwjgl3`, cinco telas, menu por setas e mouse, pausa, "Como jogar", 137 testes e [tutorial](fases/fase-3-libgdx/docs/tutorial.md) | Em revisão (revalidar na janela após a revisão de 02/12) |
| 4 — Interface gráfica | [`fases/fase-4-interface-grafica`](fases/fase-4-interface-grafica) | Sprites da equipe, animações, efeitos, sons, HUD, interface toda clicável, 173 testes, [tutorial](fases/fase-4-interface-grafica/docs/tutorial.md) e [capturas](fases/fase-4-interface-grafica/docs/evidencias) | Em revisão |
| 5 — Servidor e ranking | [`fases/fase-5-servidor-ranking`](fases/fase-5-servidor-ranking) | `servidor/` Spring Boot 3.5 (contas, token opaco, partidas, Top 10 global, 26 testes de API) e `cliente/` libGDX com modos convidado e conectado (206 testes), [tutorial](fases/fase-5-servidor-ranking/docs/tutorial.md), [ADR-007](docs/adr/ADR-007-servidor-e-token-opaco.md) e [capturas](fases/fase-5-servidor-ranking/docs/evidencias) | Em revisão (falta o teste manual na janela) |
| 6 — Android | `fases/fase-6-android` | Módulo Android, toque, servidor configurável | A fazer |
| 7 — Evolução livre | `fases/fase-7-evolucao` | Melhoria própria com testes | A fazer |

## Requisitos

- JDK 17 (`java -version` deve mostrar 17). O Gradle 8.7 do wrapper roda com JDK 17 a 21.
- Git.
- Não é preciso instalar o Gradle: o wrapper (`gradlew`) baixa a versão certa na primeira execução.
- Não é preciso instalar banco de dados: o servidor da Fase 5 usa H2 em arquivo (pasta `dados/`, ignorada pelo git).

## Como executar

Fase 5 (versão atual: jogo e servidor), em dois terminais.

Terminal 1, a partir de `fases/fase-5-servidor-ranking/servidor`:

```powershell
.\gradlew.bat bootRun --console=plain   # API em http://localhost:8080
```

Terminal 2, a partir de `fases/fase-5-servidor-ranking/cliente`:

```powershell
.\gradlew.bat clean build                   # compila e roda os testes
.\gradlew.bat :lwjgl3:run --console=plain   # abre a janela do jogo
```

Sem o servidor, o jogo funciona em modo convidado, como na Fase 4. Detalhes no [README da Fase 5](fases/fase-5-servidor-ranking/README.md).

Fase 3 e 4 (janela gráfica, sem servidor), a partir da pasta da fase:

```powershell
.\gradlew.bat clean build                   # compila os módulos e roda os testes
.\gradlew.bat :lwjgl3:run --console=plain   # abre a janela do jogo
```

Fase 2 (console), a partir de `fases/fase-2-gradle`:

```powershell
.\gradlew.bat clean build          # compila e roda os testes
.\gradlew.bat run --console=plain  # joga no terminal
```

No Linux ou macOS, use `./gradlew` no lugar de `.\gradlew.bat`. Os detalhes de cada fase estão no README da pasta correspondente.

> Acentos no terminal do Windows: rode `chcp 65001` antes de iniciar o jogo para o console usar UTF-8.

## Documentação

| Documento | Para que serve |
| --- | --- |
| [`docs/fase-0-comportamento.md`](docs/fase-0-comportamento.md) | Regras da versão-base; é a referência dos testes de regressão |
| [`docs/arquitetura.md`](docs/arquitetura.md) | Antes e depois, camadas, SOLID, GRASP, padrões e pontos de extensão |
| [`docs/adr/`](docs/adr) | Decisões de arquitetura, uma por arquivo |
| [`docs/gestao.md`](docs/gestao.md) | GitHub Project, issues, fluxo de trabalho e convenções |

## Equipe

| Integrante | GitHub | Responsabilidades principais |
| --- | --- | --- |
| | | |

## Créditos

A versão-base do jogo e os enunciados são do repositório da disciplina, [marcelobezerra-dotcom/T200-ProjArqSist](https://github.com/marcelobezerra-dotcom/T200-ProjArqSist/tree/main/missaoMarteUnifor/projetoExtensaoFinal). O código deste repositório foi escrito pela equipe; o projeto do professor foi usado somente como referência de estudo.
