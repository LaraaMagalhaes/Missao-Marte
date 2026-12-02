# Fase 4 — Interface gráfica (em construção)

Ponto de partida da Fase 4: uma cópia da Fase 3 (mesmo código, mesmos 137 testes), mais a pasta `assets/` esperando as imagens e os sons. Por enquanto o jogo ainda desenha quadrados e letras, como na Fase 3.

## Onde colocar os arquivos

```text
fase-4-interface-grafica/
└── assets/
    ├── sprites/      nave, passageiros, perigos, plataforma, chão e fundo (64 x 64, PNG transparente)
    ├── ui/           ícones do HUD e logotipo
    ├── sons/         efeitos e música (.ogg ou .wav)
    └── CREDITOS.md   autor, link e licença de cada arquivo
```

Cada pasta tem um `LEIA-ME.md` com os nomes de arquivo esperados. A lista completa, com dicas de estilo e licença, está em [`docs/fase-4-assets.md`](../../docs/fase-4-assets.md).

## Comandos

Iguais aos da Fase 3, nesta pasta:

```powershell
.\gradlew.bat clean build
.\gradlew.bat :lwjgl3:run --console=plain
```

## Próximos passos

1. Colocar os sprites em `assets/` e preencher `assets/CREDITOS.md`.
2. Carregar as imagens uma única vez e liberá-las no `dispose()`.
3. Trocar os quadrados e letras pelos sprites; HUD com ícones.
4. Animações (nave deslizando entre células, piscar na colisão) e sons ligados aos eventos do turno.
5. Testes novos sem OpenGL e o tutorial da fase.
