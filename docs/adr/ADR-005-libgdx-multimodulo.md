# ADR-005: libGDX em dois módulos, com a interface só no pacote `gdx`

- Status: aceita
- Data: 30/11/2026

## Contexto

A Fase 3 troca a interface de texto por uma janela gráfica com libGDX. As próximas fases acrescentam sprites e sons (4), cliente HTTP (5) e Android (6). As regras de `domain` e `application` já estão isoladas da interface (ADR-001) e não devem mudar.

## Decisão

1. **Dois módulos Gradle.** `core` tem o jogo inteiro, inclusive as telas, e depende só da API `gdx`. `lwjgl3` tem apenas o `LancadorDesktop` e depende do backend e dos nativos. O Android será um terceiro módulo sobre o mesmo `core`.
2. **Versões num lugar só.** `gdxVersion = '1.12.1'` e `junitVersion` ficam no `build.gradle` da raiz. A 1.12.1 é a versão do material da disciplina.
3. **`gdx` como `api` do `core`** (plugin `java-library`), porque classes públicas do `core` estendem tipos do libGDX.
4. **libGDX só no pacote `gdx`.** `domain`, `application` e `infrastructure` são copiados da Fase 2 sem alteração e não podem citar `com.badlogic`, o que o `ArquiteturaTest` verifica.
5. **Telas sem regra.** Toda decisão que não depende de OpenGL fica numa classe pura do pacote `gdx`, testada sem janela: `MapeadorTeclas`, `GradeTela`, `FormularioNovaPartida`, `TextosEventos`, `AparenciaElemento`, `ResultadoVitoria`.
6. **Recursos de vídeo com um dono só.** `RecursosGraficos` cria `SpriteBatch`, `ShapeRenderer`, `BitmapFont`, câmera e `FitViewport` (800 x 600) uma vez e os libera uma vez. As telas não criam nem liberam recursos.
7. **Telas descartadas na troca.** `MissaoMarteJogo.irPara()` chama `dispose()` da tela que sai, o que o `Game` do libGDX não faz.
8. **Aparência por tipo, sem objetos de exemplo.** Seguindo o ADR-003, `AparenciaElemento` mapeia `TipoElemento` para letra e cor com `switch` exaustivo; a legenda é montada a partir de `TipoElemento.values()`.

## Consequências

- O console continua existindo só na Fase 2. A Fase 3 é a primeira só gráfica.
- Os testes de `domain`, `application` e `infrastructure` vêm da Fase 2 sem alteração (o `ArquiteturaTest` foi ampliado); o pacote `gdx` tem testes próprios para cada classe pura. Depois da revisão de 02/12: 137 testes, 63 deles do `gdx`.
- Evoluções de interface sem mudança de regra: menu por setas e mouse (`MenuPrincipal`), tela "Como jogar" gerada das regras (`GuiaDoJogo`) e pausa com `P` ou ao minimizar (`RelogioPausavel`, um `Clock` que a `Partida` já sabia receber).
- As telas em si (desenho e navegação) não têm teste automatizado, porque dependem de OpenGL. São validadas pelo roteiro manual do tutorial da fase.
- Trocar quadrados por sprites na Fase 4 muda `AparenciaElemento` e a `TelaPartida`, não as regras.
- O tamanho do mapa na janela vai até raio 10 (21 x 21), limite de legibilidade da interface, não da regra.
