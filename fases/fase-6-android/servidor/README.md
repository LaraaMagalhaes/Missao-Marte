# Servidor da Fase 5

API REST do Missão Marte: contas, login com token, partidas, histórico e ranking global Top 10. Spring Boot 3.5.16, Java 17, Gradle 8.7, H2 em arquivo. Rotas, opções e limitações no [README da fase](../README.md); decisões no [ADR-007](../../../docs/adr/ADR-007-servidor-e-token-opaco.md).

```powershell
.\gradlew.bat test                      # 26 testes de API, banco em memória
.\gradlew.bat bootRun --console=plain   # http://localhost:8080 (Swagger em /swagger-ui.html)
```

| Pacote | Conteúdo |
| --- | --- |
| `usuario` | `Usuario` (entidade), `UsuarioRepository`, `ServicoUsuario` (cadastro com BCrypt), `UsuarioController`, DTOs, `LimiteBcrypt` |
| `auth` | `TokenAcesso` (hash do token e validade), `GeradorDeToken`, `ServicoAutenticacao` (login, validação, logout), `InterceptadorDeToken`, `AuthController` |
| `partida` | `Partida`, `Dificuldade` e `Resultado` (cópias próprias), `ServicoPartida`, `PartidaController` |
| `ranking` | `RankingRepository` (consulta da melhor vitória por jogador), `ServicoRanking`, `RankingController` |
| `erro` | `TratadorDeErros` (`ProblemDetail` para tudo), `ErroDeAutenticacao` |
| `config` | BCrypt e relógio, registro do interceptor, descrição OpenAPI |

Controllers só recebem e respondem; as regras ficam nos serviços. Nenhuma entidade sai pela API.

O banco padrão fica em `./dados` (ignorado pelo git). Para outra pasta: `$env:MISSAOMARTE_DADOS = ".\outra-pasta"` (com `./` ou caminho absoluto).
