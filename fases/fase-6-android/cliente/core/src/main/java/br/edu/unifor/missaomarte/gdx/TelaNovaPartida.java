package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.domain.Dificuldade;
import br.edu.unifor.missaomarte.domain.Mapa;
import br.edu.unifor.missaomarte.domain.TipoElemento;
import br.edu.unifor.missaomarte.gdx.Botao.Estilo;
import br.edu.unifor.missaomarte.gdx.VisualDaNave.EstagioDano;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import java.util.EnumMap;
import java.util.Map;

/**
 * Pergunta nome, dificuldade e tamanho do mapa e cria a partida.
 * O estado e as regras do formulário ficam em {@link FormularioNovaPartida}; a tela só repassa
 * teclas e cliques e desenha. Tudo é clicável: as três dificuldades, os botões − e + do mapa,
 * Voltar e Decolar. O teclado continua funcionando como na Fase 3.
 */
public class TelaNovaPartida extends TelaBase {

    private static final float PAINEL_X = 90f;
    private static final float PAINEL_LARGURA = 620f;
    private static final float CAMPO_X = 130f;
    private static final float CAMPO_LARGURA = 540f;

    private final FormularioNovaPartida formulario = new FormularioNovaPartida();
    private final Map<Dificuldade, Botao> botoesDificuldade = new EnumMap<>(Dificuldade.class);
    /** O jogador clicou ou digitou no nome: o campo fica destacado, com cursor (retorno visual no desktop). */
    private boolean editandoNome;

    public TelaNovaPartida(MissaoMarteJogo jogo) {
        super(jogo);
        // Conectado, o piloto é o nome da conta: o resultado vai para o servidor em nome dela.
        jogo.conta().nome().ifPresent(formulario::usarNomeDaConta);
        float largura = (CAMPO_LARGURA - 20f) / 3f;
        Dificuldade[] dificuldades = Dificuldade.values();
        for (int i = 0; i < dificuldades.length; i++) {
            Dificuldade dificuldade = dificuldades[i];
            botoesDificuldade.put(dificuldade, botoes.adicionar(new Botao(dificuldade.rotulo(),
                    CAMPO_X + i * (largura + 10f), 334f, largura, 40f, Estilo.SECUNDARIO,
                    () -> formulario.selecionar(dificuldade))));
        }
        botoes.adicionar(new Botao("-", CAMPO_X, 200f, 44f, 40f, Estilo.SECUNDARIO, formulario::diminuirMapa));
        botoes.adicionar(new Botao("+", CAMPO_X + 240f, 200f, 44f, 40f, Estilo.SECUNDARIO, formulario::aumentarMapa));
        botoes.adicionar(new Botao("Voltar", CAMPO_X, 98f, 170f, 46f, Estilo.SECUNDARIO, this::voltar));
        botoes.adicionar(new Botao("Decolar!", CAMPO_X + CAMPO_LARGURA - 170f, 98f, 170f, 46f, Estilo.PRINCIPAL,
                this::decolar));
    }

