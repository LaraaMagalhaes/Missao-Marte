# Fase 4 — Tutorial da interface gráfica

Registro técnico da Fase 4: como os sprites e sons da equipe entraram no jogo, o que foi adaptado ou gerado por código, como as animações foram feitas sem tocar nas regras e como a interface ficou toda clicável. Comandos e saídas executados neste projeto (Windows 11, JDK 17.0.12, Gradle 8.7, libGDX 1.12.1).

## 1. Ponto de partida e destino

- **Antes (Fase 3):** quadrados coloridos com letras, texto da fonte padrão, entrada por teclado e mouse só no menu, sem som.
- **Depois (Fase 4):** sprites da equipe, fundo em parallax, animações e efeitos, sons ligados aos eventos, HUD com barra de vida e passageiros a bordo, e todos os comandos também em botões clicáveis, inclusive clique direto no mapa.
- **Regras intactas:** os 32 arquivos de `domain`, `application` e `infrastructure` são idênticos aos da Fase 3 (SHA-1). Nenhuma animação, efeito ou som altera a partida.

## 2. Assets: o que veio, o que foi adaptado e o que foi gerado

| Asset da equipe | Formato | Adaptação |
| --- | --- | --- |
| Nave, 4 arquivos (48 x 48) | estados de dano | `VisualDaNave.estagio(vidas)`: 3 vidas intacta, 2 arranhada, 1 danificada, 0 destruída |
| Professor (192 x 128) | grade 3 x 2 de 64 x 64 | animação "parado" de 6 quadros |
| Engenheiro (2528 x 1686) | grade 3 x 2; a largura não divide por 3 | `FolhaDeSprites.grade` arredonda as bordas sem sobrepor quadros; a folha é reduzida ao carregar (seção 3) |
| Astronauta (1666 x 1686) | grade 2 x 2 | idem |
| Inimigo (89 x 96) e asteroide (96 x 96) | imagem única | proporção mantida ao desenhar; escalas por tipo compensam as margens transparentes |
| Fundo, 3 camadas (5760 x 360) | camada 1 opaca, 2 e 3 transparentes; 2 e 3 não se repetem | fatiadas em pedaços de 1920 px e desenhadas em parallax |
| Barra de vida (161 x 79) | três quadros soltos (3, 2 e 1 vida) | `FolhaDeSprites.recortes` com as posições medidas |
| Sons: colisão, vitória, derrota, clique, música | Ogg | `SonsDaPartida` escolhe o som do turno; clique em qualquer botão; música em loop |

**Gerado por código (não havia arquivo):** plataforma de pouso (disco, marca "H" e quatro luzes piscando), chama do propulsor, anéis, faíscas, textos flutuantes, painéis, botões, direcional, ícone de som e o ícone da plataforma no "Como jogar".

**Sem som (não havia arquivo):** embarque e entrega ficam só com efeito visual, como pedido pela equipe.

Os caminhos ficam todos em `CatalogoDeAssets`. O `CatalogoDeAssetsTest` lê o cabeçalho de cada PNG no disco e falha se um arquivo sumir ou mudar de tamanho; também confere que cada som é Ogg.

## 3. Carga e liberação (AssetsDoJogo)

- Tudo é carregado **uma vez**, no `create()` do `MissaoMarteJogo`, e liberado **uma vez**, no `dispose()`. Nenhuma tela cria textura ou som; nada é criado dentro de `render()`.
- **Folhas grandes:** o engenheiro e o astronauta têm quadros de ~843 px de altura, mas são desenhados em células de 25 a 100 px. Reduzir 1:20 na placa a cada quadro serrilha a imagem. Na carga, a folha é reduzida pela metade em etapas (843 → 421 → 210 px), com filtro bilinear, como um mipmap feito à mão. Funciona em qualquer placa (sem depender de mipmap de textura sem potência de 2, que o OpenGL ES 2 do Android não garante) e gasta cerca de 1/16 da memória.
- **Fundo largo:** 5760 px passa do tamanho de textura garantido no Android (2048). A imagem é lida como `Pixmap` (memória comum) e fatiada em três texturas de 1920 px (`FundoEstrelado`).
- **Filtros:** pixel art pequena usa `Nearest` ao ampliar (nítida) e `Linear` ao reduzir; as folhas reduzidas usam `Linear` nos dois.
- **Som:** `AssetsDoJogo.tocar(Som)` respeita o botão de som; a escolha é guardada em `Preferences` e lembrada na próxima execução.

