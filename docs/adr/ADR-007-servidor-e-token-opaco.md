# ADR-007: Servidor Spring Boot separado, token opaco no banco e porta assíncrona no cliente

- Status: aceita
- Data: 02/12/2026

## Contexto

A Fase 5 pede um ranking compartilhado: cadastro, login, histórico e Top 10 global num servidor independente, e o jogo da Fase 4 falando com ele sem travar a tela. O ENUNCIADO_AVA exige "autenticação por token", hash de senha, validação, erros padronizados e nenhum segredo no Git ou em log. O enunciado detalhado da Fase 5 do professor sugere Spring Boot 4.1, Gradle 9.8.2, Spring Security completo e JWT. O plano da equipe escolheu algo mais simples de explicar em dois dias: Spring Boot 3, só o BCrypt e um token opaco guardado no banco.

As regras do jogo (entrega na plataforma, capacidade 4/3/2, −5 por colisão, ADR-006) e o Top 5 local não mudam.

## Decisão

### Servidor

| Tema | Decisão |
| --- | --- |
| Projeto | `fases/fase-5-servidor-ranking/servidor`, build Gradle próprio, sem nenhuma dependência do código do cliente |
| Versões | Spring Boot **3.5.16** com o mesmo **Gradle 8.7** do cliente; Java 17 (`options.release = 17`) |
| Dependências | Web, Data JPA, Validation, H2, `spring-security-crypto` (só o BCrypt), springdoc-openapi 2.8.17 |
| Pacotes | por funcionalidade: `usuario`, `auth`, `partida`, `ranking`, `erro`, `config`. DTOs são `record`; entidades nunca saem pela API |
| Banco | H2 em arquivo, pasta em `MISSAOMARTE_DADOS` (padrão `./dados`, ignorada pelo git); `ddl-auto=update` |
| Rede | escuta só em `127.0.0.1` por padrão (`MISSAOMARTE_ENDERECO`), porta 8080 (`MISSAOMARTE_PORTA`) |
| Senha | BCrypt custo 10, sal aleatório por senha; de 8 caracteres a 72 bytes (limite do BCrypt) |
| Nome | 3 a 16 letras (com acento), números, `_` ou `-`; único sem diferenciar maiúsculas, por uma coluna normalizada com índice único no banco |
| Token | **opaco**: 32 bytes de `SecureRandom` em Base64; o banco guarda só o **SHA-256** do token; validade de **2 horas**; `POST /api/auth/logout` apaga o token (revogação) |
| Proteção | `HandlerInterceptor` em `/api/**`, exceto cadastro e login: "protegido por padrão, liberando o público". Lê `Authorization: Bearer`, devolve 401 se faltar, for desconhecido ou estiver vencido |
| Login | mesma resposta 401 para nome inexistente e senha errada; com nome inexistente o BCrypt roda contra um hash falso, para o tempo de resposta também não revelar quais nomes existem |
| Dono da partida | sempre o do token; um campo `usuario` no corpo é ignorado |
| Erros | `@RestControllerAdvice` com `ProblemDetail` (RFC 9457) para tudo; validação traz a lista `erros` com campo e mensagem |
| Ranking | uma linha por jogador com a melhor vitória (pontos > 0), Top 10, maior pontuação primeiro; **no empate, quem fez primeiro fica à frente**, a mesma regra do Top 5 local |
| Partidas | vitória e derrota (abortada não é enviada); data e hora definidas pelo servidor |

### Cliente

| Tema | Decisão |
| --- | --- |
| Porta | `application.servidor.ServidorRanking`: cadastrar, entrar, sair, enviarPartida, buscarHistorico, buscarRanking. Todas assíncronas, com `RespostaServidor<T>` (sucesso ou falha) |
| Regra de modo | `application.servidor.ContaDoJogador`: guarda a `Sessao` (só em memória), decide o destino do resultado (local, servidor ou nenhum), cria conta e já entra, descarta a sessão num 401 |
| Adaptador | `gdx.rede.ServidorHttp` com `Gdx.net`; toda resposta volta com `Gdx.app.postRunnable`; tempo limite de 5 s |
| JSON | `gdx.rede.JsonDoServidor` com `JsonWriter`/`JsonReader` do libGDX, sem concatenar texto; mensagens de erro só do `ProblemDetail` ou de um texto padrão |
| Endereço | `-Dmissaomarte.servidor`, padrão `http://localhost:8080`, montado no `LancadorDesktop` |
| Convidado | igual à Fase 4: nome digitado, Top 5 local, "Resetar ranking local" |
| Sem servidor | mensagem "Não foi possível conectar ao servidor." e "Tentar de novo"; o jogo nunca trava nem fecha |

`domain`, `application` e `infrastructure` da Fase 4 continuam idênticos (32 arquivos, SHA-1). A porta e a conta são **arquivos novos** em `application/servidor`; nenhum arquivo existente dessas camadas mudou.

## Alternativas consideradas

- **JWT assinado (sugestão do professor).** Não precisa de consulta ao banco a cada requisição, mas não pode ser revogado antes de vencer, exige guardar um segredo de assinatura e o Spring Security completo (resource server). O token opaco responde direto à pergunta "onde o token é validado?" (no `InterceptadorDeToken`, consultando a tabela `token_acesso`) e permite sair da conta de verdade. O AVA pede só "token".
- **Guardar o token em texto no banco.** Mais simples, mas um vazamento do banco entregaria sessões válidas. O SHA-256 custa uma linha; um hash rápido basta porque o token tem 256 bits aleatórios.
- **Spring Boot 4.1 com Gradle 9.8.2.** Mais novo, mas com starters e Jackson renomeados e um segundo Gradle no repositório. O 3.5 roda no Gradle 8.7 que todas as fases já usam.
- **Desempate por menor duração (professor).** Mudaria o critério que o jogador já conhece do Top 5 local; a equipe preferiu a mesma regra nos dois rankings.
- **Gravar no ranking local quando o envio falha.** Misturaria os dois rankings e daria ao convidado pontos de outra conta. Preferimos "Tentar de novo" e registrar a limitação.

## Consequências

- O suporte gratuito da linha 3.5 do Spring Boot terminou em 06/2026. Para a disciplina não muda nada; numa publicação real, o passo seguinte seria migrar para a 4.x.
- Cada requisição protegida faz uma consulta ao banco para validar o token. Com H2 local é desprezível.
- Tokens vencidos ficam na tabela até o próximo login do mesmo jogador, que os apaga.
- O servidor não executa o jogo: a pontuação enviada não pode ser verificada, só limitada (−100000 a 100000). Está registrado como limitação.
- Sem HTTPS: por isso o servidor escuta só na própria máquina por padrão. No Android (Fase 6), HTTP em texto claro vai exigir configuração explícita.
- Se o envio falhar e o jogador sair da tela de fim, a partida não é gravada (sem fila offline).
- A H2 recusa caminho relativo "implícito" na URL: `MISSAOMARTE_DADOS` precisa começar com `./` ou ser absoluto.
