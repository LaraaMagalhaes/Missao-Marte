# Fase 2 — Gradle

O código da Fase 1, sem nenhuma alteração, no layout do Gradle, com Gradle Wrapper 8.7 e 85 testes JUnit 5.

O registro completo da migração (origem e destino, conceitos, passo a passo, problemas encontrados, evidências e limitações) está em [`docs/tutorial.md`](docs/tutorial.md).

## Requisitos

- JDK 17 a 21 (`java -version`). O Gradle 8.7 não roda com JDK 22 ou mais novo.
- Internet na primeira execução, para o wrapper baixar o Gradle e o JUnit.
- De preferência, um caminho de pasta sem acentos. O build funciona dentro de `Minha-Versão`, mas forçar UTF-8 na JVM do Gradle (`org.gradle.jvmargs`) quebra a execução dos testes nesse caminho (tutorial, seção 3).

## Comandos

Na pasta `fases/fase-2-gradle`:

```powershell
.\gradlew.bat --version              # Gradle 8.7 e a JVM em uso
.\gradlew.bat clean build            # compila, testa e empacota
.\gradlew.bat test                   # só os testes
.\gradlew.bat run --console=plain    # joga no terminal
.\gradlew.bat installDist            # gera build\install\missao-marte\bin\missao-marte.bat
.\gradlew.bat distZip                # gera build\distributions\missao-marte-1.0.0.zip
.\gradlew.bat limparRanking          # task própria: apaga o ranking.json gerado pelo run
```

No Linux ou macOS, use `./gradlew`. Relatório dos testes: `build/reports/tests/test/index.html`.

Para repetir o mesmo cenário (útil em demonstrações), passe uma semente. O `build.gradle` repassa ao jogo toda propriedade `-Dmissaomarte.*`:

```powershell
.\gradlew.bat run --console=plain "-Dmissaomarte.semente=42"
```

Acentos no Windows: rode `chcp 65001` antes; o `run` já força UTF-8 na saída do jogo.

## Estrutura

```text
fase-2-gradle/
├── settings.gradle            nome do projeto
├── build.gradle               plugins, dependências e configuração das tasks
├── gradlew, gradlew.bat       scripts do wrapper
├── gradle/wrapper/            jar e propriedades do wrapper (versão 8.7)
├── .gitignore                 build/, .gradle/, bin/, out/, ranking.json
├── docs/tutorial.md           registro técnico da migração
└── src/
    ├── main/java/...          código do jogo (idêntico à Fase 1)
    └── test/java/...          85 testes JUnit 5 em 16 classes
```

## Conceitos aplicados

**Tasks e grafo de dependências.** Cada comando executa uma task, e o Gradle roda antes as tasks de que ela depende. `build` dispara, entre outras:

```text
compileJava → processResources → classes → jar → startScripts → distZip/distTar
compileTestJava → processTestResources → testClasses → test
assemble + check → build
```

**Plugin `application`.** Inclui o plugin `java` e adiciona `run`, `installDist`, `distZip` e `startScripts`, usando `mainClass` para saber qual classe iniciar.

**Escopos de dependência.**

| Escopo | Uso aqui |
| --- | --- |
| `implementation` | nenhum: o jogo não depende de bibliotecas externas |
| `testImplementation` | JUnit Jupiter (API e anotações usadas nos testes) |
| `testRuntimeOnly` | `junit-platform-launcher`, necessário só para executar os testes |

O BOM `junit-bom:5.10.2` fixa a mesma versão para todos os artefatos do JUnit.

**Wrapper.** `gradlew` usa a versão definida em `gradle/wrapper/gradle-wrapper.properties` (8.7), baixando-a se for preciso. Assim todos usam o mesmo Gradle, independentemente do que estiver instalado. O wrapper é versionado justamente para isso.

**Ciclo de vida do build.** Inicialização (lê `settings.gradle` e descobre os projetos), configuração (avalia `build.gradle` e monta o grafo de tasks) e execução (roda as tasks pedidas e suas dependências).

**Configurações deste `build.gradle`.**

- `options.release = 17`: compila para Java 17 e recusa APIs mais novas, mesmo com JDK 21.
- `options.encoding = 'UTF-8'`: acentos do código-fonte corretos no Windows.
- `run { standardInput = System.in }`: sem isso o `Scanner` do jogo não recebe o teclado.
- `run { systemProperties ... }`: repassa `-Dmissaomarte.semente` e `-Dmissaomarte.ranking` da linha de comando para o jogo.
- `applicationDefaultJvmArgs`: saída em UTF-8 no `run` e nos scripts do `installDist`.
- `limparRanking`: task do tipo `Delete`, separada do `clean` para que limpar o build não apague os dados do jogador.

## Testes

| Classe | O que cobre |
| --- | --- |
| `ArquiteturaTest` | `domain` e `application` sem imports proibidos; entrada/saída só no console |
| `PosicaoTest`, `MapaTest` | Imutabilidade, limites do mapa, sorteio dentro da área |
| `NaveTest` | Movimento, borda, capacidade, desembarque, vidas |
| `PassageiroTest`, `DificuldadeTest` | Pontuações e parâmetros da Fase 0 |
| `MissaoTest` | Validação do cenário, embarque, desembarque na plataforma, indicadores que fecham com o total, colisão, estratégia de movimento |
| `MovimentoAleatorioTest` | Mapeamento do sorteio igual ao original |
| `PartidaTest` | Turno completo: custo do movimento, embarque, colisão com perda de pontos, derrotas, entrega parcial e vitória por entrega, abortar, duração |
| `MissaoFactoryTest` | Quantidades, capacidade por dificuldade, sem sobreposição, semente reproduzível, mapa pequeno |
| `ServicoRankingTest` | Só vitórias, Top 5, empate, recorde, limpeza |
| `RepositorioRankingJsonTest` | Ida e volta, compatibilidade com o arquivo da Fase 0, arquivo corrompido |
| `RankingEmArquivoTest` | Serviço e arquivo JSON juntos (`@TempDir`): só o Top 5 é gravado, em ordem, e lido por uma nova sessão |
| `InterpretadorComandosTest`, `SimbolosConsoleTest` | Teclas e legenda do console |
| `JogoConsoleTest` | Sessões completas com entrada roteirizada: menu, vitória, recorde, abortar, fim da entrada, reset |

Os testes não usam teclado, rede nem arquivos fora de pasta temporária (`@TempDir`). Sorteio e relógio são controlados com `Random` de semente fixa e um `Clock` de teste.

## Verificar que o código é o mesmo da Fase 1

```powershell
$f1 = Get-ChildItem ..\fase-1-refatoracao\src -Recurse -Filter *.java | Get-FileHash
$f2 = Get-ChildItem .\src\main\java -Recurse -Filter *.java | Get-FileHash
Compare-Object $f1.Hash $f2.Hash    # nenhuma saída = idênticos
```
