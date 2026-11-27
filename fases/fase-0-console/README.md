# Fase 0 — Console original

Ponto de partida do projeto: o jogo em modo texto, com todo o fluxo em uma classe `Main` no pacote padrão.

O código não foi copiado para este repositório, porque o enunciado pede que o projeto-base seja usado apenas como referência de estudo. Ele está em:

<https://github.com/marcelobezerra-dotcom/T200-ProjArqSist/tree/main/missaoMarteUnifor/projetoExtensaoFinal/exercicio10/fases/fase-0-oopuro>

## Executar a versão original

Com o repositório da disciplina clonado, a partir da pasta `fase-0-oopuro`:

```powershell
$files = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object FullName
javac -encoding UTF-8 -d out $files
java -cp out Main
```

## O que foi registrado

- Regras, mensagens e formato do ranking: [`docs/fase-0-comportamento.md`](../../docs/fase-0-comportamento.md).
- Responsabilidades e acoplamentos de `Main`, com o diagrama "antes": [`docs/arquitetura.md`](../../docs/arquitetura.md).
- Defeitos encontrados e como foram tratados na Fase 1: seção "Problemas encontrados" de `fase-0-comportamento.md`.
