# Fase 4 — Lista de imagens e sons a providenciar

Checklist do que a Fase 4 (interface gráfica) vai usar no lugar dos quadrados coloridos e letras da Fase 3. Os nomes de arquivo abaixo são os que o código vai procurar em `fases/fase-4-interface-grafica/assets/`; se algum mudar, atualize esta lista.

## Regras para escolher

- **Formato:** PNG com fundo transparente (sons: `.ogg` ou `.wav`, curtos).
- **Tamanho:** 64 x 64 px para tudo o que ocupa uma célula. A célula da janela varia de cerca de 24 px (mapa 21 x 21) a 100 px (mapa 5 x 5), e 64 px escala bem nos dois sentidos.
- **Estilo único:** todas as imagens na mesma perspectiva (vista de cima) e no mesmo estilo (por exemplo, todas pixel art, ou todas de um mesmo pacote). Misturar estilos é o que mais deixa um jogo com cara de improvisado.
- **Licença:** CC0 (domínio público) ou desenho próprio. Para cada arquivo, anote autor, link e licença; isso vai para `assets/CREDITOS.md`, exigido pelo plano da Fase 4. Boas fontes CC0: [kenney.nl](https://kenney.nl/assets) e [opengameart.org](https://opengameart.org) (filtrando por CC0).
- **Legibilidade:** os três passageiros precisam ser diferentes entre si de relance (cor de roupa, capacete, ferramenta), e os perigos precisam parecer perigosos, distintos dos passageiros.

## Obrigatórias (pedidas no plano da Fase 4)

| # | Arquivo | O que é | Tamanho | Observação |
| ---: | --- | --- | --- | --- |
| 1 | `sprites/nave.png` | Nave do jogador, vista de cima, apontando para cima | 64 x 64 | O código vai girá-la para a direção do movimento |
| 2 | `sprites/professor.png` | Passageiro Professor (10 pontos) | 64 x 64 | Ex.: jaleco, óculos, livro |
| 3 | `sprites/engenheiro.png` | Passageiro Engenheiro (15 pontos) | 64 x 64 | Ex.: capacete de obra, chave inglesa |
| 4 | `sprites/astronauta.png` | Passageiro Astronauta (20 pontos) | 64 x 64 | Ex.: traje espacial completo |
| 5 | `sprites/asteroide.png` | Asteroide (perigo fixo) | 64 x 64 | Se houver 2 ou 3 variações (`asteroide_1.png`...), o mapa fica menos repetitivo |
| 6 | `sprites/inimigo.png` | Inimigo (perigo que se move) | 64 x 64 | Alien, drone ou robô; idealmente 2 quadros para "piscar" (`inimigo_1.png`, `inimigo_2.png`) |
| 7 | `sprites/plataforma.png` | Plataforma de pouso em (0,0) | 64 x 64 | Heliponto ou base com marcação; precisa se destacar do chão |
| 8 | `sprites/fundo.png` | Fundo da tela (espaço ou céu de Marte) | 1600 x 1200 (ou 800 x 600) | Sem elementos chamativos, para não competir com a grade |
| 9 | `sprites/chao.png` | Piso de cada célula (solo marciano) | 64 x 64 | Precisa ser "tileable" (repetir sem emenda visível) |

## Recomendadas (deixam o jogo mais dinâmico)

| # | Arquivo | O que é | Tamanho | Uso |
| ---: | --- | --- | --- | --- |
| 10 | `sprites/propulsor.png` | Chama do motor, 2 a 4 quadros lado a lado (spritesheet) | 64 x 64 por quadro | Animação enquanto a nave desliza entre células |
| 11 | `sprites/explosao.png` | Explosão ou impacto, 4 a 8 quadros lado a lado | 64 x 64 por quadro | Efeito de colisão |
| 12 | `sprites/brilho.png` | Brilho ou estrelinhas, 3 a 6 quadros | 64 x 64 por quadro | Efeito de embarque e de entrega na plataforma |
| 13 | `ui/vida.png` | Ícone de vida (coração ou nave pequena) | 32 x 32 | HUD: uma imagem por vida |
| 14 | `ui/pontos.png` | Ícone de pontos (estrela ou moeda) | 32 x 32 | HUD |
| 15 | `ui/passageiro.png` | Ícone genérico de passageiro | 32 x 32 | HUD: a bordo e entregues |
| 16 | `ui/logo.png` | Logotipo "Missão Marte" | cerca de 600 x 150 | Título do menu (opcional; sem ele, fica o texto) |

## Para a Fase 6 (Android), se já quiser deixar pronto

| # | Arquivo | O que é | Tamanho |
| ---: | --- | --- | --- |
| 17 | `ui/botao_seta.png` | Botão de direção (uma seta; o código gira para as quatro direções) | 96 x 96 |
| 18 | `ui/botao_embarcar.png` | Botão de embarcar | 96 x 96 |
| 19 | `ui/botao_pausa.png` | Botão de pausa | 96 x 96 |

## Sons (Fase 4)

| # | Arquivo | Quando toca |
| ---: | --- | --- |
| 1 | `sons/embarque.ogg` | Passageiro embarcou |
| 2 | `sons/entrega.ogg` | Passageiros desembarcaram na plataforma |
| 3 | `sons/colisao.ogg` | Colisão com asteroide ou inimigo |
| 4 | `sons/vitoria.ogg` | Missão cumprida |
| 5 | `sons/derrota.ogg` | Nave destruída ou pontos zerados |
| 6 | `sons/clique.ogg` | Opção escolhida no menu (opcional) |
| 7 | `sons/musica.ogg` | Música de fundo em loop (opcional, até cerca de 1 min) |

Cada som de evento corresponde a um `TipoEvento` que o turno já devolve; a Fase 4 só precisa ligar evento → som, sem tocar nas regras.