## 4. Animações sem tocar nas regras

O jogo continua por turnos: o estado só muda num comando. O que se move entre um turno e outro é aparência.

| Classe (pura, testada) | Papel |
| --- | --- |
| `Deslocamento` | leva o desenho da célula antiga à nova em 0,16 s (nave) ou 0,22 s (inimigos), com ease-out cúbico; um comando no meio do caminho recomeça de onde o desenho está |
| `EfeitosVisuais` | tempo de vida de textos subindo, anéis, faíscas, tremor de tela e nave piscando |
| `VisualDaNave` | estágio de dano por vidas e rotação por direção |
| `SonsDaPartida` | um som por turno: vitória, depois derrota, depois colisão |

A `TelaPartida` traduz cada evento do turno (`ResultadoTurno.eventos()`) em efeitos: embarque vira "+N" e um anel verde na nave; entrega vira anel, faíscas e "N entregue(s)" na plataforma; colisão vira "-5", faíscas vermelhas, tremor e nave piscando. **Na pausa nada disso anda**: a tela simplesmente para de atualizar deslocamentos e efeitos, e o `RelogioPausavel` da Fase 3 continua congelando o tempo da partida.

## 5. Interface clicável

- **`Botao` e `PainelDeBotoes`** (puros, testados): área, rótulo, estilo e ação; foco sob o mouse e clique. Botão desabilitado fica oculto e não recebe clique.
- **`TelaBase`** instala, com um `InputMultiplexer`, a entrada comum (botões, som de clique, cursor de mão, botão de som e tecla `M`) antes da entrada própria de cada tela. O que os botões não usam passa adiante.
- **`CliqueNaGrade`** (puro, testado): clique na nave embarca; clique em outra célula dá um passo na direção dela, pelo eixo em que ela está mais longe. Clicar várias vezes leva a nave até lá (testado). Cada clique é um turno, como uma tecla, e é a classe de toque que a Fase 6 vai reaproveitar.
- **Posição do mouse:** `RecursosGraficos.paraMundo()` usa `viewport.unproject`, que desconta a escala e as faixas do `FitViewport`; os botões continuam certos com a janela redimensionada.

## 6. Visual

- Painéis translúcidos de cantos arredondados (`Pincel`), montados com peças que não se sobrepõem, para a transparência não escurecer nas emendas. O *blending* é religado a cada desenho de formas, porque o `SpriteBatch` o desliga ao terminar.
- Títulos com sombra, cores por estilo de botão (principal, secundário, perigo, ícone) e destaque em foco.
- Ranking com medalhas de ouro, prata e bronze desenhadas para os três primeiros.

## 7. Testes

173 testes, todos no `core`, nenhum com janela, OpenGL ou áudio. Os da Fase 3 continuam passando; os novos do pacote `gdx`:

