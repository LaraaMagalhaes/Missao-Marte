package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.Comando;
import br.edu.unifor.missaomarte.application.EstadoPartida;
import br.edu.unifor.missaomarte.application.Partida;
import br.edu.unifor.missaomarte.application.ResultadoTurno;
import br.edu.unifor.missaomarte.application.ranking.RankingIndisponivelException;
import br.edu.unifor.missaomarte.application.ranking.RegistroRanking;
import br.edu.unifor.missaomarte.domain.ElementoMapa;
import br.edu.unifor.missaomarte.domain.Mapa;
import br.edu.unifor.missaomarte.domain.Missao;
import br.edu.unifor.missaomarte.domain.Nave;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Tela da partida. Não contém regra de jogo (GRASP Controller da interface):
 * traduz a tecla em {@link Comando}, entrega à {@link Partida} e desenha o estado que ela expõe.
 *
 * <p>O jogo continua por turnos, como no console: {@code render()} redesenha o mesmo estado
 * cerca de 60 vezes por segundo, mas o estado só muda dentro de {@code keyDown}, uma vez por
 * tecla válida. Tecla sem comando não executa turno.
 *
 * <p>Pausa: {@code P} congela o {@link RelogioPausavel} da partida e bloqueia os turnos. Minimizar
 * a janela (ou o Android mandar o app para segundo plano) chama {@link #pause()}, que pausa do
 * mesmo jeito. Pausar é coisa da interface, não da regra: não existe {@code Comando} para isso.
 */
public class TelaPartida extends TelaBase {

    // Área da grade (com espaço à esquerda e em cima para as coordenadas) e do painel lateral.
    private static final float GRADE_X = 44f;
    private static final float GRADE_Y = 44f;
    private static final float GRADE_LADO = 500f;
    private static final float PAINEL_X = 568f;
    private static final float PAINEL_LARGURA = 215f;

    private static final Color CELULA = new Color(0.10f, 0.09f, 0.17f, 1f);
    private static final Color LINHA_GRADE = new Color(0.22f, 0.21f, 0.33f, 1f);
    private static final Color CAIXA_FIM = new Color(0.03f, 0.03f, 0.08f, 1f);

    static final int TECLA_PAUSA = Keys.P;

    private final MissaoMarteJogo jogo;
    private final Partida partida;
    private final RelogioPausavel relogio;
    private final GradeTela grade;
    private final MapeadorTeclas mapeador = new MapeadorTeclas();
    private final TextosEventos textosEventos = new TextosEventos();

    private List<String> mensagens = List.of("Decolagem! Resgate os passageiros e entregue-os na plataforma L.");
    private Optional<ResultadoVitoria> vitoria = Optional.empty();
    private String avisoRanking = "";

    /** @param relogio o mesmo relógio entregue à {@code partida}, para que a pausa congele a duração */
    public TelaPartida(MissaoMarteJogo jogo, Partida partida, RelogioPausavel relogio) {
        super(jogo.recursos());
        this.jogo = jogo;
        this.partida = partida;
        this.relogio = relogio;
        this.grade = new GradeTela(partida.missao().mapa(), GRADE_X, GRADE_Y, GRADE_LADO, GRADE_LADO);
    }

    // ------------------------------------------------------------------ entrada

    @Override
    protected InputProcessor criarEntrada() {
        return new InputAdapter() {
            @Override
            public boolean keyDown(int tecla) {
                if (partida.estado().encerrada()) {
                    return teclaNoFim(tecla);
                }
                if (relogio.pausado()) {
                    return teclaNaPausa(tecla);
                }
                if (tecla == TECLA_PAUSA) {
                    relogio.pausar();
                    return true;
                }
                return teclaNoTurno(tecla);
            }
        };
    }

    /** Janela minimizada ou app em segundo plano: pausa a partida em andamento. */
    @Override
    public void pause() {
        super.pause();
        if (!partida.estado().encerrada()) {
            relogio.pausar();
        }
    }

    private boolean teclaNaPausa(int tecla) {
        switch (tecla) {
            case TECLA_PAUSA:
            case Keys.ENTER:
            case Keys.NUMPAD_ENTER:
            case Keys.SPACE:
                relogio.retomar();
                return true;
            case Keys.Q:
            case Keys.ESCAPE:
                partida.executar(Comando.ABORTAR);
                jogo.irPara(new TelaMenu(jogo));
                return true;
            default:
                return false;
        }
    }

    private boolean teclaNoTurno(int tecla) {
        Optional<Comando> comando = mapeador.comandoPara(tecla);
        if (comando.isEmpty()) {
            return false; // tecla sem comando: nenhum turno, nenhum ponto gasto
        }
        ResultadoTurno resultado = partida.executar(comando.get());
        if (resultado.estado() == EstadoPartida.ABORTADA) {
            jogo.irPara(new TelaMenu(jogo));
            return true;
        }
        mensagens = resultado.eventos().stream().map(textosEventos::texto).collect(Collectors.toList());
        if (resultado.estado() == EstadoPartida.VITORIA) {
            registrarVitoria();
        }
        return true;
    }

    private boolean teclaNoFim(int tecla) {
        if (tecla != Keys.ENTER && tecla != Keys.NUMPAD_ENTER && tecla != Keys.SPACE) {
            return false;
        }
        jogo.irPara(vitoria.<Screen>map(resultado -> new TelaRanking(jogo, resultado))
                .orElseGet(() -> new TelaMenu(jogo)));
        return true;
    }

    // Chamado uma única vez: depois da vitória a partida está encerrada e não aceita mais turnos.
    private void registrarVitoria() {
        Optional<RegistroRanking> recordeAnterior = Optional.empty();
        boolean entrou = false;
        try {
            recordeAnterior = jogo.ranking().recorde();
            entrou = jogo.ranking().registrar(partida.resumo());
        } catch (RankingIndisponivelException e) {
            avisoRanking = "Não foi possível salvar o ranking: " + e.getMessage();
        }
        vitoria = Optional.of(new ResultadoVitoria(partida.resumo(), entrou, recordeAnterior));
    }

    // ------------------------------------------------------------------ desenho

    @Override
    protected void desenhar(float delta) {
        Missao missao = partida.missao();
        List<ElementoMapa> elementos = elementosEmOrdemDeDesenho(missao);

        formas(ShapeType.Filled, formas -> {
            formas.setColor(CELULA);
            formas.rect(grade.origemX(), grade.origemY(), grade.lado(), grade.lado());
            float margem = Math.max(2f, grade.celula() * 0.08f);
            for (ElementoMapa elemento : elementos) {
                formas.setColor(AparenciaElemento.cor(elemento.tipo()));
                formas.rect(grade.cantoX(elemento.posicao().x()) + margem, grade.cantoY(elemento.posicao().y()) + margem,
                        grade.celula() - 2 * margem, grade.celula() - 2 * margem);
            }
        });
        formas(ShapeType.Line, this::desenharLinhasDaGrade);

        textos(() -> {
            desenharLetras(elementos);
            desenharCoordenadas(missao.mapa());
            desenharPainel(missao);
            textoCentralizado(mapeador.ajuda(), RecursosGraficos.LARGURA / 2f, 26f, 0.95f, TEXTO_SECUNDARIO);
        });

        if (partida.estado().encerrada()) {
            desenharFimDePartida();
        } else if (relogio.pausado()) {
            desenharPausa();
        }
    }

    /**
     * Do menos para o mais importante: quem vem depois fica por cima na mesma célula.
     * É a mesma precedência do mapa do console (nave > passageiro > asteroide > inimigo > plataforma).
     */
    private static List<ElementoMapa> elementosEmOrdemDeDesenho(Missao missao) {
        List<ElementoMapa> elementos = new ArrayList<>();
        elementos.add(missao.plataforma());
        elementos.addAll(missao.inimigos());
        elementos.addAll(missao.asteroides());
        elementos.addAll(missao.passageirosNaSuperficie());
        elementos.add(missao.nave());
        return elementos;
    }

    private void desenharLinhasDaGrade(ShapeRenderer formas) {
        Mapa mapa = grade.mapa();
        formas.setColor(LINHA_GRADE);
        for (int i = 0; i <= mapa.lado(); i++) {
            float deslocamento = i * grade.celula();
            formas.line(grade.origemX() + deslocamento, grade.origemY(),
                    grade.origemX() + deslocamento, grade.origemY() + grade.lado());
            formas.line(grade.origemX(), grade.origemY() + deslocamento,
                    grade.origemX() + grade.lado(), grade.origemY() + deslocamento);
        }
        // Contorno claro na célula da nave, para achá-la rápido mesmo em mapas grandes.
        Nave nave = partida.missao().nave();
        formas.setColor(Color.WHITE);
        formas.rect(grade.cantoX(nave.posicao().x()), grade.cantoY(nave.posicao().y()), grade.celula(), grade.celula());
    }

    private void desenharLetras(List<ElementoMapa> elementos) {
        float escala = Math.max(0.7f, Math.min(1.8f, grade.celula() / 26f));
        for (ElementoMapa elemento : elementos) {
            letraCentralizada(String.valueOf(AparenciaElemento.simbolo(elemento.tipo())),
                    grade.centroX(elemento.posicao().x()), grade.centroY(elemento.posicao().y()), escala);
        }
    }

    // O BitmapFont posiciona pelo topo; para centralizar na vertical sobe meia altura do texto.
    private void letraCentralizada(String letra, float centroX, float centroY, float escala) {
        BitmapFont fonte = recursos.fonte();
        fonte.getData().setScale(escala);
        fonte.setColor(Color.BLACK);
        GlyphLayout medida = recursos.medidor();
        medida.setText(fonte, letra);
        fonte.draw(recursos.batch(), medida, centroX - medida.width / 2f, centroY + medida.height / 2f);
    }

    private void desenharCoordenadas(Mapa mapa) {
        float escala = grade.celula() >= 30f ? 0.85f : 0.7f;
        for (int valor = mapa.minimo(); valor <= mapa.maximo(); valor++) {
            String rotulo = String.valueOf(valor);
            textoCentralizado(rotulo, grade.centroX(valor), grade.origemY() + grade.lado() + 16f, escala, TEXTO_SECUNDARIO);
            textoCentralizado(rotulo, GRADE_X - 20f, grade.centroY(valor) + 6f, escala, TEXTO_SECUNDARIO);
        }
    }

    private void desenharPainel(Missao missao) {
        Nave nave = missao.nave();
        float x = PAINEL_X;
        float y = 580f;

        texto("MISSÃO MARTE", x, y, 1.5f, DESTAQUE);
        y -= 38f;
        // A bordo + entregues + na superfície = total (ADR-006): os três aparecem juntos.
        String[] linhas = {
            "Piloto: " + partida.piloto(),
            partida.dificuldade().rotulo() + ", mapa " + missao.mapa().lado() + " x " + missao.mapa().lado(),
            "Vidas: " + nave.vidas() + " de " + Nave.VIDAS_INICIAIS + "    Pontos: " + partida.pontuacao(),
            "A bordo: " + nave.quantidadeABordo() + "/" + nave.capacidade(),
            "Entregues: " + missao.passageirosEntregues().size() + "/" + missao.totalPassageiros(),
            "Na superfície: " + missao.passageirosNaSuperficie().size(),
            "Movimentos: " + partida.movimentos() + "    Tempo: " + partida.duracaoSegundos() + " s"
        };
        for (String linha : linhas) {
            texto(linha, x, y, 1f, TEXTO);
            y -= 20f;
        }

        y -= 10f;
        texto("Último turno", x, y, 1f, TEXTO_SECUNDARIO);
        y -= 22f;
        for (String mensagem : mensagens) {
            y -= textoQuebrado(mensagem, x, y, PAINEL_LARGURA, 1f, DESTAQUE) + 8f;
        }
        if (!avisoRanking.isEmpty()) {
            textoQuebrado(avisoRanking, x, y, PAINEL_LARGURA, 1f, ALERTA);
        }

        textoQuebrado(AparenciaElemento.legenda(), x, 190f, PAINEL_LARGURA, 0.95f, TEXTO_SECUNDARIO);
    }

    private void desenharPausa() {
        float largura = 400f;
        float altura = 150f;
        float x = grade.origemX() + (grade.lado() - largura) / 2f;
        float y = grade.origemY() + (grade.lado() - altura) / 2f;
        caixa(x, y, largura, altura, DESTAQUE);

        float centro = x + largura / 2f;
        textos(() -> {
            textoCentralizado("PAUSADO", centro, y + altura - 18f, 2f, DESTAQUE);
            textoCentralizado("O tempo da missão está parado.", centro, y + altura - 66f, 1f, TEXTO);
            textoCentralizado("P, Enter ou Espaço: continuar", centro, y + 52f, 1f, TEXTO_SECUNDARIO);
            textoCentralizado("Q ou Esc: abandonar a missão", centro, y + 30f, 1f, TEXTO_SECUNDARIO);
        });
    }

    private void caixa(float x, float y, float largura, float altura, Color borda) {
        formas(ShapeType.Filled, formas -> {
            formas.setColor(CAIXA_FIM);
            formas.rect(x, y, largura, altura);
        });
        formas(ShapeType.Line, formas -> {
            formas.setColor(borda);
            formas.rect(x, y, largura, altura);
        });
    }

    private void desenharFimDePartida() {
        boolean venceu = partida.estado() == EstadoPartida.VITORIA;
        float largura = 400f;
        float altura = 140f;
        float x = grade.origemX() + (grade.lado() - largura) / 2f;
        float y = grade.origemY() + (grade.lado() - altura) / 2f;
        Color corDestaque = venceu ? SUCESSO : ALERTA;

        caixa(x, y, largura, altura, corDestaque);

        float centro = x + largura / 2f;
        textos(() -> {
            textoCentralizado(venceu ? "MISSÃO CUMPRIDA!" : "GAME OVER", centro, y + altura - 18f, 2f, corDestaque);
            textoCentralizado("Pontuação final: " + partida.pontuacao(), centro, y + altura - 66f, 1.1f, TEXTO);
            textoCentralizado(venceu ? "Enter: ver o ranking" : "Enter: voltar ao menu",
                    centro, y + 34f, 1f, TEXTO_SECUNDARIO);
        });
    }
}
