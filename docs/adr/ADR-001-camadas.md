# ADR-001: Camadas e regra de dependência

- Status: aceita
- Data: 19/11/2026

## Contexto

Na Fase 0, `Main` lê o teclado, desenha, aplica as regras e grava o ranking. O projeto vai trocar a interface três vezes (console, desktop libGDX, Android) e ganhar um servidor. Se as regras ficarem presas à interface, cada troca exige reescrever o jogo.

## Decisão

Organizar o código em quatro pacotes sob `br.edu.unifor.missaomarte`:

- `domain`: entidades e regras (Java puro).
- `application`: casos de uso (`Partida`, `MissaoFactory`, `ServicoRanking`) e portas (`RepositorioRanking`).
- `infrastructure`: implementações técnicas das portas (arquivo JSON).
- `console`: entrada e saída de texto.

`domain` e `application` não importam `console`, `infrastructure` nem bibliotecas de interface. `Main` é o único lugar que conhece todas as implementações concretas.

A `Partida` não imprime nada: devolve um `ResultadoTurno` com eventos, e cada interface decide como mostrá-los.

## Consequências

- `domain` e `application` vão inteiros para o módulo `core` na Fase 3, sem alteração.
- Todas as regras são testáveis sem teclado, tela ou arquivo.
- A regra é verificada automaticamente por `ArquiteturaTest`.
- Há mais classes que na Fase 0, e mensagens de tela ficam separadas das regras que as geram (`NarradorEventos`).
