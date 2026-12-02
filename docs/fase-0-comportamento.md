# Comportamento da versão-base (Fase 0)

Este documento registra como o jogo original funciona, lido a partir do código de `fase-0-oopuro` e conferido jogando. Ele é a referência de regressão: as fases seguintes devem manter estas regras ou registrar a mudança aqui e em um ADR.

## Fluxo geral

1. Banner de boas-vindas e menu com 4 opções: iniciar missão, ver ranking Top 5, resetar ranking, sair.
2. Ao iniciar uma missão, o jogo pede nome do piloto (vazio vira `Piloto Anônimo`), dificuldade (`facil`, `medio`, `dificil`, com ou sem acento; qualquer outro texto vira médio) e tamanho do mapa (padrão 5).
3. "Pressione Enter para decolar!" e a partida começa. A cada comando o mapa é redesenhado.
4. Ao terminar a partida, o jogo volta ao menu.

## Mapa

| Item | Regra |
| --- | --- |
| Área | Quadrado de `-N` a `+N` nos dois eixos; `N` é o tamanho digitado |
| Tamanho inválido | Texto não numérico mostra "Entrada inválida, usando tamanho padrão (5)."; zero ou negativo vira 5 sem aviso |
| Eixo y | Cresce para baixo: `w` diminui y, `s` aumenta |
| Plataforma de pouso | Sempre em (0,0); a nave começa nela |
| Símbolos | `@` nave, `P` professor, `E` engenheiro, `T` astronauta, `#` asteroide, `X` inimigo, `L` plataforma, `.` vazio |
| Precedência ao desenhar | nave > passageiro > asteroide > inimigo > plataforma |

## Cenário por dificuldade

| Dificuldade | Pontos iniciais | Passageiros | Asteroides | Inimigos |
| --- | ---: | ---: | ---: | ---: |
| Fácil | 30 | 4 | 1 | 1 |
| Médio | 20 | 5 | 2 | 2 |
| Difícil | 45 | 5 | 3 | 3 |

- Posições sorteadas (x e depois y) em todo o mapa, sem repetir célula e nunca em (0,0). Ordem de sorteio: passageiros, asteroides, inimigos.
- Passageiros, em ordem: Dr. Silva (Professor), Eng. Rosa (Engenheiro), Dr. Lima (Professor), Eng. Carlos (Engenheiro), Ast. Maria (Astronauta).
- Nave `A-1`, capacidade 5, 3 vidas.

## Pontuação

| Situação | Pontos |
| --- | ---: |
| Movimento (`w`, `a`, `s`, `d`), mesmo se a borda impedir a nave de andar | −1 |
| Embarcar Professor | +10 |
| Embarcar Engenheiro | +15 |
| Embarcar Astronauta | +20 |
| Colisão | 0 (tira 1 vida) |

## Turno

Comandos: `w`, `a`, `s`, `d` movem; `c` embarca; `q` aborta. Vale a primeira letra do que for digitado, sem diferenciar maiúsculas.

Ordem de um turno:

1. `q`: "Missão abortada pelo piloto." e fim da partida, sem ranking. Nada mais acontece no turno.
2. Linha vazia: só redesenha. Letra desconhecida: "Comando inválido." e não conta como turno.
3. `c`: se não há passageiro na célula, "Nenhum passageiro nesta posição."; se há, embarca e soma os pontos. Chegar na célula do passageiro não embarca sozinho.
4. Movimento: anda uma célula se não sair do mapa, −1 ponto e +1 movimento.
5. Cada inimigo sorteia uma direção (0 direita, 1 esquerda, 2 baixo, 3 cima) e anda se não sair do mapa. Inimigos podem passar sobre outros elementos.
6. Colisão: se a nave estiver na célula de um asteroide ou inimigo, perde 1 vida. Com vidas restantes: "Alerta! Colisão detectada! Vidas restantes: N". Sem vidas: "GAME OVER! A nave foi destruída." e derrota.
7. Pontuação ≤ 0: "Combustível/Pontuação zerada! Missão perdida." e derrota (pode aparecer junto com o GAME OVER).
8. Se a partida segue e não há mais passageiros na superfície: em (0,0) é vitória; fora dela, aviso para voltar à plataforma.

Observações que as fases seguintes mantêm:

- Os passos 3 a 8 acontecem também no turno de `c`, mesmo sem passageiro na célula: os inimigos andam e pode haver colisão.
- O asteroide não some depois da colisão. Parada sobre ele, a nave perde uma vida a cada turno.

## Fim da partida

| Resultado | O que acontece |
| --- | --- |
| Vitória | Mensagem de decolagem; estatísticas (pontuação, movimentos, tempo em segundos, passageiros resgatados); comparação com o recorde; gravação no ranking se entrar no Top 5 |
| Derrota | Só as mensagens do turno; nada é gravado |
| Abortada | Só a mensagem; nada é gravado |

