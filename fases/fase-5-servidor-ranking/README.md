# Fase 5 — Servidor e ranking global

O jogo da Fase 4 ganha contas e um ranking compartilhado. Um servidor Spring Boot separado guarda as contas, as partidas e o Top 10 global; o cliente libGDX fala com ele por uma API REST sem travar a tela.

- **Convidado** (sem entrar): igual à Fase 4. Nome digitado, Top 5 local em `ranking.json`.
- **Conectado**: o piloto é o nome da conta; vitórias e derrotas vão para o servidor; o menu mostra ranking global e histórico.

As regras do jogo não mudaram: `domain`, `application` e `infrastructure` da Fase 4 são idênticos por hash (32 arquivos); entraram só arquivos novos em `application/servidor`. Decisões em [ADR-007](../../docs/adr/ADR-007-servidor-e-token-opaco.md); registro completo em [`docs/tutorial.md`](docs/tutorial.md).

![Ranking global](docs/evidencias/18-ranking-global.png)

## Estrutura

```text
fase-5-servidor-ranking/
  servidor/   API REST, Spring Boot 3.5.16, Gradle 8.7, H2 em arquivo
    src/main/java/.../servidor/
      usuario/  auth/  partida/  ranking/  erro/  config/
    requests.http            chamadas de exemplo
  cliente/    o jogo da Fase 4 (core + lwjgl3, libGDX 1.12.1, Gradle 8.7)
    core/.../application/servidor/   porta ServidorRanking, ContaDoJogador, Sessao...
    core/.../gdx/rede/               ServidorHttp (Gdx.net) e JsonDoServidor
    core/.../gdx/                    TelaConta, TelaRankingGlobal, TelaHistorico...
  docs/       tutorial.md e evidencias/ (capturas e chamadas à API)
```

São dois builds Gradle independentes, cada um com o seu wrapper: o servidor não conhece nenhuma classe do jogo e pode ser publicado sozinho.

## Requisitos

JDK 17 a 21 (`java -version`) e placa com OpenGL 2.0 para o cliente. Não é preciso instalar Gradle nem banco de dados.

## Como executar (dois terminais)

**Terminal 1, servidor** (porta 8080, só a própria máquina acessa):

```powershell
cd fases\fase-5-servidor-ranking\servidor
.\gradlew.bat test                      # 26 testes de API (MockMvc, banco em memória)
.\gradlew.bat bootRun --console=plain   # sobe a API em http://localhost:8080
```

**Terminal 2, cliente:**

```powershell
cd fases\fase-5-servidor-ranking\cliente
.\gradlew.bat clean build                   # 206 testes, sem janela e sem rede
.\gradlew.bat :lwjgl3:run --console=plain   # joga
```

Com o servidor desligado o jogo abre normalmente em modo convidado.

### Opções

| Onde | Opção | Efeito |
| --- | --- | --- |
| Cliente | `-Dmissaomarte.servidor=http://localhost:8080` | Endereço do servidor (padrão: esse) |
| Cliente | `-Dmissaomarte.semente=42` | Cenário reproduzível (só a primeira partida da execução) |
| Cliente | `-Dmissaomarte.ranking=caminho\ranking.json` | Arquivo do ranking local |
| Servidor | variável `MISSAOMARTE_DADOS` | Pasta do banco H2. Padrão `./dados`. Use caminho absoluto ou começando com `./` (a H2 recusa `dados` sem o `./`) |
| Servidor | variável `MISSAOMARTE_PORTA` | Porta (padrão 8080) |
| Servidor | variável `MISSAOMARTE_ENDERECO` | Interface de rede (padrão `127.0.0.1`). `0.0.0.0` expõe na rede, sem HTTPS |

Exemplo: `.\gradlew.bat :lwjgl3:run "-Dmissaomarte.servidor=http://localhost:8080" --console=plain`.

### Capturas de tela

Com o servidor no ar e um banco vazio, a ferramenta percorre o modo convidado e o conectado sozinha e salva 24 capturas em `docs/evidencias/`:

