# Fase 0 — Console original

Ponto de partida do projeto: o jogo em modo texto, com todo o fluxo em uma classe `Main` no pacote padrão.

## Origem e crédito

O código de `src/` é a versão-base fornecida pela disciplina (Projeto de Arquitetura de Sistemas — T200, Unifor), de autoria do professor, e **não foi escrito pela equipe**. Ele está aqui sem nenhuma alteração, porque o enunciado pede para preservar a versão inicial e é a partir dela que as fases seguintes foram refatoradas.

- Origem: [marcelobezerra-dotcom/T200-ProjArqSist — `exercicio10/fases/fase-0-oopuro`](https://github.com/marcelobezerra-dotcom/T200-ProjArqSist/tree/main/missaoMarteUnifor/projetoExtensaoFinal/exercicio10/fases/fase-0-oopuro), commit `e25c1bd` (31/10/2026).
- Os 10 arquivos `.java` são idênticos aos da origem (conferido por SHA-1).
- Apenas os scripts `build.ps1` e `build.sh` e este README foram escritos pela equipe.

## Executar

Requer JDK 17 no `PATH`.

```powershell
.\build.ps1          # compila em out\
.\build.ps1 -Run     # compila e joga
```

No Linux ou macOS: `./build.sh` e `./build.sh --run`. O `ranking.json` é criado nesta pasta.

## Estrutura

```text
src/
├── Main.java          569 linhas: menu, leitura do teclado, desenho do mapa, regras do turno,
│                      criação do cenário e leitura/gravação do ranking.json
├── Missao.java        listas de passageiros, asteroides e inimigos; colisão e embarque
├── Nave.java          posição, vidas, capacidade e passageiros a bordo
├── Passageiro.java    base dos passageiros (Professor, Engenheiro, Astronauta)
├── Asteroide.java, Inimigo.java
└── Dificuldade.java   enum FACIL, MEDIO, DIFICIL
```

## O que foi registrado a partir desta versão

- Regras, mensagens, formato do ranking e defeitos encontrados: [`docs/fase-0-comportamento.md`](../../docs/fase-0-comportamento.md).
- Responsabilidades e acoplamentos de `Main`, com o diagrama "antes": [`docs/arquitetura.md`](../../docs/arquitetura.md).
- As regras que mudaram a partir da Fase 1, por exigência do enunciado da refatoração: [ADR-006](../../docs/adr/ADR-006-entrega-na-base.md).
