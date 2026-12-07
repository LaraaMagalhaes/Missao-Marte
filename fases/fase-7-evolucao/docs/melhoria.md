# Fase 7: melhoria básica, o inimigo patrulheiro

> **Escopo assumidamente básico.** Não houve tempo para uma melhoria maior (novo sprite, nova mecânica, campanha). Esta fase entrega a menor mudança que ainda é uma melhoria real do jogo, coberta por testes e encaixada na arquitetura: um novo jeito de o inimigo andar.

## O que muda

| | Antes (Fase 6) | Agora (Fase 7) |
| --- | --- | --- |
| Fácil e Médio | inimigos sorteiam a direção a cada turno | **igual** |
| Difícil | 3 inimigos aleatórios | **4 inimigos**: os 3 aleatórios e **1 patrulheiro** (o 4º criado) |
| Patrulheiro | não existia | anda 1 casa por turno na horizontal, sempre na mesma linha, e inverte o sentido na borda do mapa; começa indo para a direita |

O patrulheiro é previsível: dá para planejar a rota e esperar ele passar. Ele usa o **mesmo desenho** dos outros inimigos (não houve tempo de fazer um sprite novo), mas **alaranjado, com um halo e setas para os lados**. No primeiro teste ele não tinha destaque nenhum e, entre os três inimigos do Difícil, parecia aleatório; o destaque foi acrescentado depois disso.

## Por que foi simples de fazer (a decisão de arquitetura)

Na Fase 1, o movimento do inimigo saiu de dentro da classe `Inimigo` e virou a interface `EstrategiaMovimento` (padrão **Strategy**, princípio **aberto/fechado**). Por isso a melhoria foi:

| Arquivo | Mudança |
| --- | --- |
| `domain/MovimentoPatrulha.java` | **novo**: implementa `EstrategiaMovimento` (cerca de 20 linhas de regra) |
| `domain/Dificuldade.java` | Difícil: 3 → 4 inimigos |
| `application/MissaoFactory.java` | no Difícil, o 4º inimigo recebe `new MovimentoPatrulha(DIREITA)`; os outros 3 continuam aleatórios |
| `gdx/GuiaDoJogo.java` | linha na tela "Como jogar" sobre o patrulheiro |
| `domain/EstrategiaMovimento.java` | método padrão `previsivel()` (falso): as estratégias que já existiam não mudam |
| `domain/Inimigo.java` | só a consulta `previsivel()`, que repassa à estratégia; o movimento não mudou |
| `gdx/TelaPartida.java` | desenha o inimigo previsível alaranjado, com halo e setas |
| `Missao`, `Partida`, outras telas, servidor | **nenhuma mudança** |

```java
public Posicao proximaPosicao(Posicao atual, Mapa mapa) {
    Posicao destino = atual.deslocar(sentido);
    if (mapa.contem(destino)) {
        return destino;
    }
    sentido = oposto(sentido);            // bateu na borda: inverte
    Posicao volta = atual.deslocar(sentido);
    return mapa.contem(volta) ? volta : atual;
}
```

## Critérios de aceite e testes

| Critério | Teste |
| --- | --- |
| anda uma casa por turno, sem mudar de linha | `MovimentoPatrulhaTest.andaEmLinhaReta` |
| inverte na borda | `MovimentoPatrulhaTest.inverteNaBorda` |
| nunca sai do mapa (dentro do `Inimigo` de sempre) | `MovimentoPatrulhaTest.nuncaSaiDoMapa` |
| no Difícil, o 4º inimigo patrulha (30 sementes, 25 turnos) | `PatrulheiroNaFabricaTest.ultimoInimigoDoDificilPatrulha` |
| Fácil e Médio sem patrulheiro | `PatrulheiroNaFabricaTest.facilEMedioSemPatrulheiro` |
| **regressão**: Fácil e Médio idênticos à Fase 6 (posições capturadas rodando a Fase 6, semente 42) | `PatrulheiroNaFabricaTest.facilEMedioIguaisAFase6` |
| Difícil com 4 inimigos: 3 aleatórios e 1 patrulheiro; os 3 primeiros começam onde começavam na Fase 6 | `PatrulheiroNaFabricaTest.dificilComQuatroInimigos` |

Resultado: **284 testes** no cliente (os 275 da Fase 6, dois deles atualizados pela mudança intencional do Difícil, e 9 novos, incluindo `previsivel`); servidor sem mudança, 27 testes.

## Mudança de comportamento intencional

O Difícil passou de 3 para 4 inimigos, então os testes que conferiam "3 inimigos" (`DificuldadeTest`, `GuiaDoJogoTest`) foram atualizados junto, com o motivo no nome do teste. Com a mesma semente, os 3 primeiros inimigos começam onde começavam na Fase 6; os movimentos seguintes mudam, porque o sorteio da posição do 4º consome números da mesma sequência aleatória.

## O que ficou de fora (melhorias futuras)

- Sprite próprio para o patrulheiro.
- Patrulha vertical, inverter também ao encontrar um asteroide.
- Escolher a quantidade de patrulheiros na Nova Missão.
