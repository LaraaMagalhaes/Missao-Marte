# Fase 2 — Tutorial da migração para Gradle

Registro técnico da Fase 2: o que mudou no build, por que cada linha do `build.gradle` existe, como os testes estão organizados e o que foi conferido. Todos os comandos e saídas deste documento foram executados neste projeto, no Windows 11 com JDK 17.0.12.

## 1. Estado de origem e destino

### Antes (Fase 1)

- Compilação manual por script: `build.ps1` (Windows) e `build.sh` (Linux/macOS) chamam `javac --release 17 -encoding UTF-8 -d out` sobre todos os `.java` de `src/`.
- 39 arquivos `.java` em `src/br/edu/unifor/missaomarte/`, sem nenhuma biblioteca externa.
- Nenhum teste automatizado: a validação era o roteiro manual do README da Fase 1.
- Cada pessoa precisava saber a linha de comando do `javac` e do `java` de cor.

### Depois (Fase 2)

```text
fase-2-gradle/
├── settings.gradle          nome do projeto (missao-marte)
├── build.gradle             plugins, dependências e configuração das tasks
├── gradlew, gradlew.bat     scripts do wrapper
├── gradle/wrapper/          gradle-wrapper.jar e gradle-wrapper.properties (8.7)
├── .gitignore               build/, .gradle/, bin/, out/, ranking.json
├── docs/tutorial.md         este documento
└── src/
    ├── main/java/...        os mesmos 39 arquivos da Fase 1, sem edição
    └── test/java/...        16 classes de teste JUnit 5 + 3 classes de apoio
```

Um único comando compila, testa e empacota: `.\gradlew.bat clean build`.

### Equivalências

| Fase 1 | Fase 2 (Gradle) |
| --- | --- |
| `.\build.ps1` | `.\gradlew.bat build` |
| `.\build.ps1 -Run` | `.\gradlew.bat run --console=plain` |
| `src/br/...` | `src/main/java/br/...` |
| pasta `out/` | pasta `build/` (`build/classes/java/main`) |
| `javac --release 17` | `options.release = 17` |
| `javac -encoding UTF-8` | `options.encoding = 'UTF-8'` |
| `java -Dfile.encoding=UTF-8 ...` | `applicationDefaultJvmArgs` |
| roteiro manual de validação | `.\gradlew.bat test` (85 testes) + roteiro manual |
| apagar `out/` à mão | `.\gradlew.bat clean` |
| apagar `ranking.json` à mão | `.\gradlew.bat limparRanking` (task própria) |
| não havia | `installDist` e `distZip`: jogo empacotado com script de execução |

## 2. Conceitos de Gradle aplicados

### Tasks e o grafo (DAG)

Uma task é uma unidade de trabalho (compilar, testar, gerar jar). Cada task declara de quais outras depende, e o Gradle monta com isso um grafo dirigido e sem ciclos: ao pedir uma task, ele roda antes tudo de que ela depende, uma vez só, e pula o que já está atualizado (`UP-TO-DATE`).

Cadeia real disparada por `build` neste projeto, obtida com `.\gradlew.bat build --dry-run`:

```text
:compileJava → :processResources → :classes → :jar → :startScripts → :distTar → :distZip → :assemble
:compileTestJava → :processTestResources → :testClasses → :test → :check
:assemble + :check → :build
```

`build` não faz nada sozinho: ele só agrupa `assemble` (gerar os artefatos) e `check` (verificar, ou seja, rodar os testes).

### Plugin `application`

```groovy
plugins {
    id 'application'
}

application {
    mainClass = 'br.edu.unifor.missaomarte.Main'
    applicationDefaultJvmArgs = ['-Dfile.encoding=UTF-8', '-Dstdout.encoding=UTF-8']
}
```

O plugin `application` aplica o plugin `java` (compilação, `jar`, `test`) e acrescenta:

| Task | O que faz |
| --- | --- |
| `run` | executa `mainClass` com o classpath do projeto |
| `startScripts` | gera `bin/missao-marte` e `bin/missao-marte.bat` |
| `installDist` | monta o jogo pronto para uso em `build/install/missao-marte/` |
| `distZip`, `distTar` | empacotam a mesma estrutura em `.zip` e `.tar` |

### Escopos de dependência

```groovy
dependencies {
    testImplementation platform('org.junit:junit-bom:5.10.2')
    testImplementation 'org.junit.jupiter:junit-jupiter'
    testRuntimeOnly 'org.junit.platform:junit-platform-launcher'
}
```

