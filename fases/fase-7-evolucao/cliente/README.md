# Cliente da Fase 7 (cópia da Fase 6 + inimigo patrulheiro)

O jogo libGDX em três módulos sobre o mesmo `core`: `lwjgl3` (desktop), `android` (só entra no build se houver Android SDK) e `tools` (ícone e verificador de APIs). Instruções completas, controles e limitações no [README da fase](../README.md); registro técnico em [`../docs/tutorial.md`](../docs/tutorial.md).

```powershell
.\gradlew.bat clean build                                          # 278 testes; com SDK, gera também os APKs
.\gradlew.bat :lwjgl3:run --console=plain                          # desktop, como na Fase 5
.\gradlew.bat :lwjgl3:run "-Dmissaomarte.toque=true" --console=plain # modo toque com o mouse
.\gradlew.bat :android:assembleDebug                               # APK de debug (servidor padrão 10.0.2.2:8080)
.\gradlew.bat :android:verificarApiMinima                          # métodos do Java ausentes no Android 8.0
```

Para o módulo `android`, crie `local.properties` (não versionado) com `sdk.dir=C:/Users/<você>/AppData/Local/Android/Sdk`. O repositório fica num caminho com acento; por isso o `gradle.properties` desliga a checagem de caminho do plugin do Android (ver ADR-008).

O que mudou em relação à Fase 5:

| Onde | O quê |
| --- | --- |
| `application/servidor` (novos) | `EnderecoServidor`, `EnderecoInvalidoException`, `PreferenciasDeTexto`, `ServidorEscolhido`, `TrocaDeServidor`, `VerificadorDeServidor` |
| `infrastructure` | `RepositorioRankingJson` sem `Files.readString`/`writeString` (não existem no Android) |
| `gdx/toque` (novo) | `LayoutDeToque`, `RepeticaoDeToque`, `ControleDeToque`, `AreaDeToque` |
| `gdx/plataforma` (novo) | `PreferenciasLibgdx` |
| `gdx` (novos) | `TelaServidor`, `FormularioServidor`, `ModoDeEntrada`, `TeclasEquivalentes` |
| `gdx` (alterados) | `RecursosGraficos`, `FundoEstrelado`, `TelaBase`, `TelaPartida`, `TelaMenu`, `TelaConta`, `TelaNovaPartida`, `FormularioConta`, `FormularioNovaPartida`, `ServidorHttp`, `MissaoMarteJogo` |
| `lwjgl3` | `LancadorDesktop` (modo toque, servidor escolhido), `CapturaDeTelas` (roteiro de toque), `PreferenciasTemporarias` |
| `android`, `tools` (novos) | lançador, manifesto, ícone; `GeradorDeIcone`, `VerificadorDeApiAndroid` |
| `domain` | sem alteração (SHA-1 igual à Fase 5) |
