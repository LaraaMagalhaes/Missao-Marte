# ADR-002: Preservar as regras da Fase 0

- Status: substituída em parte pelo [ADR-006](ADR-006-entrega-na-base.md) (capacidade, entrega na plataforma, vitória e colisão)
- Data: 19/11/2026

## Contexto

O enunciado pede refatorar "preservando as regras e o comportamento observável do jogo". Os materiais de referência divergem: o tutorial SOLID e as fases seguintes do professor usam outras pontuações e outras regras de colisão e de objetivo (ver tabela em `fase-0-comportamento.md`).

## Decisão

Seguir as regras da Fase 0 (`fase-0-oopuro`), que é a versão-base indicada no enunciado, inclusive em detalhes pouco intuitivos:

- o movimento bloqueado pela borda também custa 1 ponto;
- o asteroide continua no lugar depois da colisão;
- `c` sem passageiro também é um turno (inimigos andam).

Corrigir apenas defeitos que travam ou quebram o jogo, todos registrados em `fase-0-comportamento.md`:

- mapa pequeno demais para a dificuldade (laço infinito) → tamanho ampliado com aviso;
- tamanho acima de 50 → limitado a 50 com aviso;
- menu que só aparecia depois de uma linha digitada;
- leitor de `ranking.json` que quebrava com vírgulas no nome (o formato do arquivo foi mantido).

## Consequências

- Os testes de `PartidaTest`, `DificuldadeTest`, `MissaoFactoryTest` e `SimbolosConsoleTest` fixam esses valores e servem de regressão para as Fases 3 a 7.
- Um `ranking.json` gravado pela Fase 0 continua legível.
- Qualquer mudança de regra futura (por exemplo, na Fase 7) precisa de um novo ADR e de testes atualizados.
