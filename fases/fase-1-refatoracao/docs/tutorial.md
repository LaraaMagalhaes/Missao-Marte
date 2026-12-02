# Fase 1 — Tutorial da refatoração arquitetural

Registro técnico da Fase 1: como o `Main.java` de 569 linhas da Fase 0 virou um projeto em camadas (`domain`, `application`, `console`, `infrastructure`), quais princípios e padrões foram aplicados e como o resultado foi validado. Todas as saídas da seção 7 foram produzidas por este código, compilado com `build.ps1`/`build.sh` (JDK 17.0.12).

Documentos de apoio, na raiz do repositório: [`docs/fase-0-comportamento.md`](../../../docs/fase-0-comportamento.md) (regras da versão-base), [`docs/arquitetura.md`](../../../docs/arquitetura.md) (visão geral) e [`docs/adr/`](../../../docs/adr) (decisões).

## 1. O que foi feito na migração

### Problemas encontrados no código original

| Trecho da Fase 0 | Problema |
| --- | --- |
| `Main.main` e `Main.jogarPartida` (≈200 linhas) | Leitura do teclado, regras do turno, pontuação, vitória e derrota misturadas no mesmo laço |
| `Main.definirPontuacaoInicial` e `Main.criarNovaMissao` | Os parâmetros de cada dificuldade ficam em `switch` e `if` separados; mudar uma dificuldade exige editar dois lugares |
| `Main.criarNovaMissao` e `Main.posicaoOcupada` | Criação do cenário dentro do fluxo de tela; o sorteio usa um `Random` criado no `main`, impossível de controlar em teste |
| `Main.desenharMapa` | `instanceof Engenheiro` / `Astronauta` para escolher o símbolo; símbolos escritos como texto fixo |
| `Main.jogarPartida` (`char cmd`) | O comando digitado chega cru à regra (`if (cmd == 'w' ...)`) |
| `Main.loadRanking`, `saveRanking`, `parseRankingJson` | Persistência no meio do fluxo, sem interface; o leitor divide o JSON por vírgula e quebra com nomes como "Ana, a 1ª" |
| `Main.isTopScore` e o `stream` em `jogarPartida` | Regra do Top 5 escondida no código de tela |
| `Inimigo.mover(Random, minX, ...)` | O movimento sorteado está fixo dentro da entidade; um novo tipo de inimigo exigiria mexer nela |
| `Main.lerTamanhoMapa` | Tamanho 1 no médio ou difícil não comporta os elementos: o sorteio entra em laço infinito |
| laço do menu (`hasNextLine()` antes do menu) | O menu só aparece depois que o jogador digita algo |

### Passo a passo

1. **Registrar o comportamento** jogando a Fase 0 e lendo o código ([`fase-0-comportamento.md`](../../../docs/fase-0-comportamento.md)): cada regra virou um item de regressão.
2. **Criar o pacote** `br.edu.unifor.missaomarte` e as quatro camadas.
3. **Domínio primeiro:** `Posicao` e `Mapa` (valores imutáveis), `Nave`, `Passageiro` e subclasses, `Perigo`, `Asteroide`, `Inimigo` com `EstrategiaMovimento`, `Missao` validando o cenário, `Dificuldade` como tabela única.
4. **Aplicação:** `Comando` (enum), `Partida.executar(Comando)` devolvendo `ResultadoTurno` com eventos, `MissaoFactory` com `Random` injetado, porta `RepositorioRanking` e `ServicoRanking` com a regra do Top 5.
5. **Infraestrutura:** `RepositorioRankingJson` com leitor JSON completo (mesmo formato de arquivo).
6. **Console:** `Terminal` (entrada e saída), `InterpretadorComandos`, `RenderizadorMapa`, `SimbolosConsole`, `NarradorEventos` e `JogoConsole` (menu e fluxo).
7. **`Main` vira composition root:** só escolhe implementações e chama `JogoConsole.executar()`.
8. **Script de build** `build.ps1` / `build.sh`.
9. **Revisão das regras contra o enunciado** (seção 4.3): entrada na base com desembarque, vitória por entrega, capacidade por dificuldade e colisão com perda de pontos ([ADR-006](../../../docs/adr/ADR-006-entrega-na-base.md)), em três commits separados.
10. **Roteiro de validação** (seção 7).

### Responsabilidade → onde estava → onde ficou

