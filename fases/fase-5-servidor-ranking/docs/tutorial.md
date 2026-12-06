# Fase 5 — Tutorial do servidor e do ranking global

Registro técnico da Fase 5: o que mudou, por quê, como foi feito, o que foi testado e o que ficou de fora. Tudo o que aparece como executado foi executado neste projeto em 02/12/2026 (Windows 11, JDK 17.0.12, Gradle 8.7, Spring Boot 3.5.16, libGDX 1.12.1). O que não pôde ser conferido está na seção 8, com o motivo. Decisões resumidas no [ADR-007](../../../docs/adr/ADR-007-servidor-e-token-opaco.md).

## 1. Ponto de partida e destino

**Antes (Fase 4):** o ranking era um arquivo `ranking.json` na máquina do jogador, editável por qualquer um e diferente em cada computador. Não existia usuário: o nome era digitado a cada partida.

**Depois (Fase 5):** um servidor independente guarda contas, partidas e um Top 10 compartilhado. Quem entra na conta joga com o nome dela e manda vitórias e derrotas ao servidor. Quem não entra continua exatamente como na Fase 4.

| Fase 4 | Fase 5 |
| --- | --- |
| `ranking.json` (Top 5 local) | banco H2 do servidor (Top 10 global); o `ranking.json` continua para o convidado |
| Nome digitado a cada partida | nome da conta, quando conectado |
| Só vitórias gravadas | conectado: vitória e derrota (histórico); só vitórias no ranking |
| Leitura do ranking síncrona (`ServicoRanking.listar()`) | chamada assíncrona (`ServidorRanking.buscarRanking(sessao, resposta)`) com estados carregando, pronto e erro |
| Desempate: quem fez primeiro | igual no servidor |
| Menu fixo de 5 opções | menu de 6 opções que muda com o modo |
| Sem rede | `Gdx.net` no adaptador `ServidorHttp`, resposta devolvida com `postRunnable` |

### Arquitetura antes

```mermaid
flowchart LR
    subgraph cliente["Jogo (Fase 4)"]
        gdx --> application --> domain
        infrastructure -. implementa .-> application
    end
    infrastructure --> arquivo[(ranking.json)]
```

### Arquitetura depois

```mermaid
flowchart LR
    subgraph cliente["Cliente libGDX (cliente/)"]
        gdx["gdx: telas"] --> conta["application.servidor:<br/>ContaDoJogador + porta ServidorRanking"]
        rede["gdx.rede: ServidorHttp + JsonDoServidor"] -. implementa .-> conta
        conta --> domain
        gdx --> application["application: Partida, ServicoRanking (local)"]
        infra["infrastructure: RepositorioRankingJson"] -. implementa .-> application
    end
    infra --> arquivo[(ranking.json)]
    rede -- "HTTP + JSON<br/>Authorization: Bearer" --> api
    subgraph servidor["Servidor Spring Boot (servidor/)"]
        api["controllers<br/>usuario, auth, partida, ranking"] --> servicos["serviços (regras)"]
        interceptor["InterceptadorDeToken"] --> api
        servicos --> repos["repositórios JPA"]
        erro["TratadorDeErros (ProblemDetail)"]
    end
    repos --> banco[(H2 em arquivo)]
```

Regra de dependência no cliente: `domain` e `application` não conhecem libGDX nem rede (verificado pelo `ArquiteturaTest`, que ganhou uma regra contra `java.net`); só `gdx` e `lwjgl3` importam `com.badlogic`. O servidor não importa nada do cliente: são dois builds Gradle separados.

## 2. Conceitos aplicados, com o nosso código

### API REST e códigos de status

Recurso por URL, ação pelo método HTTP, dados em JSON. Os códigos que a API usa:

| Código | Quando, no nosso servidor |
| --- | --- |
| 200 | login certo, histórico, ranking |
| 201 | conta criada (`UsuarioController`), partida registrada (`PartidaController`) |
| 204 | logout (sem corpo) |
| 400 | validação falhou: nome fora do padrão, senha curta, campo ausente, enum desconhecido, `tamanho=51` |
| 401 | credenciais erradas; token ausente, desconhecido, vencido ou revogado |
| 409 | nome já usado, mesmo com outra caixa |

### Camadas do servidor e DTO

