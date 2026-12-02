# Fase 4 — Interface gráfica

O jogo da Fase 3 com os sprites e sons escolhidos pela equipe, animações, efeitos, HUD e uma interface toda clicável. As regras (`domain`, `application`) e o ranking em arquivo (`infrastructure`) continuam idênticos aos da Fase 3, conferidos por hash; muda só o pacote `gdx`.

Registro completo (adaptação dos assets, animações, decisões, testes e limitações): [`docs/tutorial.md`](docs/tutorial.md). Capturas de tela: [`docs/evidencias/`](docs/evidencias).

![Partida](docs/evidencias/06-partida-embarque.png)

## Comandos

Na pasta `fases/fase-4-interface-grafica`:

```powershell
.\gradlew.bat clean build                   # compila e roda os 173 testes (sem abrir janela)
.\gradlew.bat :lwjgl3:run --console=plain   # joga
.\gradlew.bat :lwjgl3:capturarTelas         # percorre as telas sozinho e salva capturas em docs/evidencias/
```

Requisitos: JDK 17 a 21 e placa com OpenGL 2.0. Feche o jogo antes de um `clean`: com a janela aberta, o Windows trava o jar do `core`.

## Como jogar

Resgate os passageiros e entregue-os na plataforma em (0,0): ao chegar lá, quem está a bordo desembarca sozinho. Vence quem entregar todos. Cada movimento custa 1 ponto; colisão com asteroide ou inimigo tira 1 vida e 5 pontos. A nave leva 4 passageiros no fácil, 3 no médio e 2 no difícil.

## Controles

Tudo pode ser feito com o mouse; o teclado da Fase 3 continua valendo.

| Tela | Mouse | Teclado |
| --- | --- | --- |
| Todas | botão de som no canto superior direito | `M` liga e desliga o som |
| Menu | clique na opção | setas e `Enter`, ou `1` a `5`; `Esc` sai |
| Resetar ranking | "Sim, apagar" ou "Cancelar" | `S` ou `N` |
| Como jogar | "Voltar ao menu" | `Enter` ou `Esc` |
| Nova missão | botões das dificuldades, `-` e `+` do mapa, "Voltar" e "Decolar!" | digitar o nome, setas, `Enter`, `Esc` |
| Partida | direcional na tela, "Embarcar", "Pausar", "Abortar"; **clique numa célula** dá um passo na direção dela, **clique na nave** embarca | `W` `A` `S` `D` ou setas, `C` ou `Espaço`, `P`, `Q` ou `Esc` |
| Pausa | "Continuar" ou "Abandonar" | `P` ou `Enter`; `Esc` abandona |
| Fim da partida | "Jogar de novo" e "Ver ranking" (ou "Menu") | `R` e `Enter` |
| Ranking | "Nova missão" ou "Menu" | `Enter` ou `Esc` |

## O que é animado

| Elemento | Animação |
| --- | --- |
| Fundo | três camadas de estrelas deslizando em velocidades diferentes (parallax), em todas as telas |
| Nave | desliza entre as células, gira na direção do movimento, chama do propulsor tremulando, sprite muda com as vidas (intacta, arranhada, danificada, destruída) e pisca após colisão |
| Passageiros | animação "parado" das spritesheets (6, 6 e 4 quadros) |
| Inimigos | deslizam até a nova célula e flutuam |
| Asteroides | giram devagar |
| Plataforma | desenhada por código, com luzes piscando |
| Eventos | "+10" e "-5" subindo, anéis no embarque e na entrega, faíscas e tremor de tela na colisão |
| Menu e telas | nave, disco voador e personagens flutuando |

## Assets

Veja `assets/sprites/LEIA-ME.md`, `assets/ui/LEIA-ME.md` e `assets/sons/LEIA-ME.md`. O que não veio em arquivo (plataforma, chama do propulsor, efeitos, botões e ícones) é desenhado por código. **Falta preencher a origem e a licença de cada arquivo em [`assets/CREDITOS.md`](assets/CREDITOS.md).**