| Responsabilidade | Fase 0 | Fase 1 |
| --- | --- | --- |
| Ler teclado, menu e perguntas | `Main.main`, `Main.lerLinha` | `console.JogoConsole`, `console.Terminal` |
| Traduzir `w/a/s/d/c/q` | `Main.jogarPartida` (`char cmd`) | `console.InterpretadorComandos` → `application.Comando` |
| Regras do turno | `Main.jogarPartida` | `application.Partida.executar` |
| Desembarque na base | não existia | `domain.Missao.desembarcarNaPlataforma`, chamado por `Partida` |
| Pontuação inicial, quantidades, capacidade | `Main.definirPontuacaoInicial`, `Main.criarNovaMissao` | `domain.Dificuldade` (uma tabela) |
| Criação do cenário | `Main.criarNovaMissao`, `Main.posicaoOcupada` | `application.MissaoFactory` |
| Validação do cenário (sem sobreposição) | só no sorteio | construtor de `domain.Missao` |
| Movimento do inimigo | `Inimigo.mover(Random, ...)` | `domain.EstrategiaMovimento` / `MovimentoAleatorio` |
| Desenho do mapa e legenda | `Main.desenharMapa` (`instanceof`) | `console.RenderizadorMapa`, `console.SimbolosConsole` |
| Mensagens do turno | `printf` no meio das regras | `application.EventoPartida` + `console.NarradorEventos` |
| Regra do Top 5 | `Main.isTopScore` | `application.ranking.ServicoRanking` |
| Arquivo `ranking.json` | `Main.loadRanking`, `saveRanking`, `parseRankingJson` | `infrastructure.ranking.RepositorioRankingJson`, `JsonRanking` |
| Montar as dependências | misturado ao fluxo | `Main` |

### Bugs e inconsistências corrigidos

| Problema | Como apareceu | Correção |
| --- | --- | --- |
| Laço infinito com mapa pequeno | Fase 0, tamanho 1 no difícil: o jogo trava | `MissaoFactory.raioMinimo`; o console amplia o mapa com aviso (sessão B, seção 7) |
| Tamanho enorme estoura a conta da área | tamanho muito grande lança exceção | limite de 50 (`Mapa.RAIO_MAXIMO`) com aviso |
| Menu invisível | o menu só aparecia depois de uma linha digitada | o menu é impresso antes da leitura |
| Nome com vírgula corrompe o ranking | leitor que divide o texto por vírgula | leitor JSON completo, mesmo formato de arquivo |
| Indicadores não fechavam com o total | a Fase 0 não tem "entregues"; a vitória era "todos a bordo e nave em (0,0)" | desembarque na plataforma e indicador "Entregues: e/t" (ADR-006) |
| Capacidade incoerente | capacidade 5 em todas as dificuldades, nunca menor que o número de passageiros | fácil 4, médio 3, difícil 2 (ADR-006) |
| Colisão sem custo em pontos | o roteiro do enunciado pede perda de vida e de pontos | `Partida.PENALIDADE_COLISAO = 5` (ADR-006) |

Mudanças em relação à Fase 0 que **não** são correções: a linha de status ganhou "Entregues"; as mensagens de nave cheia e de entrega são novas; o resto (símbolos, mapa, Top 5, formato do arquivo) é igual.

## 2. SOLID

| Princípio | Classes | Como foi aplicado | Limite |
| --- | --- | --- | --- |
| **SRP** | `Partida`, `ServicoRanking`, `RepositorioRankingJson`, `RenderizadorMapa`, `InterpretadorComandos` | Cada classe tem um único motivo para mudar: regra do turno, regra do Top 5, formato do arquivo, aparência do mapa, teclas | `JogoConsole` ainda concentra menu, perguntas e laço da partida |
| **OCP** | `EstrategiaMovimento`, `Passageiro`, `RepositorioRanking` | Um novo tipo de inimigo, de passageiro ou de armazenamento entra como classe nova, sem editar `Inimigo`, `Partida` ou `ServicoRanking` | Um novo passageiro também exige um valor em `TipoElemento` e um símbolo em `SimbolosConsole` (decisão consciente, ADR-003); uma nova dificuldade exige editar o enum |
| **LSP** | `Professor`, `Engenheiro`, `Astronauta`; implementações de `EstrategiaMovimento` | `Partida.embarcar` usa `Passageiro.pontuacao()` sem saber a subclasse; `Inimigo.mover` recusa uma estratégia que devolve posição fora do mapa, protegendo o contrato | — |
| **ISP** | `ElementoMapa`, `Perigo`, `EstrategiaMovimento`, `RepositorioRanking` | Interfaces pequenas: quem desenha só precisa de `posicao()` e `tipo()`; a estratégia tem um método | `RepositorioRanking.limpar()` não é usado pelo fluxo da partida |
| **DIP** | `ServicoRanking` → `RepositorioRanking`; `Partida` → `Clock`; `MissaoFactory` → `Random` | As regras recebem abstrações pelo construtor; `Main` escolhe as implementações concretas | `MissaoFactory` instancia `MovimentoAleatorio` diretamente |