Cada pacote (`usuario`, `auth`, `partida`, `ranking`) tem controller, serviço e repositório. O controller só traduz HTTP: `UsuarioController.cadastrar` recebe `@Valid CadastroRequisicao` e chama `ServicoUsuario.cadastrar`. A regra (normalizar o nome, recusar duplicado, gerar o hash) está no serviço. DTO é o objeto que atravessa a fronteira HTTP; aqui são `record`s (`UsuarioResposta(id, nome)`), e as entidades (`Usuario`, com `hashSenha`) nunca saem pela API.

### JPA e a consulta do ranking

O Spring Data gera os repositórios a partir dos nomes (`findByNomeNormalizado`). O ranking precisa da **melhor vitória de cada jogador**. `RankingRepository` resolve com uma subconsulta: uma vitória `p` entra se **não existir** outra vitória do mesmo jogador que fique na frente dela (mais pontos; mesmos pontos e mais antiga; mesmo instante e id menor). Como essa ordem nunca empata, sobra exatamente uma partida por jogador. A ordem final usa o mesmo critério, e `PageRequest.of(0, 10)` limita a 10. O `id` desempata partidas gravadas no mesmo instante, o que aconteceu nos testes, que gravam várias no mesmo milissegundo.

O nome único sem diferenciar maiúsculas é garantido pelo banco: `nome_normalizado` (minúsculas) tem índice único. O serviço consulta antes, para a resposta comum, e trata a violação do índice, para o caso de dois cadastros chegarem ao mesmo tempo.

### Hash, sal, custo e o limite de 72 bytes

Senha não se criptografa: criptografia tem volta, e quem tivesse a chave leria todas as senhas. O hash é de mão única. O BCrypt gera um **sal** aleatório por senha (por isso duas contas com a mesma senha têm hashes diferentes, o que o `CadastroApiTest` confere) e tem um **custo** (10 aqui; cada unidade dobra o trabalho de quem tenta adivinhar). Sal e custo ficam dentro do próprio hash (`$2a$10$...`). O BCrypt só lê os primeiros **72 bytes**: sem validação, duas senhas longas que só diferem no fim virariam a mesma. `LimiteBcrypt` conta bytes em UTF-8, porque letra acentuada ocupa 2. Para sistemas novos a OWASP prefere o Argon2id, que também exige muita memória e encarece ataques com GPU; ficamos com o BCrypt pelo plano da equipe e por vir pronto no `spring-security-crypto`.

### Token opaco, e não JWT

O login devolve 32 bytes aleatórios em Base64 (`GeradorDeToken`). O token não carrega dado nenhum: só o banco sabe de quem ele é. A tabela `token_acesso` guarda o **SHA-256** do token, a validade (2 h) e o dono. **Onde o token é validado:** no `InterceptadorDeToken`, antes de qualquer controller em `/api/**` (exceto cadastro e login), que calcula o hash do token recebido e procura a linha ainda válida.

Comparando com o JWT do material do professor: o JWT traz os dados assinados dentro dele e dispensa a consulta, mas não pode ser revogado antes de vencer e depende de um segredo de assinatura. O nosso pode: `POST /api/auth/logout` apaga a linha. Se um token vazar, ele vale até vencer ou até o dono sair da conta; se o banco vazar, os hashes não servem como token.

A API não usa sessão HTTP nem cookie: cada requisição se identifica pelo cabeçalho `Authorization`. Por isso CSRF não se aplica: o navegador não anexa esse cabeçalho sozinho, como faria com um cookie.

### Validar de novo no servidor

O `FormularioConta` do cliente já recusa nome curto e senha curta, mas o servidor valida de novo (`@Valid`, `@Pattern`, `@Size`, `@Min`/`@Max`, `Integer` com `@NotNull` para campo ausente não virar 0). Qualquer um pode chamar a API sem o jogo (o `requests.http` e o `curl` fazem isso), então só o servidor é confiável.

### Rede assíncrona no libGDX e o `postRunnable`

`Gdx.net.sendHttpRequest` retorna na hora e chama o `HttpResponseListener` depois, **em outra thread**. Mexer na tela dali seria disputar o estado com o `render()`. No `ServidorHttp`, o listener só lê o código e o corpo e entrega tudo a `Gdx.app.postRunnable`, que roda o callback na thread de desenho antes do próximo quadro. As telas mostram "Carregando..." enquanto isso, e nunca ficam em branco nem travam.

### Ports and Adapters