    @Override
    protected InputProcessor criarEntrada() {
        return new InputAdapter() {
            // keyTyped recebe o caractere já traduzido pelo teclado (acentos, maiúsculas);
            // keyDown recebe a tecla física (setas, Enter, Backspace), que não vira caractere útil.
            @Override
            public boolean keyTyped(char caractere) {
                editandoNome = true;
                return formulario.digitar(caractere);
            }

            // Fase 6: no celular, tocar no campo do nome abre a caixa de texto do sistema.
            @Override
            public boolean touchDown(int telaX, int telaY, int ponteiro, int botao) {
                Vector2 mundo = recursos.paraMundo(telaX, telaY);
                boolean noCampo = mundo.x >= CAMPO_X && mundo.x <= CAMPO_X + CAMPO_LARGURA
                        && mundo.y >= 418f && mundo.y <= 460f;
                if (!noCampo || formulario.nomeDaConta()) {
                    return false;
                }
                // Desktop: o clique destaca o campo e o teclado do computador digita. Celular: abre a caixa do sistema.
                editandoNome = true;
                pedirTexto("Nome do piloto", formulario.nomeDigitado(), false, formulario::definirNome);
                return true;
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
                        voltar();
                        return true;
                    default:
                        return false;
                }
            }
        };
    }

    private void voltar() {
        jogo.irPara(new TelaMenu(jogo));
    }

    private void decolar() {
        // O relógio da partida começa aqui, como o "Pressione Enter para decolar!" do console.
        jogo.irPara(TelaPartida.nova(jogo, formulario.piloto(), formulario.dificuldade(), formulario.mapa()));
    }

    @Override
    protected void desenhar(float delta) {
        Dificuldade dificuldade = formulario.dificuldade();
        botoesDificuldade.forEach((opcao, botao) ->
                botao.estilo(opcao == dificuldade ? Estilo.PRINCIPAL : Estilo.SECUNDARIO));
        Mapa mapa = formulario.mapa();
        String nome = formulario.nomeDigitado();
        boolean cursorVisivel = ((int) (tempo * 2f)) % 2 == 0;

        painel(PAINEL_X, 80f, PAINEL_LARGURA, 440f);
        formas(ShapeType.Filled, formas -> {
            formas.setColor(0.02f, 0.02f, 0.08f, 0.9f);
            Pincel.arredondado(formas, CAMPO_X, 418f, CAMPO_LARGURA, 42f, 8f);
            formas.setColor(0.02f, 0.02f, 0.08f, 0.9f);
            Pincel.arredondado(formas, CAMPO_X + 54f, 200f, 176f, 40f, 8f);
        });
        formas(ShapeType.Line, formas -> {
            // Em edição, a borda fica destacada (e mais grossa), como nos campos da tela de conta.
            formas.setColor(editandoNome && !formulario.nomeDaConta() ? DESTAQUE : CIANO);
            Pincel.contornoArredondado(formas, CAMPO_X, 418f, CAMPO_LARGURA, 42f, 8f);
            if (editandoNome && !formulario.nomeDaConta()) {
                Pincel.contornoArredondado(formas, CAMPO_X + 1f, 419f, CAMPO_LARGURA - 2f, 40f, 7f);
            }
        });

        desenharPrevia();

        textos(() -> {
            tituloCentralizado("NOVA MISSÃO", 400f, 572f, 2.4f, DESTAQUE);

            texto("NOME DO PILOTO", CAMPO_X, 486f, 0.9f, TEXTO_SECUNDARIO);
            if (formulario.nomeDaConta()) {
                texto(nome, CAMPO_X + 14f, 449f, 1.4f, CIANO);
                texto("conta conectada: resultado vai para o servidor", CAMPO_X + 250f, 444f, 0.85f,
                        TEXTO_SECUNDARIO);
            } else if (nome.isEmpty() && editandoNome) {
                // Clicou no campo no desktop: cursor piscando e a dica de onde digitar.
                texto(cursorVisivel ? "_" : "", CAMPO_X + 14f, 449f, 1.4f, TEXTO);
                texto(jogo.modo().tecladoNativo() ? "Digite o nome na caixa que abriu"
                        : "Digite seu nome pelo teclado do computador", CAMPO_X + 40f, 447f, 1.1f, TEXTO_SECUNDARIO);
            } else if (nome.isEmpty()) {
                texto("Clique aqui e digite seu nome (vazio: " + FormularioNovaPartida.PILOTO_PADRAO + ")",
                        CAMPO_X + 14f, 447f, 1.1f, TEXTO_SECUNDARIO);
            } else {
                texto(nome + (cursorVisivel ? "_" : ""), CAMPO_X + 14f, 449f, 1.4f, TEXTO);
            }

            texto("DIFICULDADE", CAMPO_X, 400f, 0.9f, TEXTO_SECUNDARIO);
            texto(String.format("%d pontos iniciais   |   %d passageiros   |   %d asteroide(s) e %d inimigo(s)",
                    dificuldade.pontuacaoInicial(), dificuldade.quantidadePassageiros(),
                    dificuldade.quantidadeAsteroides(), dificuldade.quantidadeInimigos()),
                    CAMPO_X, 318f, 0.9f, TEXTO);
            texto(String.format("Nave para %d passageiros: pelo menos %d viagem(ns) até a plataforma",
                    dificuldade.capacidadeNave(), dificuldade.viagensNecessarias()),
                    CAMPO_X, 298f, 0.9f, TEXTO_SECUNDARIO);

            texto("TAMANHO DO MAPA", CAMPO_X, 262f, 0.9f, TEXTO_SECUNDARIO);
            textoCentralizado(mapa.lado() + " x " + mapa.lado(), CAMPO_X + 142f, 230f, 1.4f, TEXTO);
            texto(String.format("mínimo para %s: %d x %d   |   máximo: %d x %d", dificuldade.rotulo(),
                    2 * formulario.raioMinimo() + 1, 2 * formulario.raioMinimo() + 1,
                    2 * FormularioNovaPartida.RAIO_MAXIMO_NA_TELA + 1, 2 * FormularioNovaPartida.RAIO_MAXIMO_NA_TELA + 1),
                    CAMPO_X + 300f, 228f, 0.85f, TEXTO_SECUNDARIO);

            textoCentralizado(formulario.nomeDaConta()
                            ? "Teclado: setas mudam dificuldade e mapa, Enter decola, Esc volta"
                            : "Teclado: digite o nome, setas mudam dificuldade e mapa, Enter decola, Esc volta",
                    400f, 66f, 0.85f, TEXTO_SECUNDARIO);
        });
    }

    /** Nave e passageiros animados acima do painel, só para dar vida à tela. */
    private void desenharPrevia() {
        SpriteBatch batch = recursos.batch();
        batch.begin();
        float flutuar = MathUtils.sin(tempo * 2.2f) * 5f;
        TextureRegion nave = assets.nave(EstagioDano.INTACTA);
        batch.draw(nave, 600f, 524f + flutuar, 24f, 24f, 48f, 48f, 1.1f, 1.1f, -15f);
        TipoElemento[] tipos = {TipoElemento.PROFESSOR, TipoElemento.ENGENHEIRO, TipoElemento.ASTRONAUTA};
        for (int i = 0; i < tipos.length; i++) {
            TextureRegion quadro = assets.passageiro(tipos[i], tempo + i * 0.4f);
            float altura = 54f;
            float largura = altura * quadro.getRegionWidth() / quadro.getRegionHeight();
            batch.draw(quadro, 118f + i * 40f - largura / 2f, 522f, largura, altura);
        }
        batch.end();
    }
}