## 3. GRASP

| Padrão | Classe e método | Por que essa classe recebeu a responsabilidade |
| --- | --- | --- |
| **Controller** | `Partida.executar(Comando)` | É o primeiro objeto fora da interface que recebe a ação do jogador e coordena o turno; o mesmo método serve ao console e às telas libGDX |
| **Information Expert** | `Missao.naveAtingidaPorPerigo()`, `Missao.desembarcarNaPlataforma()`, `Nave.mover()`, `Mapa.contem()` | Cada pergunta é respondida por quem tem os dados: a missão conhece perigos, plataforma e passageiros; a nave, a própria posição; o mapa, os limites |
| **Creator** | `MissaoFactory.criar()` | Tem os dados de inicialização (dificuldade, mapa, sorteio) para criar nave, passageiros e perigos |
| **Polymorphism** | `Passageiro.pontuacao()`, `EstrategiaMovimento.proximaPosicao()`, `ElementoMapa.tipo()` | Cada subtipo responde do seu jeito, o que substitui `instanceof` e `switch` por classe |
| **Pure Fabrication** | `ServicoRanking`, `RenderizadorMapa`, `InterpretadorComandos`, `NarradorEventos` | Não existem no "mundo do jogo"; foram criadas para manter coesão e tirar responsabilidade das entidades |
| **Indirection / Protected Variations** | `RepositorioRanking`, `EventoPartida` | Isolam a regra de onde o ranking é guardado e de como o resultado é mostrado: a Fase 3 trocou o console por telas sem tocar em `Partida` |
| **Low Coupling / High Cohesion** | regra de dependência entre camadas | `domain` não conhece nada além de Java; `application` só conhece `domain` |

## 4. Padrões de projeto

### Strategy (GoF): movimento do inimigo

Problema: na Fase 0 o sorteio do movimento estava fixo em `Inimigo.mover`. Um inimigo com outro comportamento exigiria um `if` dentro da entidade.

Participantes: `EstrategiaMovimento` (estratégia), `MovimentoAleatorio` (estratégia concreta), `Inimigo` (contexto).

```java
// Antes (Fase 0, Inimigo.java)
public void mover(Random random, int minX, int maxX, int minY, int maxY) {
    int direcao = random.nextInt(4);
    switch (direcao) {
        case 0: if (x < maxX) x++; break;
        // ...
    }
}

// Depois (Fase 1)
public final class Inimigo implements Perigo {
    private final EstrategiaMovimento estrategia;
    public void mover(Mapa mapa) {
        Posicao proxima = estrategia.proximaPosicao(posicao, mapa);
        // ...valida e move
    }
}
```

Segue o padrão: a estratégia é uma interface com implementações trocáveis, escolhida por quem cria o inimigo. É o ponto de extensão previsto para a Fase 7.

### Repository / Ports and Adapters: ranking

Problema: `Main` lia e gravava o arquivo diretamente, e a regra do Top 5 dependia do formato.

Participantes: `RepositorioRanking` (porta, em `application`), `RepositorioRankingJson` (adaptador, em `infrastructure`), `ServicoRanking` (usa a porta).

```java
// Antes (Fase 0, Main.java)
List<RankingEntry> ranking = loadRanking(RANKING_PATH);
// ...
saveRanking(RANKING_PATH, rankingFiltrado);

// Depois (Fase 1)
public interface RepositorioRanking {
    List<RegistroRanking> carregar();
    void salvar(List<RegistroRanking> registros);
    void limpar();
}
RepositorioRanking repositorio = new RepositorioRankingJson(arquivoRanking); // em Main
```

Segue o padrão: a regra conhece só a interface; os testes usam `RepositorioRankingEmMemoria` (Fase 2), e o servidor da Fase 5 será outro adaptador.

### Outros