- **Porta:** `application.servidor.ServidorRanking`, uma interface em Java puro com callbacks.
- **Adaptadores:** `gdx.rede.ServidorHttp` (HTTP de verdade), `ServidorFalso` (testes, em memória) e `ServidorAlternavel` (só nas capturas, para alternar entre o servidor real e um endereço sem servidor).
- **Quem usa:** `ContaDoJogador`, que não sabe se do outro lado há HTTP ou memória. O `LancadorDesktop` escolhe o adaptador.

## 3. Segurança: o que foi tratado e o que não foi

| Ameaça | Tratamento |
| --- | --- |
| Vazamento do banco | só hash BCrypt da senha e SHA-256 do token; `dados/` e `*.mv.db` no `.gitignore` |
| Enumeração de usuários | a mesma resposta 401 para nome inexistente e senha errada (testado: corpo idêntico); com nome inexistente o BCrypt roda contra um hash falso, para o tempo também ser parecido |
| Token falsificado, vencido ou revogado | interceptor responde 401 (testado nos três casos) |
| Gravar partida em nome de outro | o dono vem do token; campo `usuario` no corpo é ignorado (testado) |
| JSON malicioso ou malformado | 400 genérico, sem pilha; o cliente monta o JSON com `JsonWriter` (aspas e barras escapadas, testado com `a"b\c}ção`) |
| Senha ou token em log | `toString` dos DTOs e da `Sessao` mascara; o adaptador só loga método, rota e código. Conferido: 0 ocorrências da senha e do token no log do servidor após as chamadas com `curl` |
| Exposição na rede | servidor escuta só em `127.0.0.1` por padrão |

**Não tratado:**

- **Pontuação falsificada.** O servidor não roda o jogo; só limita os valores. Defender exigiria o servidor simular a partida (receber os comandos e a semente, por exemplo) ou assinar o resultado num cliente confiável, o que não existe num jogo aberto.
- **HTTPS.** Precisaria de certificado e de um proxy (ou do Tomcat) com TLS.
- **Força bruta no login.** Sem limite de tentativas por nome ou IP.
- **Renovação de token.** Depois de 2 h, é preciso entrar de novo.
- **Fila de reenvio.** Se o envio falhar e o jogador sair da tela, a partida se perde.

Não há segredo de servidor a proteger: os tokens são aleatórios e o banco H2 é local, sem senha. O único valor sensível é a senha de cada jogador, que nunca é gravada nem logada.

## 4. Decisões de projeto

- **Dois builds independentes.** O servidor pode ser publicado sozinho (Fase 6) e não pode depender do código do jogo. Os dois usam o mesmo Gradle 8.7, mas cada um tem o seu wrapper.
- **Cópia do enum de dificuldade no servidor.** `partida.Dificuldade` tem só os nomes (`FACIL`, `MEDIO`, `DIFICIL`) para validar o JSON. As regras (pontos, capacidade) ficam no jogo; o servidor não precisa delas.
- **Modo convidado mantido.** O jogo continua jogável sem servidor, como a Fase 4. O custo foi um menu que depende do modo, uma decisão de destino no fim da partida (`ContaDoJogador.destino`) e duas telas de ranking (local e global).
- **Regra fora das telas.** "Para onde vai o resultado", "sessão expirou volta a convidado" e "criar conta já entra" estão na `ContaDoJogador` (testada sem janela). A `TelaPartida` só faz um `switch` no destino.

| Padrão | Onde | Observação |
| --- | --- | --- |
| Ports and Adapters | `ServidorRanking` / `ServidorHttp`, `ServidorFalso` | o mesmo padrão do `RepositorioRanking` da Fase 1 |
| Repository | `UsuarioRepository`, `PartidaRepository`, `RankingRepository`, `TokenAcessoRepository` | gerados pelo Spring Data |
| DTO | records da API no servidor; `PartidaParaEnvio`, `LinhaRankingGlobal` no cliente | |
| Callback | `RespostaServidor<T>` | sucesso ou falha, chamado uma vez |
| Interceptor | `InterceptadorDeToken` (Spring MVC) | ponto único de autenticação |
| Template Method | `TelaDoServidor` (`buscar`, `desenharConteudo`), como a `TelaBase` da Fase 4 | |
| Injeção de dependência | Spring no servidor; manual no `LancadorDesktop` | |
| Estado da chamada | `ChamadaAoServidor` (ociosa, carregando, pronta, falhou) | **parece** o State, mas é um `enum` com `switch` na tela, não o State do GoF |

## 5. Passo a passo