| Escopo | Visível em | Uso aqui |
| --- | --- | --- |
| `implementation` | compilação e execução do jogo | nenhum: o jogo não usa bibliotecas |
| `testImplementation` | compilação e execução dos testes | JUnit Jupiter (`@Test`, `@TempDir`, `assertEquals`...) |
| `testRuntimeOnly` | só execução dos testes | `junit-platform-launcher`, que o Gradle usa para disparar o JUnit |

O `platform(...)` importa o BOM do JUnit: ele fixa a versão 5.10.2 para todos os artefatos do JUnit, então as linhas seguintes não repetem versão. Conferência com `.\gradlew.bat dependencies`:

- `runtimeClasspath` (o que o jogo leva para rodar): `No dependencies`.
- `testRuntimeClasspath`: `junit-jupiter`, `junit-jupiter-api`, `junit-jupiter-engine`, `junit-jupiter-params`, `junit-platform-launcher`, `opentest4j`, todos na versão do BOM.

### Wrapper

O wrapper é um pequeno programa (`gradle/wrapper/gradle-wrapper.jar`) chamado pelos scripts `gradlew`/`gradlew.bat`. Ele lê a versão em `gradle-wrapper.properties`:

```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.7-bin.zip
```

e baixa essa distribuição para `~/.gradle/wrapper/dists` na primeira execução. Por isso é versionado: quem clona o repositório não precisa instalar o Gradle e todos usam exatamente a mesma versão, inclusive o professor na correção.

### Gradle instalado x Gradle do wrapper

| | Gradle instalado | Gradle do wrapper |
| --- | --- | --- |
| Comando | `gradle` | `.\gradlew.bat` |
| Versão | a que estiver na máquina (aqui: 9.8.2) | a do `gradle-wrapper.properties` (8.7) |
| Uso no projeto | só para gerar o wrapper (`gradle wrapper --gradle-version 8.7`) e para o teste de compatibilidade da seção 5 | todos os comandos do dia a dia |
| Reprodutível | não: muda de máquina para máquina | sim |

Conferência: `.\gradlew.bat --version` mostra `Gradle 8.7` e `JVM: 17.0.12`, mesmo com o 9.8.2 disponível na máquina.

### Ciclo de vida do build

1. **Inicialização**: lê `settings.gradle` e descobre quais projetos fazem parte do build (aqui, um só: `missao-marte`).
2. **Configuração**: executa o `build.gradle`, registra as tasks e monta o grafo. Tudo o que está fora de um `doLast`/ação de task roda nesta fase, mesmo que a task não seja pedida.
3. **Execução**: roda só as tasks pedidas e as que estão antes delas no grafo.

Exemplo do próprio projeto: em `limparRanking`, o caminho do arquivo é resolvido na configuração (`file(System.getProperty(...))`), mas o arquivo só é apagado na execução, e só quando a task é pedida.

### Demais configurações do `build.gradle`

| Configuração | Motivo |
| --- | --- |
| `options.release = 17` | gera bytecode Java 17 e recusa APIs mais novas, mesmo que alguém compile com JDK 21 (equivale a origem e destino 17, e é mais rígido) |
| `options.encoding = 'UTF-8'` | os fontes têm acentos (`"Missão"`, `"Difícil"`); sem isso o `javac` do Windows lê em cp1252 |
| `run { standardInput = System.in }` | o Gradle não liga o teclado ao processo do jogo por padrão; sem isto o `Scanner` recebe fim de entrada e o menu encerra na hora |
| `run { systemProperties ... }` | repassa `-Dmissaomarte.semente` e `-Dmissaomarte.ranking` da linha de comando do Gradle para a JVM do jogo |
| `test { useJUnitPlatform() }` | sem isso a task `test` procura testes do JUnit 4 e não encontra nenhum |
| `testLogging` | mostra cada teste no console (desafio opcional 2) |
| `tasks.register('limparRanking', Delete)` | task própria (desafio opcional 4); separada do `clean` para que limpar o build não apague dados do jogador |

## 3. Passo a passo da migração

1. Copiar os fontes da Fase 1 sem editar, só mudando a pasta:

   ```powershell
   New-Item -ItemType Directory src\main\java, src\test\java
   Copy-Item ..\fase-1-refatoracao\src\* src\main\java -Recurse
   ```