| Classe | Testes | O que cobre |
| --- | ---: | --- |
| `FolhaDeSpritesTest` | 5 | grade exata, grade que não divide (sem sobreposição, cobrindo a imagem), imagem única, recortes livres, entradas inválidas |
| `CatalogoDeAssetsTest` | 4 | todo PNG existe com o tamanho declarado; todo som existe e é Ogg; nave para cada estágio; quadros dos personagens |
| `VisualDaNaveTest` | 3 | estágio por vidas, valores fora da faixa, rotação por direção |
| `DeslocamentoTest` | 5 | parado, chega no tempo, sem saltos, posicionar direto, suavização monótona |
| `EfeitosVisuaisTest` | 4 | texto some aos poucos, durações independentes, impacto (tremor e piscar), pausa e limpeza |
| `SonsDaPartidaTest` | 3 | colisão, prioridade de vitória e derrota, eventos sem som |
| `PainelDeBotoesTest` | 7 | clique aciona só o botão certo, clique fora, foco, desabilitado, bordas, rótulo e estilo, remover |
| `CliqueNaGradeTest` | 4 | na nave embarca, vizinhas, distante pelo eixo maior, cliques repetidos chegam ao alvo |
| `FormularioNovaPartidaTest` | 9 | os 8 da Fase 3 mais a escolha direta da dificuldade |

```text
> .\gradlew.bat clean build
BUILD SUCCESSFUL in 8s
```

## 8. Evidências

`.\gradlew.bat :lwjgl3:capturarTelas` abre o jogo e o percorre sozinho com teclas simuladas, que passam pelo mesmo processador de entrada das telas. Usa a semente 1, o nível fácil e o mapa 7 x 7 (a mesma partida vencida das fases anteriores), um ranking temporário e som desligado. As capturas desta pasta foram geradas assim:

| Arquivo | Momento |
| --- | --- |
| `01-menu.png`, `02-menu-selecao.png` | menu e seleção por seta |
| `03-como-jogar.png` | tela "Como jogar" com os sprites |
| `04-nova-missao.png` | nome digitado, fácil, mapa 7 x 7 |
| `05-partida-inicio.png` | nave na plataforma, passageiros, inimigo e asteroide |
| `06-partida-embarque.png` | logo após embarcar: "+10" e anel verde |
| `07-pausa.png` | pausa com botões |
| `08-partida-tres-a-bordo.png` | passageiros a bordo no HUD |
| `09-vitoria.png` | fim de partida com "Jogar de novo" e "Ver ranking" |
| `10-ranking.png` | ranking com a vitória e a medalha de ouro |

Log da execução do jogo (`gradlew :lwjgl3:run`), com a carga dos assets:

```text
[MissaoMarte] MissaoMarteJogo.create(janela 800x600)
[MissaoMarte] MissaoMarteJogo.create(assets carregados)
[MissaoMarte] TelaMenu.show()
[MissaoMarte] TelaMenu.resize(800, 600)
```

### Problemas encontrados

| Problema | Solução |
| --- | --- |
| Folhas de ~840 px por quadro desenhadas em células de ~45 px | redução pela metade, em etapas, na carga |
| Fundo de 5760 px acima do limite de textura do Android | `Pixmap` fatiado em três texturas |
| Botões de ícone escreviam o rótulo ("CIMA") por cima da seta | rótulo só identifica o ícone; não é escrito em botões de ícone |
| Primeiras capturas mostraram textos do painel encostando ("Fácil" sobre "Vidas", ajuda sobre os botões do fim) e o "+10" em cima da nave | layout refeito e conferido de novo pelas capturas |
| Roteiro da ferramenta de capturas misturava "esperar antes" e "esperar depois" | uma regra só: cada passo espera depois de agir |

## 9. Limitações e próximos passos

1. **Origem dos assets não registrada no repositório:** autor, link e licença dos sprites e sons da equipe não estão documentados aqui.
2. **Sem som de embarque e de entrega:** não havia arquivo; basta acrescentar o `.ogg`, o caminho no catálogo e o caso em `SonsDaPartida`.
3. **Fonte bitmap ampliada:** os títulos usam a `lsans-15` ampliada; uma fonte FreeType do tamanho certo deixaria o texto mais nítido.
4. **Telas sem teste automatizado:** as decisões estão em classes puras testadas, e as telas são conferidas pela ferramenta de capturas e pelo jogo.
5. **Android (Fase 6):** o fundo já é fatiado, as folhas já são reduzidas e o clique na grade já existe; faltam o módulo `android`, o toque e a adaptação da tela a retrato.
