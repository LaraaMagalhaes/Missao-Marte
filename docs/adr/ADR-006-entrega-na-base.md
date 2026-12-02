# ADR-006: Entrega na plataforma, capacidade por dificuldade e colisão com penalidade

- Status: aceita (substitui em parte o ADR-002)
- Data: 02/12/2026

## Contexto

O ADR-002 decidiu seguir as regras da Fase 0 ao pé da letra. Revendo o enunciado da Fase 1 do professor (`fase-01-enunciado.md`, seção 4.3, "Regras de jogo que devem ser preservadas e coerentes"), a equipe encontrou exigências que a Fase 0 não cumpre:

- "Ao chegar na base com passageiros a bordo, eles desembarcam e a capacidade da nave é liberada."
- "A vitória só ocorre quando todos os passageiros forem entregues na base."
- "Os indicadores exibidos ao jogador fecham entre si: a bordo + entregues + restantes no mapa = total de passageiros."
- "A capacidade da nave é coerente com a quantidade de passageiros da dificuldade escolhida."
- O roteiro de testes do mesmo enunciado pede "colidir com um perigo e verificar perda de vida e de pontos".

Na Fase 0 a nave tem capacidade 5, nunca menor que a quantidade de passageiros, não existe desembarque, a vitória é "todos a bordo e nave em (0,0)" e a colisão tira só a vida.

## Decisão

A partir da Fase 1, e por consequência nas Fases 2 e 3, que copiam o mesmo código:

| Regra | Fase 0 | A partir da Fase 1 |
| --- | --- | --- |
| Capacidade da nave | 5 em todas as dificuldades | fácil 4, médio 3, difícil 2 (`Dificuldade.capacidadeNave()`) |
| Nave na plataforma (0,0) com passageiros | nada acontece | todos desembarcam automaticamente, a capacidade é liberada e eles contam como entregues (`Missao.desembarcarNaPlataforma()`) |
| Vitória | ninguém na superfície e nave em (0,0) | todos os passageiros entregues (`Missao.todosEntregues()`) |
| Colisão | −1 vida | −1 vida e −5 pontos (`Partida.PENALIDADE_COLISAO`) |
| Indicadores | a bordo e restantes | a bordo, entregues e restantes, que somam o total |

Ordem do turno: ação do jogador → desembarque na plataforma → movimento dos inimigos → colisão → pontuação zerada → objetivo.

Continuam como na Fase 0: pontuação inicial (30/20/45), pontos por passageiro (10/15/20), quantidades de passageiros e perigos, −1 por movimento (inclusive contra a borda), pontos somados no embarque, perigo que continua no lugar após a colisão, aviso "retorne à plataforma" quando não há mais ninguém na superfície, Top 5 local e formato do `ranking.json`.

## Alternativas consideradas

- **Manter a Fase 0 sem mudança** (decisão anterior): contraria a seção 4.3 do enunciado da Fase 1.
- **Adotar todos os números da versão do professor** (100/70/45 pontos, até 8 passageiros, perigo removido na colisão): mudaria muito mais do que o enunciado pede e afastaria o jogo da versão-base que a equipe documentou e testou.

## Consequências

- No fácil (4 passageiros, capacidade 4) a partida continua com uma viagem só, como na Fase 0. No médio são pelo menos 2 viagens e no difícil, 3 (`Dificuldade.viagensNecessarias()`), o que torna as dificuldades maiores mais estratégicas.
- Parado sobre um asteroide, a nave perde 1 vida e 5 pontos por turno.
- `ResumoPartida.passageirosResgatados` passa a ser o número de entregues.
- Novo evento `PASSAGEIROS_ENTREGUES`; o console mostra "Entregues: e/t" na linha de status.
- Testes ajustados (capacidade e pontos após colisão) e 9 testes novos na Fase 2; os mesmos vão para o `core` da Fase 3.
- Um `ranking.json` antigo continua legível: o formato não mudou.