2. Criar `settings.gradle` (`rootProject.name = 'missao-marte'`) e o `build.gradle` da seção 2.
3. Gerar o wrapper com o Gradle instalado, fixando a versão: `gradle wrapper --gradle-version 8.7`.
4. Conferir a versão e a JVM: `.\gradlew.bat --version`.
5. Escrever os testes em `src/test/java`, no mesmo pacote de cada classe testada.
6. `.\gradlew.bat clean build` e `.\gradlew.bat run --console=plain`.
7. Comparar os fontes com a Fase 1 por hash (seção 5).

### Problemas encontrados e como foram resolvidos

| Problema | Causa | Solução |
| --- | --- | --- |
| Nomes dos testes com acento aparecem quebrados no console do Git Bash (`n�o atravessa a borda`) | O processo cliente do Gradle escreve no charset padrão do Windows (cp1252) e o terminal espera UTF-8 | Primeira tentativa na linha de baixo. Solução adotada: consultar o relatório HTML, que sai correto, e, no PowerShell, rodar `chcp 65001` antes |
| Ao tentar forçar UTF-8 no daemon (`gradle.properties` com `org.gradle.jvmargs=-Dfile.encoding=UTF-8`), **todos os testes falharam** com `ClassNotFoundException` | O repositório está dentro de `Minha-Versão`. Com o daemon em UTF-8, o Gradle grava o classpath do processo de teste em UTF-8 e a JVM do Windows o lê no charset nativo; o `ã` do caminho vira outro caractere e nenhuma classe é encontrada | `gradle.properties` removido. O UTF-8 fica só onde é necessário: compilação (`options.encoding`) e JVM do jogo (`applicationDefaultJvmArgs`). Recomendação: clonar o repositório em um caminho sem acentos |
| O Gradle 9.8.2 avisou: *"Properties should be assigned using the 'propName = value' syntax"*, apontando `exceptionFormat 'full'` | A sintaxe de propriedade sem `=` no Groovy DSL foi depreciada no Gradle 9 e será removida no 10 | Trocado por `exceptionFormat = ...TestExceptionFormat.FULL`. O build passou sem avisos nas duas versões |
| Para provar pelo `run` que "uma vitória grava o ranking", era preciso vencer uma partida com entrada roteirizada | O cenário e os inimigos são sorteados | A semente (`-Dmissaomarte.semente=1`) torna o cenário e o movimento dos inimigos fixos; com ela, a sequência de comandos da seção 5 vence sempre |

## 4. Testes

85 testes em 16 classes, todos passando. Não leem teclado, não usam rede e só gravam em pastas temporárias (`@TempDir`). O sorteio é controlado com `Random` de semente fixa e o tempo com `RelogioAjustavel`, um `Clock` de teste.

| Classe de teste | Testes | O que cobre |
| --- | ---: | --- |
| `ArquiteturaTest` | 3 | `domain` depende só de Java e de si mesmo; `application` não conhece console, infraestrutura nem bibliotecas de interface; só o `console` lê o teclado e escreve na tela |
| `domain.PosicaoTest` | 2 | `equals`/`hashCode` por coordenadas; `deslocar` devolve nova instância |
| `domain.MapaTest` | 3 | limites do mapa, raio inválido, sorteio sempre dentro da área |
| `domain.NaveTest` | 7 | posição inicial, movimento, borda, capacidade, desembarque de todos, vidas, lista de bordo imutável |
| `domain.PassageiroTest` | 3 | pontos de cada tipo (10/15/20), nome obrigatório, polimorfismo |
| `domain.DificuldadeTest` | 4 | pontos iniciais 30/20/45, quantidades, capacidade 4/3/2 e viagens necessárias, leitura do texto digitado |
| `domain.MissaoTest` | 11 | validação do cenário, embarque, desembarque dentro e fora da plataforma, superfície + a bordo + entregues = total, colisão com asteroide e inimigo, estratégia de movimento |
| `domain.MovimentoAleatorioTest` | 2 | ordem do sorteio igual à da Fase 0; inimigo fica parado quando a direção sorteada sai do mapa |
| `application.PartidaTest` | 16 | custo do movimento (inclusive contra a borda), embarque, nave cheia, colisão (−1 vida e −5 pontos), colisão que zera a pontuação, derrota por vidas e por pontos, entrega parcial sem vitória e segunda viagem, vitória só com todos entregues, plataforma vazia sem evento, abortar, duração |
| `application.MissaoFactoryTest` | 7 | quantidades por dificuldade, capacidade da nave por dificuldade, nenhuma célula repetida, mesma semente = mesmo cenário, mapa pequeno |
| `application.ranking.ServicoRankingTest` | 6 | só vitórias, Top 5, empate com o 5º não entra, ordem de chegada no empate, recorde, limpeza |
| `infrastructure.ranking.RepositorioRankingJsonTest` | 6 | ida e volta com aspas e acentos, arquivo da Fase 0, registros incompletos, arquivo corrompido, limpeza |
| `infrastructure.ranking.RankingEmArquivoTest` | 2 | serviço e arquivo JSON juntos: o arquivo guarda só o Top 5 em ordem e é lido por uma nova sessão; derrota não cria o arquivo |
| `console.InterpretadorComandosTest` | 3 | `w/a/s/d/c/q`, maiúsculas e primeira letra; texto inválido |
| `console.SimbolosConsoleTest` | 2 | um símbolo para cada `TipoElemento`; legenda |
| `console.JogoConsoleTest` | 8 | sessões completas com entrada roteirizada: menu, vitória, recorde, abortar, fim da entrada, reset |

