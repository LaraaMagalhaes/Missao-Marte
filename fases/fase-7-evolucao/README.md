# Fase 7: evolução livre (básica)

Cópia da [Fase 6](../fase-6-android) com **uma melhoria pequena e assumidamente básica**: o Difícil passa a ter **4 inimigos**: os 3 aleatórios de antes e um **patrulheiro**, que anda em linha reta, indo e voltando de uma borda à outra. Fácil e Médio não mudam. Detalhes, critérios de aceite e testes em [`docs/melhoria.md`](docs/melhoria.md).

## Como executar

Igual à Fase 6, a partir desta pasta.

Servidor (sem mudança), na pasta `servidor`:

```powershell
.\gradlew.bat bootRun --console=plain
```

Cliente, na pasta `cliente`:

```powershell
.\gradlew.bat clean build                    # 284 testes no cliente
.\gradlew.bat :lwjgl3:run --console=plain    # escolha "Difícil" na Nova Missão para ver o patrulheiro
.\gradlew.bat :lwjgl3:run "-Dmissaomarte.toque=true" "-Dmissaomarte.janela=max" --console=plain
```

O módulo Android, os controles de toque, a configuração do servidor e as limitações são os da Fase 6 ([README](../fase-6-android/README.md), [tutorial](../fase-6-android/docs/tutorial.md)).

## O que mudou em relação à Fase 6

| Arquivo | Mudança |
| --- | --- |
| `cliente/core/.../domain/MovimentoPatrulha.java` | novo: estratégia de movimento do patrulheiro |
| `cliente/core/.../domain/Dificuldade.java` | Difícil: 3 → 4 inimigos |
| `cliente/core/.../application/MissaoFactory.java` | no Difícil, o 4º inimigo usa `MovimentoPatrulha` |
| `cliente/core/.../gdx/GuiaDoJogo.java` | a tela "Como jogar" avisa do patrulheiro |
| `cliente/core/.../domain/EstrategiaMovimento.java`, `Inimigo.java` | consulta `previsivel()` (método padrão na interface; no `Inimigo`, só leitura) para a tela destacar o patrulheiro |
| `cliente/core/.../gdx/TelaPartida.java` | patrulheiro alaranjado, com halo e setas para os lados |
| `cliente/core/src/test/...` | `MovimentoPatrulhaTest` (5) e `PatrulheiroNaFabricaTest` (4) |
| `servidor/` | nada |

## Limitação

É a melhoria mínima: não tem sprite próprio (é o mesmo desenho, alaranjado) e não foi testada no Android (o código é o mesmo `core` da Fase 6).