```powershell
# terminal 1 (servidor), banco temporário
$env:MISSAOMARTE_DADOS = ".\build\dados-capturas"; .\gradlew.bat bootRun --console=plain
```

```powershell
# terminal 2 (cliente)
.\gradlew.bat :lwjgl3:capturarTelas
```

## API

| Método e rota | Token | Respostas |
| --- | --- | --- |
| `POST /api/usuarios` | não | 201 `{id, nome}`; 400 nome ou senha inválidos; 409 nome já existe (sem diferenciar maiúsculas) |
| `POST /api/auth/login` | não | 200 `{token, tipo: "Bearer", expiraEm, nome}`; 401 "Usuário ou senha inválidos." |
| `POST /api/auth/logout` | sim | 204; o token deixa de valer |
| `POST /api/partidas` | sim | 201 com a partida; 400 campo ausente, enum desconhecido ou valor fora da faixa |
| `GET /api/partidas/minhas?pagina=0&tamanho=10` | sim | 200, só as do dono do token, da mais recente para a mais antiga (`tamanho` até 50) |
| `GET /api/ranking` | sim | 200, Top 10: a melhor vitória de cada jogador; empate, quem fez primeiro |

Sem token, com token desconhecido ou vencido: 401. Todos os erros vêm em `ProblemDetail` (`application/problem+json`).

- Exemplos prontos: [`servidor/requests.http`](servidor/requests.http) (REST Client do VS Code ou IntelliJ).
- Swagger UI com o servidor no ar: <http://localhost:8080/swagger-ui.html>. Entre em `POST /api/auth/login`, copie o `token` e use **Authorize**. A página é só leitura; as rotas continuam exigindo o token.
- Respostas reais de cada rota, obtidas com `curl`: [`docs/evidencias/api-chamadas-curl.txt`](docs/evidencias/api-chamadas-curl.txt).

Regras: nome de 3 a 16 letras (com acento), números, `_` ou `-`; senha de 8 caracteres a 72 bytes; token válido por 2 horas.

## Controles novos

O resto é igual à Fase 4.

| Tela | Mouse | Teclado |
| --- | --- | --- |
| Menu convidado | clique na opção | `1` Nova missão, `2` Como jogar, `3` Ranking local, `4` Entrar ou criar conta, `5` Resetar ranking local, `6` Sair |
| Menu conectado | clique na opção | `1` Nova missão, `2` Como jogar, `3` Ranking global, `4` Meu histórico, `5` Sair da conta, `6` Sair |
| Entrar / criar conta | abas "Entrar" e "Criar conta", clique no campo, "Voltar", "Entrar"/"Criar conta"/"Tentar de novo" | digitar, `Tab` ou setas trocam o campo, `F2` alterna o modo, `Enter` confirma, `Esc` volta. Aqui o `M` é letra, não o atalho de som |
| Nova missão conectado | igual à Fase 4 | o nome é o da conta e não é editável |
| Fim de partida conectado | "Tentar de novo" se o envio falhar | `T` tenta de novo; `Enter` e `R` esperam o envio terminar |
| Ranking global e histórico | "Menu", "Nova missão", "Tentar de novo" | `Enter` ou `Esc` voltam, `R` tenta de novo após falha |

## Limitações

- **O servidor não roda a lógica do jogo.** A pontuação vem do cliente e só é barrada se for absurda (fora de −100000 a 100000). Um cliente adulterado pode enviar uma vitória falsa.
- **Sem HTTPS.** Senha e token trafegam em texto claro; por isso o servidor escuta só em `127.0.0.1` por padrão.
- Sem limite de tentativas de login e sem renovação de token: depois de 2 horas é preciso entrar de novo.
- Sem fila de reenvio: se o envio falhar e o jogador sair da tela de fim, a partida não é gravada.
- O ranking global não é separado por dificuldade.
- Spring Boot 3.5 está fora do suporte gratuito desde 06/2026 (ver ADR-007).
- Dois servidores no mesmo arquivo H2 não sobem ao mesmo tempo: pare um antes de subir outro.