| Padrão | Onde | Avaliação |
| --- | --- | --- |
| Injeção de dependência pelo construtor | `Main` monta `ServicoRanking`, `MissaoFactory`, `Terminal` e `JogoConsole` | Segue, sem framework |
| Value Object | `Posicao`, `Mapa`, `RegistroRanking`, `ResumoPartida` (`record`) | Segue: imutáveis, comparados por conteúdo |
| Fábrica simples | `MissaoFactory` | **Não** é o Factory Method do GoF: não há subclasses decidindo o produto, é uma classe que concentra a criação |
| Tabela de configuração | `Dificuldade` (enum com parâmetros) | **Não** é Strategy: não há comportamento trocável, só números |

## 5. Diagramas

### Antes

```mermaid
flowchart LR
    Teclado([Scanner]) --> Main
    Main --> Tela([System.out])
    Main --> Arquivo[(ranking.json)]
    Main --> Missao
    Main --> Nave
    Main --> Passageiro
    Main --> Asteroide
    Main --> Inimigo
    Missao --> Nave
```

### Depois: dependências entre camadas

```mermaid
flowchart TB
    Main --> console
    Main --> infrastructure
    console --> application
    console --> domain
    application --> domain
    infrastructure -. implementa RepositorioRanking .-> application
```

`domain` e `application` não importam `console` nem `infrastructure`; isso é verificado automaticamente pelo `ArquiteturaTest` a partir da Fase 2.

### Domínio

```mermaid
classDiagram
    class ElementoMapa {
        <<interface>>
        +posicao() Posicao
        +tipo() TipoElemento
    }
    class Perigo {
        <<interface>>
        +atinge(Posicao) boolean
    }
    class EstrategiaMovimento {
        <<interface>>
        +proximaPosicao(Posicao, Mapa) Posicao
    }
    class Passageiro {
        <<abstract>>
        +nome() String
        +pontuacao() int
    }
    class Missao {
        +desembarcarNaPlataforma() List
        +todosEntregues() boolean
        +naveAtingidaPorPerigo() boolean
    }
    ElementoMapa <|-- Perigo
    ElementoMapa <|.. Passageiro
    ElementoMapa <|.. Nave
    ElementoMapa <|.. PlataformaPouso
    Passageiro <|-- Professor
    Passageiro <|-- Engenheiro
    Passageiro <|-- Astronauta
    Perigo <|.. Asteroide
    Perigo <|.. Inimigo
    Inimigo --> EstrategiaMovimento
    EstrategiaMovimento <|.. MovimentoAleatorio
    Missao --> Mapa
    Missao --> Nave
    Missao --> PlataformaPouso
    Missao --> "*" Passageiro : superfície / entregues
    Missao --> "*" Asteroide
    Missao --> "*" Inimigo
    Nave --> "*" Passageiro : a bordo
```

### Símbolos e legenda

O enunciado pede que cada elemento informe a própria posição e o próprio símbolo, com a legenda montada a partir das entidades. Aqui cada elemento informa `posicao()` e `tipo()` (`TipoElemento`), e o console traduz o tipo em símbolo em um único lugar (`SimbolosConsole.de`, `switch` sem `default`), montando a legenda com `TipoElemento.values()`. Não há símbolo escrito como texto fixo no desenho nem `instanceof`. O símbolo não fica na entidade porque ele é um detalhe do console: na Fase 3 o mesmo `tipo()` vira letra e cor (`AparenciaElemento`), e na Fase 4, imagem. Decisão registrada no [ADR-003](../../../docs/adr/ADR-003-tipo-no-dominio-aparencia-na-interface.md).

## 6. Limitações conhecidas

1. **`JogoConsole` ainda faz muito:** menu, perguntas e laço da partida. Separar um `FluxoMenu` e um `FluxoPartida` deixaria cada parte testável isoladamente.
2. **`Partida.missao()` devolve a `Missao` real:** o renderizador só lê, mas poderia chamar `nave().mover()`. Uma interface somente leitura (`VisaoMissao`) evitaria isso.
3. **`MissaoFactory` decide que todo inimigo usa `MovimentoAleatorio`:** na Fase 7 a estratégia por dificuldade deve vir de um parâmetro ou tabela.
4. **`EventoPartida` com campos opcionais:** `passageiro` e `valor` mudam de sentido conforme o tipo. Subtipos (`sealed interface`) deixariam isso explícito.
5. **Sorteio por tentativa:** `MissaoFactory` sorteia até achar célula livre; funciona porque `comporta()` garante espaço, mas fica lento com o mapa quase cheio. Sortear de uma lista de células livres resolveria.
6. **Fase 1 sem testes automatizados:** a validação é o roteiro abaixo. Os testes JUnit entram na Fase 2 (85 testes sobre o mesmo código).