Correspondência com a tabela mínima do enunciado do professor: `Posicao` → `PosicaoTest`; `Nave` → `NaveTest`; `Acao` → `InterpretadorComandosTest` (neste projeto a conversão de texto em comando fica no console); `MissaoFactory` → `MissaoFactoryTest`; `GameSession` → `PartidaTest`; `FileRankingRepository` → `RepositorioRankingJsonTest` e `RankingEmArquivoTest`.

### Relatório HTML

Depois de `.\gradlew.bat test`, abra `build/reports/tests/test/index.html`. Ele mostra o total, a duração e cada classe; clicando numa classe aparecem os nomes dos testes (`@DisplayName`, com acentos corretos) e, em caso de falha, a mensagem e a pilha. Os resultados em XML, usados por ferramentas de CI, ficam em `build/test-results/test/`.

## 5. Evidências de validação

Roteiro da seção 7 do enunciado, executado em 30/11/2026 e repetido em 02/12/2026, depois que o código foi ressincronizado com a Fase 1 por causa das regras de entrega do [ADR-006](../../../docs/adr/ADR-006-entrega-na-base.md). As saídas abaixo são da execução de 02/12.

**1. Versões**

```text
> .\gradlew.bat --version
Gradle 8.7
JVM:          17.0.12 (Oracle Corporation 17.0.12+8-LTS-286)
OS:           Windows 11 10.0 amd64
```

**2 e 7. Build a partir de estado limpo** (apagando antes `build/` e `.gradle/`)

```text
> .\gradlew.bat clean build
BUILD SUCCESSFUL in 6s
8 actionable tasks: 7 executed, 1 up-to-date
```

**3. Testes:** 85 executados, 0 falhas, 0 ignorados (contagem por classe na seção 4).

**4 e 5. Jogo pelo `run`** com entrada roteirizada (`-Dmissaomarte.semente=1`): ver ranking vazio, vitória no fácil (mapa 3), médio abortado, difícil com mapa 1 (ampliado) abortado, ranking, sair.

```text
====== RANKING TOP 5 PILOTOS ======
 - Nenhum registro encontrado. Seja o primeiro a jogar!
Iniciando missão na dificuldade Fácil...
Mapa da Missão (Pontos: 30) - Piloto: Lara
Nave em (0,0) | Pontos: 30 | Vidas: 3 | A bordo: 0/4 | Entregues: 0/4 | Restantes: 4
Plataforma alcançada! 4 passageiro(s) desembarcado(s) em segurança.
🚀 DECOLAGEM AUTORIZADA! Nave acoplada à plataforma em (0,0).
 - Pontuação Final: 56 pontos
 - Movimentos Efetuados: 24
 - Passageiros Resgatados: 4
Parabéns! Você entrou para o Top 5 de pilotos!
Iniciando missão na dificuldade Médio...
Mapa da Missão (Pontos: 20) - Piloto: Bia
Missão abortada pelo piloto.
Mapa pequeno demais para a dificuldade Difícil; usando tamanho 2.
Iniciando missão na dificuldade Difícil...
Mapa da Missão (Pontos: 45) - Piloto: Caio
Missão abortada pelo piloto.
====== RANKING TOP 5 PILOTOS ======
1. Lara - 56 pts | Dificuldade: Fácil | Coletados: 4 | Tempo: 0s | 2026-12-02 00:35:52
Obrigado por jogar a Missão Marte Unifor!
```

