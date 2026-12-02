package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.Partida;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import br.edu.unifor.missaomarte.domain.Mapa;
import br.edu.unifor.missaomarte.domain.Missao;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;

/**
 * Pergunta nome, dificuldade e tamanho do mapa e cria a {@link Partida}.
 * O estado do formulário e suas regras ficam em {@link FormularioNovaPartida}; a tela só
 * repassa teclas e desenha. A missão é montada pela mesma {@code MissaoFactory} do console.
 */
public class TelaNovaPartida extends TelaBase {

    private final MissaoMarteJogo jogo;
    private final FormularioNovaPartida formulario = new FormularioNovaPartida();
    private float tempo;

    public TelaNovaPartida(MissaoMarteJogo jogo) {
        super(jogo.recursos());
        this.jogo = jogo;
    }

    @Override
    protected InputProcessor criarEntrada() {
        return new InputAdapter() {
            // keyTyped recebe o caractere já traduzido pelo teclado (acentos, maiúsculas);
            // keyDown recebe a tecla física (setas, Enter, Backspace), que não vira caractere útil.
            @Override
            public boolean keyTyped(char caractere) {
                return formulario.digitar(caractere);
            }

            @Override
            public boolean keyDown(int tecla) {
                switch (tecla) {
                    case Keys.BACKSPACE:
                        formulario.apagar();
                        return true;
                    case Keys.LEFT:
                        formulario.dificuldadeAnterior();
                        return true;
                    case Keys.RIGHT:
                        formulario.proximaDificuldade();
                        return true;
                    case Keys.UP:
                        formulario.aumentarMapa();
                        return true;
                    case Keys.DOWN:
                        formulario.diminuirMapa();
                        return true;
                    case Keys.ENTER:
                    case Keys.NUMPAD_ENTER:
                        decolar();
                        return true;
                    case Keys.ESCAPE:
                        jogo.irPara(new TelaMenu(jogo));
                        return true;
                    default:
                        return false;
                }
            }
        };
    }

    private void decolar() {
        Dificuldade dificuldade = formulario.dificuldade();
        Missao missao = jogo.fabrica().criar(dificuldade, formulario.mapa());
        // O relógio da partida começa aqui, como o "Pressione Enter para decolar!" do console.
        // Cada partida tem o seu relógio pausável, compartilhado com a tela para a pausa (P).
        RelogioPausavel relogio = new RelogioPausavel(jogo.relogio());
        Partida partida = new Partida(formulario.piloto(), dificuldade, missao, relogio);
        jogo.irPara(new TelaPartida(jogo, partida, relogio));
    }

    @Override
    protected void desenhar(float delta) {
        tempo += delta;
        float centro = RecursosGraficos.LARGURA / 2f;
        float x = 170f;
        Dificuldade dificuldade = formulario.dificuldade();
        Mapa mapa = formulario.mapa();
        String cursor = ((int) (tempo * 2f)) % 2 == 0 ? "_" : " ";

        textos(() -> {
            textoCentralizado("NOVA MISSÃO", centro, 540f, 2.2f, DESTAQUE);

            texto("Nome do piloto", x, 450f, 1f, TEXTO_SECUNDARIO);
            String nome = formulario.nomeDigitado();
            texto(nome + cursor, x, 425f, 1.6f, TEXTO);
            if (nome.isEmpty()) {
                texto("(vazio: " + FormularioNovaPartida.PILOTO_PADRAO + ")", x + 30f, 421f, 1f, TEXTO_SECUNDARIO);
            }

            texto("Dificuldade", x, 360f, 1f, TEXTO_SECUNDARIO);
            texto("<  " + dificuldade.rotulo() + "  >", x, 335f, 1.6f, TEXTO);
            texto(String.format("Pontos iniciais: %d   Passageiros: %d   Asteroides: %d   Inimigos: %d",
                    dificuldade.pontuacaoInicial(), dificuldade.quantidadePassageiros(),
                    dificuldade.quantidadeAsteroides(), dificuldade.quantidadeInimigos()),
                    x, 302f, 1f, TEXTO_SECUNDARIO);
            texto(String.format("Capacidade da nave: %d   Viagens até a plataforma: pelo menos %d",
                    dificuldade.capacidadeNave(), dificuldade.viagensNecessarias()),
                    x, 282f, 1f, TEXTO_SECUNDARIO);

            texto("Tamanho do mapa", x, 240f, 1f, TEXTO_SECUNDARIO);
            texto(String.format("%d   (%d x %d, de %d a %d)", formulario.raio(), mapa.lado(), mapa.lado(),
                    mapa.minimo(), mapa.maximo()), x, 215f, 1.6f, TEXTO);
            texto(String.format("Mínimo para %s: %d   Máximo na janela: %d", dificuldade.rotulo(),
                    formulario.raioMinimo(), FormularioNovaPartida.RAIO_MAXIMO_NA_TELA),
                    x, 180f, 1f, TEXTO_SECUNDARIO);

            textoCentralizado("Digite o nome   |   Setas esquerda/direita: dificuldade   |   Setas cima/baixo: mapa",
                    centro, 90f, 1f, TEXTO_SECUNDARIO);
            textoCentralizado("Enter: decolar   |   Esc: voltar ao menu", centro, 62f, 1f, DESTAQUE);
        });
    }
}
