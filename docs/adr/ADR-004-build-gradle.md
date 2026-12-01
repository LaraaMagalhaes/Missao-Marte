# ADR-004: Build com Gradle Wrapper 8.7, Java 17 e JUnit 5

- Status: aceita
- Data: 19/11/2026

## Contexto

A Fase 1 compila com `javac` por script. Cada integrante pode ter uma versão diferente de JDK e de Gradle, e as fases seguintes (libGDX, Spring Boot, Android) dependem de bibliotecas externas.

## Decisão

- Gradle Wrapper 8.7, versionado (`gradlew`, `gradlew.bat`, `gradle/wrapper/`), a mesma versão do projeto-base.
- `options.release = 17` em toda compilação: o bytecode e a API usada são de Java 17 mesmo se alguém compilar com JDK 21.
- `options.encoding = 'UTF-8'`, para os acentos funcionarem no Windows.
- JUnit 5 pelo BOM (`junit-bom:5.10.2`), com `junit-platform-launcher` em `testRuntimeOnly`.
- O jogo não tem dependências de execução; o ranking usa um leitor JSON próprio.
- `run` repassa `System.in` e define `file.encoding`/`stdout.encoding` como UTF-8.

## Consequências

- `gradlew clean build` funciona igual em qualquer máquina com JDK 17 a 21.
- O Gradle 8.7 não roda com JDK 22 ou mais novo; o README avisa.
- Na primeira execução o wrapper baixa o Gradle e o JUnit, então é preciso internet uma vez.
- O `build.gradle` usa só atribuição com `=` (`exceptionFormat = ...`). Com isso ele roda sem avisos também no Gradle 9.8.2, o que facilita uma futura troca de versão do wrapper.
- O UTF-8 é aplicado só na compilação e na JVM do jogo, nunca na JVM do próprio Gradle (`org.gradle.jvmargs`): no Windows, com o repositório num caminho acentuado (`Minha-Versão`), isso corrompe o classpath dos testes (`ClassNotFoundException`). Ver `fases/fase-2-gradle/docs/tutorial.md`, seção 3.
