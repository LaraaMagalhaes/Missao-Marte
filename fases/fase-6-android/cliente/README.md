# Cliente da Fase 5

O jogo libGDX da Fase 4 (`core` + `lwjgl3`) com modo convidado e modo conectado ao servidor. Instruções completas, controles e limitações estão no [README da fase](../README.md); o registro técnico, em [`../docs/tutorial.md`](../docs/tutorial.md).

```powershell
.\gradlew.bat clean build                                                # 206 testes, sem janela e sem rede
.\gradlew.bat :lwjgl3:run --console=plain                                # joga (servidor padrão: http://localhost:8080)
.\gradlew.bat :lwjgl3:run "-Dmissaomarte.servidor=http://host:8080" --console=plain
.\gradlew.bat :lwjgl3:capturarTelas                                      # capturas em ../docs/evidencias (servidor no ar)
```

Feche o jogo antes de um `clean`: com a janela aberta, o Windows trava o jar do `core`.

O que mudou em relação à Fase 4:

| Onde | O quê |
| --- | --- |
| `application/servidor` (novo) | porta `ServidorRanking`, `ContaDoJogador` (convidado ou conectado), `Sessao`, `FalhaServidor`, `RespostaServidor`, `PartidaParaEnvio`, `PartidaDoHistorico`, `LinhaRankingGlobal` |
| `gdx/rede` (novo) | `ServidorHttp` (adaptador com `Gdx.net` e `postRunnable`) e `JsonDoServidor` |
| `gdx` (novos) | `TelaConta`, `FormularioConta`, `TelaDoServidor`, `TelaRankingGlobal`, `TelaHistorico`, `ChamadaAoServidor`, `TextosDoServidor` |
| `gdx` (alterados) | `MissaoMarteJogo` recebe a conta; `MenuPrincipal` e `TelaMenu` por modo; `TelaNovaPartida` e `FormularioNovaPartida` usam o nome da conta; `TelaPartida` envia o resultado; `TelaBase` permite desligar o atalho `M`; `TelaRanking` passa a se chamar "local" no título |
| `lwjgl3` | `LancadorDesktop` monta o `ServidorHttp`; `CapturaDeTelas` percorre o modo conectado; `ServidorAlternavel` (só para as capturas) |
| `domain`, `application` (arquivos antigos), `infrastructure` | sem alteração (SHA-1 igual à Fase 4) |
