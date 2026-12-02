# Sprites

Imagens fornecidas pela equipe (PNG com transparência). O caminho e o formato de cada uma estão declarados em `CatalogoDeAssets` (pacote `gdx`), e o teste `CatalogoDeAssetsTest` falha se um arquivo sumir ou mudar de tamanho.

| Arquivo | Tamanho | Como é usado |
| --- | --- | --- |
| `NAVE/Main Ship - Base - Full health.png` | 48 x 48 | Nave com 3 vidas |
| `NAVE/Main Ship - Base - Slight damage.png` | 48 x 48 | Nave com 2 vidas |
| `NAVE/Main Ship - Base - Damaged.png` | 48 x 48 | Nave com 1 vida |
| `NAVE/Main Ship - Base - Very damaged.png` | 48 x 48 | Nave destruída (fim de jogo) |
| `PERSONAGENS/professorSpriteSheet.png` | 192 x 128 | Professor: 3 x 2 quadros, animação parado |
| `PERSONAGENS/engenheiroSpriteSheet.png` | 2528 x 1686 | Engenheiro: 3 x 2 quadros, animação parado |
| `PERSONAGENS/astronautaSpriteSheet.png` | 1666 x 1686 | Astronauta: 2 x 2 quadros, animação parado |
| `PERSONAGENS/inimigo.png` | 89 x 96 | Inimigo (disco voador), flutuando |
| `asteroid.png` | 96 x 96 | Asteroide, girando devagar |
| `Background/Starry background  - Layer 01..03` | 5760 x 360 | Fundo em três camadas com parallax |

## Gerado por código (não há arquivo)

- **Plataforma de pouso:** anéis e luzes desenhados com `ShapeRenderer`.
- **Chama do propulsor, faíscas, ondas e textos flutuantes:** efeitos desenhados por código.
- **Grade do mapa:** células translúcidas sobre o fundo estrelado.