Comandos da vitória, um por linha: `d s c d d s s c a a w a a a w w w w w c a s c d d d s s`. O `ranking.json` apareceu na pasta `fase-2-gradle`:

```json
[
  {"name":"Lara","score":56,"dificuldade":"FACIL","passageirosColetados":4,"dataHora":"2026-12-02 00:35:52","tempoJogo":0}
]
```

Para repetir com o teclado: `.\gradlew.bat run --console=plain "-Dmissaomarte.semente=1"`, opção 1, nível `facil`, tamanho `3`.

**6. Fontes idênticos aos da Fase 1**

```powershell
$f1 = Get-ChildItem ..\fase-1-refatoracao\src -Recurse -Filter *.java | Get-FileHash
$f2 = Get-ChildItem .\src\main\java -Recurse -Filter *.java | Get-FileHash
Compare-Object $f1.Hash $f2.Hash    # nenhuma saída = idênticos
```

Resultado: nenhuma diferença nos 39 arquivos (conferido de novo em 02/12, após a sincronização).

**8. Fases anteriores intactas:** `git status` mostra alterações só dentro de `fases/fase-2-gradle`.

**Desafios opcionais**

| Desafio | Resultado |
| --- | --- |
| 1. Build com outra versão do Gradle | Gradle 9.8.2 instalado: `BUILD SUCCESSFUL`, 85 testes (repetido em 02/12). Diferenças: avisou da sintaxe depreciada `exceptionFormat 'full'` (corrigida, seção 3); sugere ativar o *configuration cache*; informa a JVM do daemon (`no Daemon JVM specified, using current Java home`) |
| 2. Resultado de cada teste no console | `testLogging { events 'passed', 'skipped', 'failed' }` |
| 3. `distZip` executado em outra pasta | `build/distributions/missao-marte-1.0.0.zip` extraído numa pasta temporária; `bin/missao-marte` abriu o menu, mostrou o ranking vazio e saiu |
| 4. Task própria que apaga o `ranking.json` | `.\gradlew.bat limparRanking` (grupo `missao marte` em `.\gradlew.bat tasks`); depois dela o `ranking.json` não existe mais |

## 6. Limitações e próximos passos

1. **Projeto de módulo único.** Tudo (domínio, console e infraestrutura) está num só projeto Gradle. Na Fase 3 o build vira multi-módulo: `core` (regras, sem libGDX) e `lwjgl3` (janela desktop), e o `ArquiteturaTest` passa a garantir que o `core` não importa `com.badlogic`.
2. **A interface de console sai de cena.** Na Fase 3, `JogoConsole`, `Terminal` e `RenderizadorMapa` são substituídos por telas libGDX. `Partida`, `ResultadoTurno` e a lista de eventos continuam iguais e passam a alimentar som e animação.
3. **Cobertura parcial do console.** `RenderizadorMapa` e `NarradorEventos` só são cobertos indiretamente pelo `JogoConsoleTest`. Não há medição de cobertura (JaCoCo seria o próximo passo).
4. **Tempo de partida medido com o relógio do sistema.** No `run` roteirizado a duração sai `0s`, porque os comandos chegam todos de uma vez. Não é um defeito, mas mostra que a duração só faz sentido com uma pessoa jogando.
5. **Leitor JSON próprio.** Mantém o jogo sem dependências, mas é código a manter. Na Fase 3 dá para avaliar a classe `Json` do libGDX.
6. **Caminho com acento.** O build roda dentro de `Minha-Versão`, mas qualquer configuração que mude o charset da JVM do Gradle quebra a execução dos testes (seção 3). Clonar em um caminho sem acentos evita o problema nas próximas fases, que terão mais processos (libGDX, Spring Boot, Android).
7. **Regras herdadas da Fase 0**, mantidas de propósito e registradas em `docs/fase-0-comportamento.md`: o asteroide continua no lugar após a colisão (parada sobre ele, a nave perde uma vida por turno) e o movimento contra a borda custa 1 ponto. Qualquer mudança nelas exige ADR e novos testes de regressão.
8. **Ranking local sem proteção.** O `ranking.json` é texto puro e pode ser editado à mão. Só se resolve com o servidor da Fase 5, e mesmo lá a pontuação continua vindo do cliente.