Cada passo foi um commit, compilando e com os testes passando.

| Commit | O que fez |
| --- | --- |
| `chore(fase-5): cria o cliente...` | copiou os arquivos versionados da Fase 4 (sem `docs/`) para `cliente/`; build com 177 testes; hashes conferidos |
| `chore(servidor): cria o projeto Spring Boot...` | `build.gradle` com Boot 3.5.16 e Gradle 8.7, `application.properties` sem segredos, propriedades de teste com H2 em memória, teste de contexto |
| `feat(servidor): cadastra usuários...` | `usuario` com BCrypt, `LimiteBcrypt`, `TratadorDeErros` com `ProblemDetail` |
| `feat(servidor): login com token opaco...` | `auth`: token, hash do token, interceptor, logout |
| `feat(servidor): registra partidas...` | `partida` e histórico paginado |
| `feat(servidor): ranking global Top 10...` | consulta da melhor vitória por jogador |
| `docs(servidor): adiciona Swagger...` | OpenAPI com esquema Bearer e `requests.http` |
| `feat(cliente): porta do servidor e conta...` | `application/servidor` e testes com `ServidorFalso` |
| `feat(cliente): converte o JSON...` | `JsonDoServidor` e testes |
| `feat(cliente): adaptador HTTP...` | `ServidorHttp`, conta injetada no jogo, `-Dmissaomarte.servidor` |
| `feat(cliente): menu por modo e telas...` | menu, `TelaConta`, `TelaRankingGlobal`, `TelaHistorico` |
| `feat(cliente): envia vitória e derrota...` | fim de partida conectado, com "Tentar de novo" |
| `fix(cliente): limpa a falha anterior...` | defeito achado nas capturas (abaixo) |
| `feat(cliente): capturarTelas percorre o modo conectado...` | roteiro novo e 24 capturas |

Entre o commit do Swagger e o do cliente, o servidor foi iniciado com `bootRun` e chamado rota por rota com `curl` (seção 7).

### Problemas reais encontrados

| Problema | Causa | Solução |
| --- | --- | --- |
| `bootRun` falhou com `MISSAOMARTE_DADOS=build/dados-validacao`: "A file path that is implicitly relative to the current working directory is not allowed in the database URL" | a H2 2.x recusa caminho relativo sem `./` | usar `./build/...` ou caminho absoluto; registrado no README e no ADR-007 (o padrão `./dados` já segue a regra) |
| Na captura, ao trocar de "Entrar" para "Criar conta" a tela continuava mostrando o erro da tentativa anterior e o botão "Tentar de novo" | o estado da chamada não era limpo ao mudar de modo | `ChamadaAoServidor.limpar()`, chamado em `trocarModo`, com teste (respostas atrasadas também são descartadas) |
| Subtítulo da tela de conta encostando na borda do painel | painel alto demais | painel 10 px mais baixo, conferido na nova captura |
| Jogadores de demonstração com "5 entregues" no fácil, que só tem 4 passageiros | valor fixo na ferramenta de capturas | usa `dificuldade.quantidadePassageiros()` |
| A partida vencida da semente 1 só se repete na primeira partida da execução | todas as partidas usam o mesmo `Random` | a ferramenta de capturas chama `setSeed(1)` antes da partida conectada |
| Acentos aparecem trocados na saída do Gradle no terminal (`Missão` vira `Miss�o`) | página de código do console do Windows | só aparência; os arquivos e as respostas da API estão em UTF-8 (`chcp 65001` resolve no terminal) |

## 6. Testes

### Servidor: 26 execuções (22 métodos, um parametrizado com 5 nomes)

Todos com `@SpringBootTest`, `MockMvc` e H2 em memória (`src/test/resources/application.properties`); `@Transactional` desfaz cada teste. Nenhum usa o arquivo de banco real.