## 7. Como executar e testar

```powershell
.\build.ps1 -Run                                         # joga
java "-Dmissaomarte.semente=3" -cp out br.edu.unifor.missaomarte.Main   # cenário repetível
```

O roteiro foi executado em 02/12/2026 com entrada roteirizada (um comando por linha) em três sessões, cada uma com uma semente, para que o cenário e os inimigos sejam sempre os mesmos.

| Sessão | Semente | Entrada |
| --- | --- | --- |
| A | 3 | `9`, `2`, `1`, Lara, `medio`, `4`, Enter, comandos `d w w c d w w c s s s s s s s c a a w w w a a a c d d s s s c d w w w`, `2`, `3`, `n`, `3`, `s`, `2`, `4` |
| B | 1 | `1`, Bia, `facil`, `3`, Enter, comandos `s s s d w w c d d s s c a a w a a a w w w w w c a s c d d d s s`, `1`, Caio, `dificil`, `1`, Enter, `x`, `c`, `q`, `1`, Davi, `facil`, `5`, Enter, `d`, fim da entrada |
| C | 12 | `1`, Eva, `dificil`, `4`, Enter, comandos `s c a c d w d d d s s s c a a a a a a c d d d w w w d d d d w w w c a a a a s s s`, `4` |

| # | Passo do enunciado | Resultado (saída real) |
| --- | --- | --- |
| 1 | Menu: opções válidas e uma inválida | A: `9` → "Opção inválida. Tente novamente."; `2` → "Nenhum registro encontrado. Seja o primeiro a jogar!"; `4` → "Obrigado por jogar a Missão Marte Unifor!" |
| 2 | Fácil, médio e difícil: indicadores fecham com o total | B (fácil): `A bordo: 0/4 \| Entregues: 0/4 \| Restantes: 4`. A (médio): `A bordo: 3/3 \| Entregues: 0/5 \| Restantes: 2` e, após a entrega, `A bordo: 0/3 \| Entregues: 3/5 \| Restantes: 2`. C (difícil): `A bordo: 2/2 \| Entregues: 0/5 \| Restantes: 3` e depois `A bordo: 0/2 \| Entregues: 2/5 \| Restantes: 3`. Em todas as linhas, a bordo + entregues + restantes = total |
| 3 | Embarcar com e sem passageiro | A: "Passageiro Dr. Silva embarcado com sucesso! +10 pontos!". B (difícil): `c` numa célula vazia → "Nenhum passageiro nesta posição." |
| 4 | Levar passageiros à base: desembarque e vitória | A (médio, capacidade 3): "Plataforma alcançada! 3 passageiro(s) desembarcado(s) em segurança." e, na segunda viagem, "... 2 passageiro(s) ...", seguido de "🚀 DECOLAGEM AUTORIZADA!", "Pontuação Final: 60 pontos", "Passageiros Resgatados: 5". C (difícil, capacidade 2): três entregas, de 2, 2 e 1 passageiros, e 79 pontos |
| 5 | Colidir: perda de vida e de pontos | B: em (0,2) com 28 pontos e 3 vidas, o próximo movimento leva ao asteroide → "Alerta! Colisão detectada! -5 pontos. Vidas restantes: 2" e a linha seguinte mostra `Pontos: 22 \| Vidas: 2` (−1 do movimento, −5 da colisão). A partida segue e termina em vitória com 47 pontos |
| 6 | Vitória grava no ranking e consulta | A: "Parabéns! Você entrou para o Top 5 de pilotos!" e, na opção 2, "1. Lara - 60 pts \| Dificuldade: Médio \| Coletados: 5 \| Tempo: 0s \| 2026-12-02 00:33:51" (tempo 0 s porque a entrada chega toda de uma vez) |
| 7 | Limpar ranking | A: `3` + `n` → "Operação cancelada."; `3` + `s` → "Ranking resetado com sucesso!"; `2` → ranking vazio de novo |
| 8 | Encerrar com `q` e com fim da entrada | B: `x` → "Comando inválido." (não gasta turno); `q` → "Missão abortada pelo piloto."; fim da entrada no meio da partida → "Entrada encerrada. Missão abortada." e depois "Entrada encerrada. Obrigado por jogar!" |
| extra | Mapa pequeno demais | B: difícil com tamanho 1 → "Mapa pequeno demais para a dificuldade Difícil; usando tamanho 2." |
