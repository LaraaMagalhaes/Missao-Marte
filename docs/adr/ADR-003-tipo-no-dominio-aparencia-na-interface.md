# ADR-003: O domínio informa o tipo; a interface decide a aparência

- Status: aceita
- Data: 19/11/2026

## Contexto

A Fase 0 escolhe o símbolo de cada passageiro com `instanceof` dentro de `Main`. Uma alternativa comum é cada entidade devolver o próprio caractere (`getSimbolo()`). Isso resolve o `instanceof`, mas coloca no domínio um detalhe do console, que não serve para a versão gráfica (sprites) nem para o Android.

## Decisão

Cada elemento do mapa implementa `ElementoMapa` e informa `posicao()` e `tipo()`, onde `tipo()` é um valor de `TipoElemento`. Cada interface mapeia o tipo para a sua aparência:

- console: `SimbolosConsole.de(tipo)` devolve o caractere; a legenda é montada percorrendo `TipoElemento.values()`;
- libGDX (Fase 3): `AparenciaElemento.simbolo(tipo)` e `AparenciaElemento.cor(tipo)`, também sem `default`; na Fase 4, a textura de cada tipo (ver ADR-005).

O `switch` de `SimbolosConsole` não tem `default`. Se alguém criar um novo `TipoElemento`, o compilador acusa o caso que falta.

## Consequências

- O domínio continua sem nenhum detalhe de apresentação.
- Não existe `instanceof` no desenho.
- Um novo tipo de passageiro exige: a subclasse, um valor em `TipoElemento` e a aparência em cada interface. O compilador aponta os pontos a completar.