| Classe | O que cobre |
| --- | --- |
| `ContextoTest` | o servidor sobe |
| `CadastroApiTest` | 201 sem senha na resposta; hash BCrypt no banco, diferente da senha e conferido pelo `matches`; mesma senha com hashes diferentes (sal); nome repetido com outra caixa → 409; senha curta → 400 com o campo; senha de 74 bytes → 400 e de 72 → 201; 5 nomes inválidos → 400 |
| `AutenticacaoApiTest` | login certo com tipo, nome e expiração de 2 h, banco com só o hash do token; mesma resposta para senha errada e usuário inexistente; sem token, token inventado ou sem "Bearer", token vencido → 401; logout revoga |
| `PartidaApiTest` | registro para o dono do token, ignorando `usuario` no corpo; campos ausentes, enum desconhecido e valor fora da faixa → 400; histórico isolado entre dois usuários e do mais recente ao mais antigo; paginação e `tamanho` até 50 |
| `RankingApiTest` | exige token; uma linha por jogador com a melhor vitória; derrota e pontos ≤ 0 fora; empate: quem fez primeiro (inclusive dentro do mesmo jogador); limite de 10 com 12 jogadores |
| `DocumentacaoApiTest` | `/v3/api-docs` público com o esquema bearer, cadastro sem cadeado, `/swagger-ui.html` redireciona, rotas da API continuam com 401 |

```text
> .\gradlew.bat clean test        (pasta servidor)
BUILD SUCCESSFUL in 42s           26 testes, 0 falhas
```

### Cliente: 206 testes (177 da Fase 4 + 29 novos)

Nenhum abre janela, usa OpenGL ou acessa a rede.

| Classe | Testes | O que cobre |
| --- | ---: | --- |
| `ContaDoJogadorTest` | 8 | convidado → ranking local só na vitória; criar conta já entra; conectado → servidor para vitória e derrota, abortada não; nome em uso e senha errada mantêm convidado; servidor desligado → "tentar de novo"; envio e histórico; token vencido volta a convidado; sair revoga e funciona sem servidor; chamada sem sessão não vai ao servidor |
| `DadosDoServidorTest` | 3 | `PartidaParaEnvio` a partir do resumo (sem o nome) e recusa de abortada/em andamento; `Sessao.toString` sem token; quais falhas oferecem "tentar de novo"; nome no ranking sem diferenciar caixa |
| `JsonDoServidorTest` | 6 | credenciais com aspas, barra e acento; partida com números sem aspas, inclusive negativos; sessão e erro sem token; histórico e ranking, inclusive vazios; mensagem do campo e do `detail`; textos padrão por código, sem mostrar corpo HTML |
| `ChamadaAoServidorTest` | 3 | estados; falha de conexão × credencial errada; resposta atrasada ignorada; `limpar()` |
| `FormularioContaTest` | 4 | caracteres aceitos no nome; senha mascarada, com símbolos, até 72 bytes; troca de campo e de modo; validação de entrar e de criar conta |
| `TextosDoServidorTest` | 2 | hora UTC do servidor na hora local; resultado e duração |
| `MenuPrincipalTest` | 7 (era 6) | opções por modo, números, setas, atalhos de 1 a 6, geometria das 6 linhas |
| `FormularioNovaPartidaTest` | +1 | nome da conta não editável |
| `ArquiteturaTest` | +1 | `domain` e `application` sem `java.net` |

```text
> .\gradlew.bat clean build        (pasta cliente)
BUILD SUCCESSFUL in 11s            206 testes, 0 falhas
```

## 7. Evidências

### Chamadas diretas à API

Servidor com `bootRun` e banco vazio, chamado rota por rota com `curl`: cadastro 201, nome repetido 409, nome e senha curtos 400 (com os dois campos), senha errada 401, usuário inexistente 401 com o mesmo corpo, login 200, ranking sem token 401, token inválido 401, vitória 201, derrota 201, histórico (derrota primeiro), ranking (só a vitória), logout 204, token revogado 401, Swagger 302. Saída completa, com o token mascarado: [`evidencias/api-chamadas-curl.txt`](evidencias/api-chamadas-curl.txt). Depois disso, a busca pela senha e pelo token no log do servidor deu 0 ocorrências.

### Capturas do cliente

Geradas por `.\gradlew.bat :lwjgl3:capturarTelas` com o servidor real no ar (banco vazio em `./build/dados-capturas`). A ferramenta aperta as teclas pelo mesmo processador de entrada das telas. As senhas são geradas na hora e aparecem só como asteriscos. Bia, Caio e Davi são jogadores de demonstração cadastrados pela própria API no começo do roteiro, para o ranking ter mais de uma linha. Log das chamadas feitas pelo jogo nessa execução: 4 cadastros 201, 4 logins 200, 9 partidas 201, histórico 200, ranking 200, logout 204, login errado 401 e duas falhas reais de conexão (`ConnectException`).

