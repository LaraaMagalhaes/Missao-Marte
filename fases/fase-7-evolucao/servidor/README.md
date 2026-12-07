# Servidor da Fase 7 (idêntico ao da Fase 6)

A API da Fase 5 (contas, login com token, partidas, histórico e ranking global Top 10) pronta para publicação: `GET /api/saude`, porta por `PORT`, encerramento gracioso, `Dockerfile` e roteiro em [`DEPLOY.md`](DEPLOY.md). Spring Boot 3.5.16, Java 17, Gradle 8.7, H2 em arquivo. Decisões no [ADR-007](../../../docs/adr/ADR-007-servidor-e-token-opaco.md) e no [ADR-008](../../../docs/adr/ADR-008-android-toque-e-servidor-configuravel.md).

```powershell
.\gradlew.bat test                      # 27 testes de API, banco em memória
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
| `saude` | `GET /api/saude`, público: verificação de saúde (Fase 6) |

Controllers só recebem e respondem; as regras ficam nos serviços. Nenhuma entidade sai pela API.

O banco padrão fica em `./dados` (ignorado pelo git). Para outra pasta: `$env:MISSAOMARTE_DADOS = ".\outra-pasta"` (com `./` ou caminho absoluto).