O tempo é contado do Enter de decolagem até o turno da vitória.

## Ranking local

- Arquivo `ranking.json` na pasta de onde o jogo foi iniciado.
- Só vitórias com pontuação > 0. Entra se houver menos de 5 registros ou se a pontuação for **maior** que a do 5º (empate com o 5º não entra).
- Ordem decrescente de pontuação; no empate, o registro mais antigo fica à frente.
- Recorde: se a nova pontuação supera o 1º, "🏆 Novo recorde absoluto do sistema!"; senão, mostra o recorde a ser batido.
- Formato: lista JSON com os campos `name`, `score`, `dificuldade` (`FACIL`, `MEDIO`, `DIFICIL`), `passageirosColetados`, `dataHora` (`yyyy-MM-dd HH:mm:ss`) e `tempoJogo` (segundos).
- Resetar pede confirmação (`s` ou `sim`) e apaga o arquivo.

## Regras que mudaram a partir da Fase 1

O enunciado da Fase 1 exige regras que a versão-base não tem (desembarque na base, vitória por entrega, indicadores que fecham com o total, capacidade coerente e colisão que tira pontos). Elas foram adotadas a partir da Fase 1; detalhes e justificativa no [ADR-006](adr/ADR-006-entrega-na-base.md).

| Regra | Fase 0 (este documento) | Fases 1, 2 e 3 |
| --- | --- | --- |
| Capacidade da nave | 5 | fácil 4, médio 3, difícil 2 |
| Nave em (0,0) com passageiros | nada acontece | desembarque automático; passam a ser "entregues" e liberam a capacidade |
| Vitória | ninguém na superfície e nave em (0,0) | todos os passageiros entregues |
| Colisão | −1 vida | −1 vida e −5 pontos |
| Linha de status | `A bordo: a/c \| Restantes: r` | `A bordo: a/c \| Entregues: e/t \| Restantes: r` |
| Mensagem de nave cheia | "Nave cheia! Não há espaço para mais passageiros." | "Nave cheia! Leve os passageiros à plataforma 'L' em (0,0) para liberar espaço." |
| Nova mensagem | — | "Plataforma alcançada! N passageiro(s) desembarcado(s) em segurança." |

Todo o resto deste documento continua valendo.

## Problemas encontrados na versão-base

| Problema | Efeito | Tratamento a partir da Fase 1 |
| --- | --- | --- |
| Tamanho 1 com médio ou difícil | O mapa 3×3 tem 8 células livres e o cenário precisa de 9 ou 11: o sorteio entra em laço infinito e o jogo trava | O tamanho é ampliado para o mínimo que comporta a dificuldade, com aviso |
| Tamanho muito grande | Valores enormes estouram o cálculo da área (`2N+1`) e lançam exceção | Limite de 50, com aviso |
| Menu espera uma linha antes de aparecer | O laço chama `hasNextLine()` antes de imprimir o menu; o jogador digita sem ver as opções | O menu é impresso antes da leitura |
| Leitor do `ranking.json` | Divide o texto por vírgula: nomes com vírgula ou chave corrompem o registro | Leitor JSON completo; o formato do arquivo continua o mesmo |
| Regras espalhadas em `Main` | Pontuação, dificuldade e criação do cenário em `switch` e `if` dentro do fluxo de tela | Separadas em `domain` e `application` (ver `arquitetura.md`) |

## Divergências entre os materiais de referência

Os materiais da disciplina não concordam entre si. Este projeto segue a Fase 0, que é a versão-base indicada no enunciado.

| Regra | Fase 0 (seguida) | Texto do tutorial SOLID | Fases 1+ do professor |
| --- | --- | --- | --- |
| Pontos iniciais (fácil / médio / difícil) | 30 / 20 / 45 | 30 / 20 / 15 | 100 / 70 / 45 |
| Professor / Engenheiro / Astronauta | 10 / 15 / 20 | 15 / 20 / 10 | 20 / 15 / 25 |
| Passageiros (fácil / médio / difícil) | 4 / 5 / 5 | 4 / 5 / 5 | 4 / 6 / 8 |
| Colisão | −1 vida | −1 vida | −1 vida e −5 pontos; o perigo é removido |
| Objetivo | Embarcar todos e voltar a (0,0) | Igual à Fase 0 | Entregar todos na base; o desembarque libera capacidade |

O código de `src/exercicio10` do tutorial SOLID é igual à Fase 0, exceto pelo difícil com 15 pontos; a tabela do texto do tutorial descreve outros valores de passageiro.

A equipe adotou, a partir da Fase 1, só o que o enunciado da Fase 1 exige (entrega na base, capacidade coerente e colisão com perda de pontos), mantendo os números da Fase 0; ver a seção "Regras que mudaram a partir da Fase 1" e o ADR-006.