| Arquivo | Momento |
| --- | --- |
| `01` a `12` | modo convidado, como na Fase 4 (menu com 6 opções, ranking "local") |
| `13-entrar-sem-servidor.png` | entrar com o servidor fora do ar: "Não foi possível conectar ao servidor." e "Tentar de novo" |
| `14-criar-conta.png` | aba "Criar conta", senha mascarada e as regras |
| `15-menu-conectado.png` | menu conectado com boas-vindas |
| `16-nova-missao-conectado.png` | nome da conta, não editável |
| `17-vitoria-enviada.png` | "Resultado enviado ao servidor." |
| `18-ranking-global.png` | Top 10 com a linha da Lara destacada e "Você está no Top 10 global!" |
| `19-derrota-enviada.png` | derrota também enviada |
| `20-historico.png` | vitória e derrota, a mais recente primeiro |
| `21-envio-sem-servidor.png` | falha ao enviar, botão "Tentar de novo" e tecla `T` |
| `22-envio-reenviado.png` | o reenvio deu certo depois de o servidor voltar |
| `23-menu-convidado-de-novo.png` | depois de "Sair da conta" |
| `24-senha-errada.png` | "Usuário ou senha inválidos." |

"Servidor fora do ar" nas capturas 13 e 21 é um endereço onde nada escuta (porta 1 da própria máquina), trocado pelo `ServidorAlternavel` durante o roteiro. É a mesma falha de conexão (`ConnectException`) de um servidor desligado, mas o processo do servidor não foi parado nesse momento.

### Comparação por hash

```text
domain, application e infrastructure da Fase 4 (32 arquivos): 32 iguais na Fase 5, 0 diferentes (SHA-1)
arquivos novos: application/servidor/{ContaDoJogador, FalhaServidor, LinhaRankingGlobal,
                PartidaDoHistorico, PartidaParaEnvio, RespostaServidor, ServidorRanking, Sessao}.java
git status da pasta fase-4-interface-grafica: sem alterações
```

Arquivos do `gdx` alterados e por quê: `MissaoMarteJogo` (recebe a conta), `MenuPrincipal` e `TelaMenu` (opções por modo), `TelaNovaPartida` e `FormularioNovaPartida` (nome da conta), `TelaPartida` (destino do resultado e envio), `TelaBase` (desligar o atalho `M` na tela de conta), `TelaRanking` (título "local"). No `lwjgl3`: `LancadorDesktop` (adaptador e endereço), `CapturaDeTelas` (roteiro) e `build.gradle` (propriedades e pasta das capturas).

## 8. Teste manual e o que não foi verificado

**Teste manual (06/12/2026, feito pela equipe):** com servidor e jogo em dois terminais, foi seguido o roteiro de 11 passos: convidado com ranking local; criar conta pelo mouse (abas, campos e botões); vitória enviada e ranking global; derrota e histórico; servidor parado com Ctrl+C no meio do uso, mensagem de falha e "Tentar de novo"; servidor religado e reenvio; sair da conta e senha errada; segundo jogador no ranking; jogo aberto sem servidor em modo convidado; Swagger no navegador (login, Authorize e ranking). Resultado relatado: tudo conforme o esperado.

Continua sem verificação:

| Item | Motivo |
| --- | --- |
| `requests.http` executado no VS Code ou no IntelliJ | as mesmas chamadas foram feitas com `curl` e pelo Swagger |
| Token vencendo depois de 2 horas reais | o vencimento foi testado gravando um token já vencido |

## 9. Limitações e próximos passos

1. **Pontuação não verificável** (seção 3). Na Fase 7, uma melhoria possível é o servidor receber a semente e os comandos e simular a partida.
2. **HTTP em texto claro.** Na Fase 6, o Android bloqueia HTTP por padrão: vai precisar de `usesCleartextTraffic` (ou de uma configuração de rede só para o endereço de teste), da permissão `INTERNET` e de um endereço que não seja `localhost` (no emulador, `10.0.2.2`). O servidor terá de escutar em `0.0.0.0` (`MISSAOMARTE_ENDERECO`).
3. **Sem fila de reenvio.** Guardar a partida pendente em `Preferences` e reenviar ao entrar seria o próximo passo.
4. **Ranking por dificuldade.** Bastaria um parâmetro `?dificuldade=` na consulta e uma aba na tela.
5. **Spring Boot 3.5 fora do suporte gratuito.** Migrar para a 4.x exigiria Gradle 8.14+ e os starters novos.
6. **Força bruta e renovação de token** não tratadas.
