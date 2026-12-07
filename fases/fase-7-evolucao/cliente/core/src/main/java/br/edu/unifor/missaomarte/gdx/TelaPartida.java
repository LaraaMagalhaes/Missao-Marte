package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.Comando;
import br.edu.unifor.missaomarte.application.EstadoPartida;
import br.edu.unifor.missaomarte.application.EventoPartida;
import br.edu.unifor.missaomarte.application.Partida;
import br.edu.unifor.missaomarte.application.ResultadoTurno;
import br.edu.unifor.missaomarte.application.ranking.RankingIndisponivelException;
import br.edu.unifor.missaomarte.application.ranking.RegistroRanking;
import br.edu.unifor.missaomarte.application.servidor.ContaDoJogador;
import br.edu.unifor.missaomarte.application.servidor.FalhaServidor;
import br.edu.unifor.missaomarte.domain.Asteroide;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import br.edu.unifor.missaomarte.domain.Inimigo;
import br.edu.unifor.missaomarte.domain.Mapa;
import br.edu.unifor.missaomarte.domain.Missao;
import br.edu.unifor.missaomarte.domain.Nave;
import br.edu.unifor.missaomarte.domain.Passageiro;
import br.edu.unifor.missaomarte.domain.Posicao;
import br.edu.unifor.missaomarte.gdx.Botao.Estilo;
import br.edu.unifor.missaomarte.gdx.EfeitosVisuais.Efeito;
import br.edu.unifor.missaomarte.gdx.EfeitosVisuais.Tom;
import br.edu.unifor.missaomarte.gdx.SonsDaPartida.Som;
import br.edu.unifor.missaomarte.gdx.toque.AreaDeToque;
import br.edu.unifor.missaomarte.gdx.toque.ControleDeToque;
import br.edu.unifor.missaomarte.gdx.toque.LayoutDeToque;
import br.edu.unifor.missaomarte.gdx.toque.RepeticaoDeToque;
import com.badlogic.gdx.Input.Buttons;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Tela da partida. Não contém regra de jogo (GRASP Controller da interface): traduz tecla,
 * botão ou clique em {@link Comando}, entrega à {@link Partida} e desenha o estado que ela expõe.
 *
 * <p>O jogo continua por turnos: o estado só muda em um comando. Tudo o que se move entre um
 * turno e outro é aparência: a nave e os inimigos deslizam até a célula nova ({@link Deslocamento}),
 * os passageiros têm animação "parado", o asteroide gira, a plataforma pulsa, e os eventos do turno
 * viram efeitos ({@link EfeitosVisuais}) e sons ({@link SonsDaPartida}). Na pausa, nada disso anda.
 *
 * <p>Entrada: teclado (como na Fase 3), direcional e botões na tela, ou clique numa célula
 * ({@link CliqueNaGrade}): na nave, embarca; em outra célula, dá um passo na direção dela.
 *
 * <p>Fim da partida (Fase 5): para onde vai o resultado é decidido pela {@link ContaDoJogador}.
 * Convidado grava a vitória no ranking local, como antes; conectado envia vitória ou derrota ao
 * servidor. Enquanto o envio não volta, Enter e os botões do fim ficam parados; se falhar, a tela
 * mostra o motivo e oferece "Tentar de novo" ({@code T}).
 */
public class TelaPartida extends TelaBase {

    static final int TECLA_PAUSA = Keys.P;

    // Área da grade e do painel lateral, em unidades do mundo.
    private static final float GRADE_X = 20f;
    private static final float GRADE_Y = 40f;
    private static final float GRADE_LADO = 520f;
    private static final float PAINEL_X = 556f;
    private static final float PAINEL_LARGURA = 234f;

    private static final float DURACAO_PASSO_NAVE = 0.16f;
    private static final float DURACAO_PASSO_INIMIGO = 0.22f;
    private static final float TREMOR_MAXIMO = 7f;

    // Tamanho de cada sprite em relação à célula (os PNGs têm margens transparentes diferentes).
    private static final float ESCALA_NAVE = 1.25f;
    private static final float ESCALA_ASTEROIDE = 1.55f;
    private static final float ESCALA_INIMIGO = 1.0f;
    private static final float ESCALA_PASSAGEIRO = 1.0f;

    private static final Color CELULA = new Color(0.06f, 0.05f, 0.15f, 0.55f);
    private static final Color CELULA_ALTERNADA = new Color(0.10f, 0.08f, 0.22f, 0.55f);
    private static final Color LINHA_GRADE = new Color(0.45f, 0.65f, 1f, 0.16f);
    private static final Color ESCURECER = new Color(0f, 0f, 0f, 0.55f);

    private final Partida partida;
    private final RelogioPausavel relogio;
    private final GradeTela grade;
    private final MapeadorTeclas mapeador = new MapeadorTeclas();
    private final TextosEventos textosEventos = new TextosEventos();
    private final EfeitosVisuais efeitos = new EfeitosVisuais();

    private final Deslocamento desenhoNave;
    private final Map<Inimigo, Deslocamento> desenhoInimigos = new IdentityHashMap<>();
    private float rotacaoNave;
    private float rotacaoAlvo;
    /** Relógio das animações; para na pausa. */
    private float tempoAnimado;

    private List<String> mensagens = List.of("Decolagem! Resgate os passageiros e entregue-os na plataforma.");
    private Optional<ResultadoVitoria> vitoria = Optional.empty();
    private String avisoRanking = "";
    private Optional<Posicao> celulaSobMouse = Optional.empty();

    private final List<Botao> controles = new ArrayList<>();
    private final List<Botao> botoesDaPausa = new ArrayList<>();
    private final List<Botao> botoesDoFim = new ArrayList<>();
    /** Envio do resultado ao servidor (só quando conectado). */
    private final ChamadaAoServidor<Void> envio = new ChamadaAoServidor<>();
    private Botao tentarEnviar;
    /** Controles grandes do modo toque; vazio no desktop e em telas sem sobra à direita (4:3). */
    private Optional<LayoutDeToque> layoutDeToque = Optional.empty();
    private float larguraDoLayout = -1f;
    private final RepeticaoDeToque repeticao = new RepeticaoDeToque();
    private Botao botaoSeta(String nome, float x, float y, Comando comando) {
        Botao botao = new Botao(nome, x, y, 38f, 38f, Estilo.ICONE, () -> jogar(comando));
        controles.add(botoes.adicionar(botao));
        return botao;
    }

    /** @param relogio o mesmo relógio entregue à {@code partida}, para que a pausa congele a duração */
    public TelaPartida(MissaoMarteJogo jogo, Partida partida, RelogioPausavel relogio) {
        super(jogo);
        this.partida = partida;
        this.relogio = relogio;
        this.grade = new GradeTela(partida.missao().mapa(), GRADE_X, GRADE_Y, GRADE_LADO, GRADE_LADO);

        Posicao nave = partida.missao().nave().posicao();
        desenhoNave = Deslocamento.parado(grade.centroX(nave.x()), grade.centroY(nave.y()));
        for (Inimigo inimigo : partida.missao().inimigos()) {
            desenhoInimigos.put(inimigo, Deslocamento.parado(
                    grade.centroX(inimigo.posicao().x()), grade.centroY(inimigo.posicao().y())));
        }
        criarBotoes();
    }

    /** Monta a missão com a fábrica do jogo e abre a partida (usado pela nova missão e por "Jogar de novo"). */
    static TelaPartida nova(MissaoMarteJogo jogo, String piloto, Dificuldade dificuldade, Mapa mapa) {
        Missao missao = jogo.fabrica().criar(dificuldade, mapa);
        // Cada partida tem o seu relógio pausável, compartilhado com a tela para a pausa.
        RelogioPausavel relogio = new RelogioPausavel(jogo.relogio());
        return new TelaPartida(jogo, new Partida(piloto, dificuldade, missao, relogio), relogio);
    }

    private void criarBotoes() {
        botaoSeta("CIMA", 606f, 128f, Comando.CIMA);
        botaoSeta("ESQUERDA", 564f, 86f, Comando.ESQUERDA);
        botaoSeta("DIREITA", 648f, 86f, Comando.DIREITA);
        botaoSeta("BAIXO", 606f, 44f, Comando.BAIXO);
        controles.add(botoes.adicionar(new Botao("Embarcar", 698f, 128f, 84f, 38f, Estilo.PRINCIPAL,
                () -> jogar(Comando.EMBARCAR))));
        controles.add(botoes.adicionar(new Botao("Pausar", 698f, 86f, 84f, 38f, Estilo.SECUNDARIO, this::pausar)));
        controles.add(botoes.adicionar(new Botao("Abortar", 698f, 44f, 84f, 38f, Estilo.PERIGO,
                () -> jogar(Comando.ABORTAR))));

        float centro = GRADE_X + GRADE_LADO / 2f;
        botoesDaPausa.add(botoes.adicionar(new Botao("Continuar", centro - 150f, 238f, 140f, 44f, Estilo.PRINCIPAL,
                relogio::retomar)));
        botoesDaPausa.add(botoes.adicionar(new Botao("Abandonar", centro + 10f, 238f, 140f, 44f, Estilo.PERIGO,
                this::abandonar)));

        botoesDoFim.add(botoes.adicionar(new Botao("Jogar de novo", centro - 160f, 188f, 150f, 44f,
                Estilo.SECUNDARIO, this::jogarDeNovo)));
        botoesDoFim.add(botoes.adicionar(new Botao("Continuar", centro + 10f, 188f, 150f, 44f,
                Estilo.PRINCIPAL, this::concluir)));
        tentarEnviar = botoes.adicionar(new Botao("Tentar de novo", centro - 80f, 138f, 160f, 40f,
                Estilo.PRINCIPAL, this::enviarResultado));
        atualizarBotoes();
    }

    private void atualizarBotoes() {
        boolean encerrada = partida.estado().encerrada();
        boolean pausada = relogio.pausado() && !encerrada;
        atualizarLayoutDeToque();
        // Com os controles grandes do modo toque, os pequenos do painel somem (seriam duplicados).
        controles.forEach(botao -> botao.habilitado(!encerrada && !pausada && layoutDeToque.isEmpty()));
        botoesDaPausa.forEach(botao -> botao.habilitado(pausada));
        // Enquanto o resultado está indo para o servidor, o jogador espera a resposta.
        botoesDoFim.forEach(botao -> botao.habilitado(encerrada && !envio.ocupada()));
        botoesDoFim.get(1).rotulo(partida.estado() == EstadoPartida.VITORIA ? "Ver ranking" : "Menu");
        tentarEnviar.habilitado(encerrada && envio.podeTentarDeNovo());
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
                    pausar();
                    return true;
                }
                Optional<Comando> comando = mapeador.comandoPara(tecla);
                comando.ifPresent(TelaPartida.this::jogar);
                return comando.isPresent(); // tecla sem comando: nenhum turno, nenhum ponto gasto
            }

            @Override
            public boolean mouseMoved(int telaX, int telaY) {
                Vector2 mundo = recursos.paraMundo(telaX, telaY);
                celulaSobMouse = jogando() ? grade.posicaoEm(mundo.x, mundo.y) : Optional.empty();
                mudarCursor(celulaSobMouse.isPresent());
                return celulaSobMouse.isPresent();
            }

            @Override
            public boolean touchDown(int telaX, int telaY, int ponteiro, int botao) {
                if (botao == Buttons.RIGHT) {
                    return continuarSegurando(telaX, telaY, ponteiro);
                }
                if (botao != Buttons.LEFT) {
                    return false;
                }
                Vector2 mundo = recursos.paraMundo(telaX, telaY);
                Optional<ControleDeToque> controle = layoutDeToque.flatMap(layout -> layout.controleEm(mundo.x, mundo.y));
                if (controle.isPresent()) {
                    acionar(controle.get(), ponteiro);
                    return true;
                }
                if (!jogando()) {
                    return false;
                }
                Optional<Posicao> clicada = grade.posicaoEm(mundo.x, mundo.y);
                clicada.ifPresent(celula ->
                        jogar(CliqueNaGrade.comandoPara(partida.missao().nave().posicao(), celula)));
                return clicada.isPresent();
            }

            @Override
            public boolean touchUp(int telaX, int telaY, int ponteiro, int botao) {
                repeticao.soltar(ponteiro);
                return false;
            }

            @Override
            public boolean touchDragged(int telaX, int telaY, int ponteiro) {
                // Dedo escorregou para fora da seta: para de repetir, como soltar a tecla.
                Vector2 mundo = recursos.paraMundo(telaX, telaY);
                Optional<ControleDeToque> sob = layoutDeToque.flatMap(layout -> layout.controleEm(mundo.x, mundo.y));
                if (sob.isEmpty() || !repeticao.pressionadoPor(ponteiro, sob.get())) {
                    repeticao.soltar(ponteiro);
                }
                return false;
            }
        };
    }

    // ------------------------------------------------------------------ modo toque

    /** Mapa e painel no meio; as sobras dos dois lados recebem o direcional e os botões de ação. */
    @Override
    protected RecursosGraficos.Alinhamento alinhamento() {
        return RecursosGraficos.Alinhamento.CENTRO;
    }

    /**
     * Botão direito sobre uma seta: o Moonlight (jogo transmitido do PC para um iPad) transforma o
     * dedo parado por 0,65 s em "soltar o esquerdo e apertar o direito". Sem isto, segurar a seta
     * pararia de repetir nesse instante. A repetição continua no ritmo normal, sem passo extra;
     * botões de ação e o mapa ignoram o direito, então ele nunca joga um turno a mais.
     */
    private boolean continuarSegurando(int telaX, int telaY, int ponteiro) {
        if (!jogando()) {
            return false;
        }
        Vector2 mundo = recursos.paraMundo(telaX, telaY);
        Optional<ControleDeToque> seta = layoutDeToque
                .flatMap(layout -> layout.controleEm(mundo.x, mundo.y))
                .filter(ControleDeToque::repete);
        seta.ifPresent(controle -> repeticao.continuar(ponteiro, controle));
        return seta.isPresent();
    }

    /** Recalcula o layout só quando a largura do mundo muda (janela redimensionada ou girada). */
    private void atualizarLayoutDeToque() {
        float largura = jogo.modo().toque() ? recursos.larguraDoMundo() : RecursosGraficos.LARGURA;
        if (largura != larguraDoLayout) {
            larguraDoLayout = largura;
            layoutDeToque = jogo.modo().toque() ? LayoutDeToque.para(largura) : Optional.empty();
            repeticao.soltarTodos();
        }
    }

    /** Um controle tocado: o mesmo efeito da tecla correspondente. As setas entram na repetição. */
    private void acionar(ControleDeToque controle, int ponteiro) {
        assets.tocar(Som.CLIQUE);
        if (!jogando()) {
            return;
        }
        if (controle == ControleDeToque.PAUSAR) {
            pausar();
            return;
        }
        controle.comando().ifPresent(this::jogar);
        repeticao.pressionar(ponteiro, controle);
    }

    /** Passos das setas seguradas neste quadro; parado, ninguém repete. */
    private void repetirSetas(float delta) {
        if (!jogando()) {
            repeticao.soltarTodos();
            return;
        }
        for (ControleDeToque controle : repeticao.avancar(delta)) {
            controle.comando().ifPresent(this::jogar);
        }
    }

    /**
     * Controles no jeito dos de celular: à esquerda, um direcional em cruz sobre uma base redonda
     * translúcida; à direita, botões redondos com sombra (Embarcar, Abortar, Pausar). Botão
     * apertado clareia; fora de jogo (pausa, fim), tudo fica esmaecido.
     */
    private void desenharControlesDeToque(LayoutDeToque layout) {
        boolean ativo = jogando();
        float transparencia = ativo ? 1f : 0.45f;
        float cx = layout.centroDoDirecionalX();
        float cy = layout.centroDoDirecionalY();
        float celula = layout.area(ControleDeToque.CIMA).largura();

        formas(ShapeType.Filled, formas -> {
            // Base do direcional e cruz (miolo + braços), como a peça de um controle de videogame.
            formas.setColor(0.05f, 0.04f, 0.13f, 0.55f * transparencia);
            formas.circle(cx, cy, celula * 1.95f, 48);
            formas.setColor(0f, 0f, 0f, 0.35f * transparencia);
            Pincel.arredondado(formas, cx - celula / 2f + 3f, cy - 1.5f * celula - 4f, celula, 3f * celula, 10f);
            Pincel.arredondado(formas, cx - 1.5f * celula + 3f, cy - celula / 2f - 4f, 3f * celula, celula, 10f);
            formas.setColor(new Color(0.16f, 0.17f, 0.38f, 0.95f * transparencia));
            Pincel.arredondado(formas, cx - celula / 2f, cy - 1.5f * celula, celula, 3f * celula, 10f);
            Pincel.arredondado(formas, cx - 1.5f * celula, cy - celula / 2f, 3f * celula, celula, 10f);
            for (ControleDeToque seta : new ControleDeToque[] {
                ControleDeToque.CIMA, ControleDeToque.ESQUERDA, ControleDeToque.BAIXO, ControleDeToque.DIREITA}) {
                if (repeticao.pressionado(seta)) {
                    AreaDeToque area = layout.area(seta);
                    formas.setColor(0.35f, 0.40f, 0.75f, 0.95f);
                    Pincel.arredondado(formas, area.x(), area.y(), area.largura(), area.altura(), 10f);
                }
            }
            formas.setColor(0.10f, 0.11f, 0.26f, transparencia);
            formas.circle(cx, cy, celula * 0.28f, 24);
            formas.setColor(1f, 1f, 1f, 0.9f * transparencia);
            for (ControleDeToque seta : new ControleDeToque[] {
                ControleDeToque.CIMA, ControleDeToque.ESQUERDA, ControleDeToque.BAIXO, ControleDeToque.DIREITA}) {
                AreaDeToque area = layout.area(seta);
                Pincel.seta(formas, area.centroX(), area.centroY(), area.largura() * 0.42f, anguloDaSeta(seta));
            }

            // Botões de ação redondos.
            for (ControleDeToque acao : new ControleDeToque[] {
                ControleDeToque.EMBARCAR, ControleDeToque.ABORTAR, ControleDeToque.PAUSAR}) {
                AreaDeToque area = layout.area(acao);
                float raio = area.largura() / 2f;
                Color cor = new Color(corDoEstilo(estiloDoControle(acao)));
                cor.a *= transparencia;
                formas.setColor(0f, 0f, 0f, 0.35f * transparencia);
                formas.circle(area.centroX() + 3f, area.centroY() - 4f, raio, 40);
                formas.setColor(cor);
                formas.circle(area.centroX(), area.centroY(), raio, 40);
                formas.setColor(1f, 1f, 1f, 0.12f * transparencia);
                formas.circle(area.centroX() - raio * 0.25f, area.centroY() + raio * 0.25f, raio * 0.55f, 32);
            }
            // Pausar: o símbolo de pausa (duas barras) no lugar do texto.
            AreaDeToque pausar = layout.area(ControleDeToque.PAUSAR);
            float barra = pausar.largura() * 0.12f;
            float alturaBarra = pausar.largura() * 0.40f;
            formas.setColor(1f, 1f, 1f, 0.95f * transparencia);
            formas.rect(pausar.centroX() - barra * 1.6f, pausar.centroY() - alturaBarra / 2f, barra, alturaBarra);
            formas.rect(pausar.centroX() + barra * 0.6f, pausar.centroY() - alturaBarra / 2f, barra, alturaBarra);
        });
        formas(ShapeType.Line, formas -> {
            formas.setColor(BORDA_PAINEL.r, BORDA_PAINEL.g, BORDA_PAINEL.b, BORDA_PAINEL.a * transparencia);
            formas.circle(cx, cy, celula * 1.95f, 48);
            for (ControleDeToque acao : new ControleDeToque[] {
                ControleDeToque.EMBARCAR, ControleDeToque.ABORTAR, ControleDeToque.PAUSAR}) {
                AreaDeToque area = layout.area(acao);
                formas.circle(area.centroX(), area.centroY(), area.largura() / 2f, 40);
            }
        });
        textos(() -> {
            Color cor = new Color(1f, 1f, 1f, transparencia);
            AreaDeToque embarcar = layout.area(ControleDeToque.EMBARCAR);
            textoCentralizado("Embarcar", embarcar.centroX(), embarcar.centroY() + 8f, embarcar.largura() / 96f, cor);
            AreaDeToque abortar = layout.area(ControleDeToque.ABORTAR);
            textoCentralizado("Abortar", abortar.centroX(), abortar.centroY() + 7f, abortar.largura() / 85f, cor);
        });
    }

    private static Botao.Estilo estiloDoControle(ControleDeToque controle) {
        return switch (controle) {
            case EMBARCAR -> Botao.Estilo.PRINCIPAL;
            case ABORTAR -> Botao.Estilo.PERIGO;
            default -> Botao.Estilo.SECUNDARIO;
        };
    }

    private static float anguloDaSeta(ControleDeToque seta) {
        return switch (seta) {
            case CIMA -> 90f;
            case ESQUERDA -> 180f;
            case BAIXO -> 270f;
            default -> 0f;
        };
    }

    private boolean jogando() {
        return !partida.estado().encerrada() && !relogio.pausado();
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
                abandonar();
                return true;
            default:
                return false;
        }
    }

    private boolean teclaNoFim(int tecla) {
        if (envio.ocupada()) {
            return true; // Enter e R esperam a resposta do servidor
        }
        if (tecla == Keys.ENTER || tecla == Keys.NUMPAD_ENTER || tecla == Keys.SPACE) {
            concluir();
            return true;
        }
        if (tecla == Keys.R) {
            jogarDeNovo();
            return true;
        }
        if (tecla == Keys.T && envio.podeTentarDeNovo()) {
            enviarResultado();
            return true;
        }
        if (tecla == Keys.ESCAPE) {
            // Fase 6: Esc (e a tecla Voltar do Android) no fim da partida volta ao menu.
            jogo.irPara(new TelaMenu(jogo));
            return true;
        }
        return false;
    }

    /** Janela minimizada ou app em segundo plano: pausa a partida em andamento. */
    @Override
    public void pause() {
        super.pause();
        if (!partida.estado().encerrada()) {
            relogio.pausar();
        }
    }

    private void pausar() {
        relogio.pausar();
        celulaSobMouse = Optional.empty();
    }

    private void abandonar() {
        partida.executar(Comando.ABORTAR);
        jogo.irPara(new TelaMenu(jogo));
    }

    private void concluir() {
        boolean venceu = partida.estado() == EstadoPartida.VITORIA;
        if (envio.estado() != ChamadaAoServidor.Estado.OCIOSA) {
            // Partida de quem estava conectado.
            if (!jogo.conta().conectado()) {
                jogo.irPara(new TelaMenu(jogo, ContaDoJogador.SESSAO_EXPIRADA, ALERTA));
            } else if (venceu) {
                jogo.irPara(envio.pronta() ? new TelaRankingGlobal(jogo, partida.resumo()) : new TelaRankingGlobal(jogo));
            } else {
                jogo.irPara(new TelaMenu(jogo));
            }
            return;
        }
        jogo.irPara(vitoria.<Screen>map(resultado -> new TelaRanking(jogo, resultado))
                .orElseGet(() -> new TelaMenu(jogo)));
    }

    private void jogarDeNovo() {
        jogo.irPara(nova(jogo, partida.piloto(), partida.dificuldade(), partida.missao().mapa()));
    }

    // ------------------------------------------------------------------ turno

    /** Um comando = um turno. Depois da regra, só aparência: animações, efeitos e som. */
    private void jogar(Comando comando) {
        if (!jogando()) {
            return;
        }
        ResultadoTurno resultado = partida.executar(comando);
        if (resultado.estado() == EstadoPartida.ABORTADA) {
            jogo.irPara(new TelaMenu(jogo));
            return;
        }
        comando.direcao().ifPresent(direcao -> rotacaoAlvo = VisualDaNave.rotacao(direcao));
        animarMovimentos();
        reagirAosEventos(resultado);
        SonsDaPartida.paraTurno(resultado).ifPresent(assets::tocar);

        mensagens = resultado.eventos().stream().map(textosEventos::texto).collect(Collectors.toList());
        if (resultado.estado().encerrada()) {
            registrarResultado();
        }
        celulaSobMouse = Optional.empty();
    }

    /** Chamado uma única vez, no turno que encerra a partida. Quem decide o destino é a conta. */
    private void registrarResultado() {
        switch (jogo.conta().destino(partida.resumo())) {
            case RANKING_LOCAL -> registrarVitoria();
            case SERVIDOR -> enviarResultado();
            case NENHUM -> {
                // derrota de convidado: nada é gravado, como na Fase 4
            }
        }
        atualizarBotoes();
    }

    /** Envia (ou reenvia) o resultado. A resposta chega depois, na thread de desenho. */
    private void enviarResultado() {
        if (envio.ocupada()) {
            return;
        }
        jogo.conta().enviarPartida(partida.resumo(), envio.iniciar(this::atualizarBotoes));
        atualizarBotoes();
    }

    private void animarMovimentos() {
        Posicao nave = partida.missao().nave().posicao();
        desenhoNave.irPara(grade.centroX(nave.x()), grade.centroY(nave.y()), DURACAO_PASSO_NAVE);
        desenhoInimigos.forEach((inimigo, desenho) -> desenho.irPara(
                grade.centroX(inimigo.posicao().x()), grade.centroY(inimigo.posicao().y()), DURACAO_PASSO_INIMIGO));
    }

    private void reagirAosEventos(ResultadoTurno resultado) {
        Posicao nave = partida.missao().nave().posicao();
        float naveX = grade.centroX(nave.x());
        float naveY = grade.centroY(nave.y());
        Posicao base = partida.missao().plataforma().posicao();
        float baseX = grade.centroX(base.x());
        float baseY = grade.centroY(base.y());
        for (EventoPartida evento : resultado.eventos()) {
            switch (evento.tipo()) {
                case PASSAGEIRO_EMBARCADO -> {
                    efeitos.texto(naveX, naveY, "+" + evento.valor(), Tom.POSITIVO);
                    efeitos.onda(naveX, naveY, Tom.POSITIVO);
                }
                case PASSAGEIROS_ENTREGUES -> {
                    efeitos.onda(baseX, baseY, Tom.POSITIVO);
                    efeitos.faiscas(baseX, baseY, Tom.POSITIVO);
                    efeitos.texto(baseX, baseY, evento.valor() + " entregue(s)", Tom.POSITIVO);
                }
                case COLISAO -> {
                    efeitos.impacto();
                    efeitos.faiscas(naveX, naveY, Tom.NEGATIVO);
                    efeitos.texto(naveX, naveY, "-" + Partida.PENALIDADE_COLISAO, Tom.NEGATIVO);
                }
                case NAVE_DESTRUIDA -> {
                    efeitos.impacto();
                    efeitos.faiscas(naveX, naveY, Tom.NEGATIVO);
                    efeitos.onda(naveX, naveY, Tom.NEGATIVO);
                }
                case MISSAO_CUMPRIDA -> {
                    efeitos.faiscas(baseX, baseY, Tom.NEUTRO);
                    efeitos.onda(baseX, baseY, Tom.NEUTRO);
                }
                case SEM_PASSAGEIRO_NA_POSICAO, NAVE_CHEIA -> efeitos.texto(naveX, naveY, "!", Tom.NEUTRO);
                case PONTUACAO_ESGOTADA, RETORNE_A_PLATAFORMA, MISSAO_ABORTADA -> {
                    // só a mensagem no painel
                }
            }
        }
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
        boolean animando = !relogio.pausado() || partida.estado().encerrada();
        if (animando) {
            tempoAnimado += delta;
            desenhoNave.avancar(delta);
            desenhoInimigos.values().forEach(desenho -> desenho.avancar(delta));
            efeitos.atualizar(delta);
            float diferenca = ((rotacaoAlvo - rotacaoNave + 540f) % 360f) - 180f;
            rotacaoNave += diferenca * Math.min(1f, delta * 16f);
        }
        atualizarBotoes();

        painel(GRADE_X - 8f, GRADE_Y - 8f, GRADE_LADO + 16f, GRADE_LADO + 16f);
        float tremor = efeitos.intensidadeTremor() * TREMOR_MAXIMO;
        recursos.deslocarCamera(MathUtils.random(-tremor, tremor), MathUtils.random(-tremor, tremor));
        desenharMapa();
        recursos.deslocarCamera(0f, 0f);

        desenharPainel();
        repetirSetas(delta);
        layoutDeToque.ifPresent(this::desenharControlesDeToque);
        if (partida.estado().encerrada()) {
            desenharFimDePartida();
        } else if (relogio.pausado()) {
            desenharPausa();
        }
    }

    private void desenharMapa() {
        Missao missao = partida.missao();
        Mapa mapa = missao.mapa();
        float celula = grade.celula();

        formas(ShapeType.Filled, formas -> {
            for (int y = mapa.minimo(); y <= mapa.maximo(); y++) {
                for (int x = mapa.minimo(); x <= mapa.maximo(); x++) {
                    formas.setColor(((x + y) & 1) == 0 ? CELULA : CELULA_ALTERNADA);
                    formas.rect(grade.cantoX(x), grade.cantoY(y), celula, celula);
                }
            }
            desenharPlataforma(formas, missao);
            formas.setColor(0f, 0f, 0f, 0.35f);
            for (Passageiro passageiro : missao.passageirosNaSuperficie()) {
                float cx = grade.centroX(passageiro.posicao().x());
                float cy = grade.centroY(passageiro.posicao().y());
                formas.ellipse(cx - celula * 0.28f, cy - celula * 0.5f, celula * 0.56f, celula * 0.16f);
            }
            if (efeitos.naveVisivel()) {
                desenharPropulsor(formas, celula);
            }
            desenharMarcaDePatrulha(formas, celula);
        });
        formas(ShapeType.Line, formas -> {
            formas.setColor(LINHA_GRADE);
            for (int i = 0; i <= mapa.lado(); i++) {
                float d = i * celula;
                formas.line(grade.origemX() + d, grade.origemY(), grade.origemX() + d, grade.origemY() + grade.lado());
                formas.line(grade.origemX(), grade.origemY() + d, grade.origemX() + grade.lado(), grade.origemY() + d);
            }
            celulaSobMouse.ifPresent(posicao -> {
                formas.setColor(CIANO);
                formas.rect(grade.cantoX(posicao.x()) + 1f, grade.cantoY(posicao.y()) + 1f, celula - 2f, celula - 2f);
            });
            desenharOndas(formas);
        });

        SpriteBatch batch = recursos.batch();
        batch.begin();
        int indice = 0;
        for (Asteroide asteroide : missao.asteroides()) {
            float giro = tempoAnimado * 18f + indice++ * 67f;
            sprite(batch, assets.asteroide(), grade.centroX(asteroide.posicao().x()),
                    grade.centroY(asteroide.posicao().y()), celula * ESCALA_ASTEROIDE, giro);
        }
        indice = 0;
        for (Passageiro passageiro : missao.passageirosNaSuperficie()) {
            TextureRegion quadro = assets.passageiro(passageiro.tipo(), tempoAnimado + indice++ * 0.37f);
            sprite(batch, quadro, grade.centroX(passageiro.posicao().x()),
                    grade.centroY(passageiro.posicao().y()), celula * ESCALA_PASSAGEIRO, 0f);
        }
        indice = 0;
        for (Map.Entry<Inimigo, Deslocamento> inimigo : desenhoInimigos.entrySet()) {
            float flutuar = MathUtils.sin(tempoAnimado * 3f + indice++) * celula * 0.05f;
            if (inimigo.getKey().previsivel()) {
                batch.setColor(1f, 0.72f, 0.4f, 1f); // Fase 7: patrulheiro em laranja
            }
            sprite(batch, assets.inimigo(), inimigo.getValue().x(), inimigo.getValue().y() + flutuar,
                    celula * ESCALA_INIMIGO, MathUtils.sin(tempoAnimado * 2f + indice) * 6f);
            batch.setColor(Color.WHITE);
        }
        if (efeitos.naveVisivel()) {
            Nave nave = missao.nave();
            sprite(batch, assets.nave(VisualDaNave.estagio(nave.vidas())), desenhoNave.x(), desenhoNave.y(),
                    celula * ESCALA_NAVE, rotacaoNave);
        }
        batch.end();

        formas(ShapeType.Filled, this::desenharFaiscas);
        textos(() -> {
            int entregues = missao.passageirosEntregues().size();
            if (entregues > 0) {
                Posicao base = missao.plataforma().posicao();
                textoCentralizado(entregues + "/" + missao.totalPassageiros(), grade.centroX(base.x()),
                        grade.cantoY(base.y()) + Math.max(14f, celula * 0.28f), Math.min(1f, celula / 40f), SUCESSO);
            }
            for (Efeito efeito : efeitos.ativos()) {
                if (efeito.tipo() == EfeitosVisuais.Tipo.TEXTO_SUBINDO) {
                    Color cor = new Color(corDoTom(efeito.tom()));
                    cor.a = efeito.opacidade();
                    float subida = efeito.progresso() * 36f;
                    float inicio = grade.celula() * 0.55f + 14f;
                    tituloCentralizado(efeito.texto(), efeito.x(), efeito.y() + inicio + subida, 1.25f, cor);
                }
            }
        });
    }

    /**
     * Fase 7: o patrulheiro ganha um halo laranja e setas para os dois lados, indicando que ele
     * só anda na horizontal. Sem isso ele se confunde com os inimigos aleatórios.
     */
    private void desenharMarcaDePatrulha(ShapeRenderer formas, float celula) {
        desenhoInimigos.forEach((inimigo, desenho) -> {
            if (!inimigo.previsivel()) {
                return;
            }
            float cx = desenho.x();
            float cy = desenho.y();
            float pulso = 0.35f + 0.1f * MathUtils.sin(tempoAnimado * 4f);
            formas.setColor(1f, 0.55f, 0.15f, pulso);
            formas.circle(cx, cy, celula * 0.48f, 24);
            formas.setColor(1f, 0.6f, 0.2f, 0.95f);
            float ponta = celula * 0.66f;
            float base = celula * 0.5f;
            float meia = celula * 0.13f;
            formas.triangle(cx - ponta, cy, cx - base, cy + meia, cx - base, cy - meia);
            formas.triangle(cx + ponta, cy, cx + base, cy + meia, cx + base, cy - meia);
        });
    }

    /** Desenha a região centrada em (cx, cy), cabendo num quadrado de lado {@code tamanho}, sem distorcer. */
    private static void sprite(SpriteBatch batch, TextureRegion regiao, float cx, float cy, float tamanho, float rotacao) {
        float proporcao = (float) regiao.getRegionWidth() / regiao.getRegionHeight();
        float largura = proporcao >= 1f ? tamanho : tamanho * proporcao;
        float altura = proporcao >= 1f ? tamanho / proporcao : tamanho;
        batch.draw(regiao, cx - largura / 2f, cy - altura / 2f, largura / 2f, altura / 2f,
                largura, altura, 1f, 1f, rotacao);
    }

    /** Plataforma de pouso desenhada por código (não há sprite): disco, marca "H" e luzes que piscam. */
    private void desenharPlataforma(ShapeRenderer formas, Missao missao) {
        Posicao base = missao.plataforma().posicao();
        float cx = grade.centroX(base.x());
        float cy = grade.centroY(base.y());
        float r = grade.celula() * 0.44f;
        formas.setColor(0.30f, 0.32f, 0.42f, 0.95f);
        formas.circle(cx, cy, r, 28);
        formas.setColor(0.13f, 0.14f, 0.22f, 1f);
        formas.circle(cx, cy, r * 0.78f, 28);
        formas.setColor(DESTAQUE);
        float h = r * 0.9f;
        float barra = Math.max(1.5f, r * 0.14f);
        formas.rect(cx - h * 0.38f, cy - h / 2f, barra, h);
        formas.rect(cx + h * 0.38f - barra, cy - h / 2f, barra, h);
        formas.rect(cx - h * 0.38f, cy - barra / 2f, h * 0.76f, barra);
        for (int i = 0; i < 4; i++) {
            boolean acesa = ((int) (tempoAnimado * 2.5f) + i) % 2 == 0;
            formas.setColor(acesa ? SUCESSO : new Color(0.15f, 0.35f, 0.2f, 1f));
            float angulo = 45f + i * 90f;
            formas.circle(cx + MathUtils.cosDeg(angulo) * r * 0.9f, cy + MathUtils.sinDeg(angulo) * r * 0.9f,
                    Math.max(1.5f, r * 0.1f), 10);
        }
    }

    /** Chama do motor, atrás da nave; maior enquanto ela está andando. */
    private void desenharPropulsor(ShapeRenderer formas, float celula) {
        float tamanho = celula * ESCALA_NAVE;
        float tremula = 0.8f + 0.2f * MathUtils.sin(tempoAnimado * 38f);
        float comprimento = tamanho * (desenhoNave.concluido() ? 0.16f : 0.34f) * tremula;
        float trasX = MathUtils.sinDeg(rotacaoNave);
        float trasY = -MathUtils.cosDeg(rotacaoNave);
        float baseX = desenhoNave.x() + trasX * tamanho * 0.2f;
        float baseY = desenhoNave.y() + trasY * tamanho * 0.2f;
        float largura = tamanho * 0.09f;
        float ladoX = -trasY * largura;
        float ladoY = trasX * largura;
        formas.setColor(1f, 0.45f, 0.1f, 0.85f);
        formas.triangle(baseX + ladoX, baseY + ladoY, baseX - ladoX, baseY - ladoY,
                baseX + trasX * comprimento, baseY + trasY * comprimento);
        formas.setColor(1f, 0.9f, 0.45f, 0.95f);
        formas.triangle(baseX + ladoX * 0.5f, baseY + ladoY * 0.5f, baseX - ladoX * 0.5f, baseY - ladoY * 0.5f,
                baseX + trasX * comprimento * 0.6f, baseY + trasY * comprimento * 0.6f);
    }

    private void desenharOndas(ShapeRenderer formas) {
        for (Efeito efeito : efeitos.ativos()) {
            if (efeito.tipo() == EfeitosVisuais.Tipo.ONDA) {
                Color cor = new Color(corDoTom(efeito.tom()));
                cor.a = efeito.opacidade();
                formas.setColor(cor);
                float raio = grade.celula() * (0.3f + 0.9f * efeito.progresso());
                formas.circle(efeito.x(), efeito.y(), raio, 32);
                formas.circle(efeito.x(), efeito.y(), raio * 0.92f, 32);
            }
        }
    }

    private void desenharFaiscas(ShapeRenderer formas) {
        for (Efeito efeito : efeitos.ativos()) {
            if (efeito.tipo() == EfeitosVisuais.Tipo.FAISCAS) {
                Color cor = new Color(corDoTom(efeito.tom()));
                cor.a = efeito.opacidade();
                formas.setColor(cor);
                float distancia = grade.celula() * (0.15f + 0.85f * efeito.progresso());
                for (int i = 0; i < 10; i++) {
                    float angulo = i * 36f + efeito.x() % 30f;
                    formas.circle(efeito.x() + MathUtils.cosDeg(angulo) * distancia,
                            efeito.y() + MathUtils.sinDeg(angulo) * distancia,
                            Math.max(1.5f, grade.celula() * 0.06f * efeito.opacidade()), 8);
                }
            }
        }
    }

    private static Color corDoTom(Tom tom) {
        return switch (tom) {
            case POSITIVO -> SUCESSO;
            case NEGATIVO -> ALERTA;
            case NEUTRO -> DESTAQUE;
        };
    }

    // ------------------------------------------------------------------ painel lateral

    private void desenharPainel() {
        Missao missao = partida.missao();
        Nave nave = missao.nave();
        painel(PAINEL_X, 32f, PAINEL_LARGURA, 536f);
        float x = PAINEL_X + 14f;

        // Espaços dos passageiros a bordo: um quadro por lugar na nave.
        float slot = 34f;
        float slotsY = 354f;
        formas(ShapeType.Filled, formas -> {
            for (int i = 0; i < nave.capacidade(); i++) {
                formas.setColor(i < nave.quantidadeABordo() ? new Color(0.25f, 0.30f, 0.55f, 0.9f)
                        : new Color(0.10f, 0.10f, 0.22f, 0.9f));
                Pincel.arredondado(formas, x + i * (slot + 6f), slotsY, slot, slot, 6f);
            }
            float progresso = (float) missao.passageirosEntregues().size() / missao.totalPassageiros();
            formas.setColor(0.10f, 0.10f, 0.22f, 0.9f);
            Pincel.arredondado(formas, x, 300f, PAINEL_LARGURA - 28f, 10f, 5f);
            formas.setColor(SUCESSO);
            if (progresso > 0f) {
                Pincel.arredondado(formas, x, 300f, (PAINEL_LARGURA - 28f) * progresso, 10f, 5f);
            }
        });

        SpriteBatch batch = recursos.batch();
        batch.begin();
        TextureRegion barra = assets.barraDeVida(nave.vidas());
        batch.draw(barra, x, 414f, 20f, 70f);
        List<Passageiro> aBordo = nave.passageirosABordo();
        for (int i = 0; i < aBordo.size(); i++) {
            TextureRegion quadro = assets.passageiro(aBordo.get(i).tipo(), tempoAnimado + i * 0.3f);
            sprite(batch, quadro, x + i * (slot + 6f) + slot / 2f, slotsY + slot / 2f, slot - 4f, 0f);
        }
        batch.end();

        textos(() -> {
            textoComSombra("MISSÃO MARTE", x, 556f, 1.3f, DESTAQUE);
            texto(partida.piloto(), x, 526f, 1f, TEXTO);
            texto(partida.dificuldade().rotulo() + "  |  mapa " + missao.mapa().lado() + " x " + missao.mapa().lado(),
                    x, 508f, 0.9f, TEXTO_SECUNDARIO);

            texto("Vidas", x + 32f, 480f, 0.85f, TEXTO_SECUNDARIO);
            textoComSombra(nave.vidas() + " / " + Nave.VIDAS_INICIAIS, x + 32f, 462f, 1.4f, ALERTA);
            texto("Pontos", x + 120f, 480f, 0.85f, TEXTO_SECUNDARIO);
            boolean pouco = AlertasDaPartida.combustivelBaixo(partida.estado(), partida.pontuacao());
            float pulso = 0.6f + 0.4f * Math.abs(MathUtils.sin(tempo * 5f));
            Color corPontos = pouco ? new Color(ALERTA.r, ALERTA.g, ALERTA.b, pulso) : DESTAQUE;
            textoComSombra(String.valueOf(partida.pontuacao()), x + 120f, 464f, 2f, corPontos);
            if (pouco) {
                // Cada movimento gasta 1 ponto e cada colisão, 5: zerar perde a missão mesmo com vidas.
                texto("Combustível baixo!", x + 32f, 430f, 0.9f, corPontos);
            } else {
                texto("Movimentos " + partida.movimentos() + "   Tempo " + partida.duracaoSegundos() + " s",
                        x + 32f, 430f, 0.85f, TEXTO_SECUNDARIO);
            }

            texto("A bordo: " + nave.quantidadeABordo() + " de " + nave.capacidade(), x, 404f, 0.9f, TEXTO);
            texto("Entregues: " + missao.passageirosEntregues().size() + " de " + missao.totalPassageiros()
                    + "    Na superfície: " + missao.passageirosNaSuperficie().size(), x, 332f, 0.85f, TEXTO);

            float y = 282f;
            texto("ÚLTIMO TURNO", x, y, 0.8f, TEXTO_SECUNDARIO);
            y -= 18f;
            for (String mensagem : mensagens) {
                y -= textoQuebrado(mensagem, x, y, PAINEL_LARGURA - 28f, 0.85f, DESTAQUE) + 6f;
            }
            if (!avisoRanking.isEmpty()) {
                textoQuebrado(avisoRanking, x, y, PAINEL_LARGURA - 28f, 0.85f, ALERTA);
            }
            textoCentralizado(layoutDeToque.isPresent()
                    ? "Toque: direcional à esquerda (segure para repetir), Embarcar e Abortar à direita, ou toque numa célula"
                    : "Teclado: W A S D ou setas, C embarca, P pausa   |   Mouse: clique numa célula para "
                            + "andar, na nave para embarcar", 400f, 22f, 0.78f, TEXTO_SECUNDARIO);
        });
    }

    @Override
    protected void desenharIcone(Botao botao, ShapeRenderer formas) {
        float angulo = switch (botao.rotulo()) {
            case "CIMA" -> 90f;
            case "ESQUERDA" -> 180f;
            case "BAIXO" -> 270f;
            default -> 0f;
        };
        Pincel.seta(formas, botao.centroX(), botao.centroY(), 20f, angulo);
    }

    // ------------------------------------------------------------------ pausa e fim

    private void escurecerMapa() {
        formas(ShapeType.Filled, formas -> {
            formas.setColor(ESCURECER);
            formas.rect(GRADE_X - 8f, GRADE_Y - 8f, GRADE_LADO + 16f, GRADE_LADO + 16f);
        });
    }

    private void desenharPausa() {
        escurecerMapa();
        float largura = 360f;
        float x = GRADE_X + (GRADE_LADO - largura) / 2f;
        painel(x, 222f, largura, 170f);
        float centro = x + largura / 2f;
        textos(() -> {
            tituloCentralizado("PAUSADO", centro, 375f, 2.2f, DESTAQUE);
            textoCentralizado("O tempo da missão está parado.", centro, 326f, 1f, TEXTO);
            textoCentralizado("P ou Enter continua   |   Esc abandona", centro, 304f, 0.85f, TEXTO_SECUNDARIO);
        });
    }

    private void desenharFimDePartida() {
        escurecerMapa();
        boolean venceu = partida.estado() == EstadoPartida.VITORIA;
        float largura = 400f;
        float x = GRADE_X + (GRADE_LADO - largura) / 2f;
        boolean comEnvio = envio.estado() != ChamadaAoServidor.Estado.OCIOSA;
        // Com envio ao servidor, o painel desce para caber a situação e o "Tentar de novo".
        painel(x, comEnvio ? 128f : 172f, largura, comEnvio ? 306f : 262f);
        float centro = x + largura / 2f;

        SpriteBatch batch = recursos.batch();
        batch.begin();
        TextureRegion nave = assets.nave(VisualDaNave.estagio(partida.missao().nave().vidas()));
        float flutuar = MathUtils.sin(tempo * 2f) * 4f;
        sprite(batch, nave, centro, 392f + flutuar, 64f, venceu ? 0f : 160f);
        batch.end();

        textos(() -> {
            tituloCentralizado(venceu ? "MISSÃO CUMPRIDA!" : "GAME OVER", centro, 350f, 2f, venceu ? SUCESSO : ALERTA);
            AlertasDaPartida.motivoDoFim(partida.estado(), partida.missao().nave().vidas(), partida.pontuacao())
                    .ifPresent(motivo -> textoCentralizado(motivo, centro, 314f, 1f, venceu ? SUCESSO : ALERTA));
            textoCentralizado("Pontuação final: " + partida.pontuacao() + "   |   Entregues: "
                    + partida.missao().passageirosEntregues().size() + " de " + partida.missao().totalPassageiros(),
                    centro, 294f, 0.95f, TEXTO);
            if (comEnvio) {
                desenharSituacaoDoEnvio(centro);
            }
            textoCentralizado(venceu ? "Enter: ver o ranking   |   R: jogar de novo"
                    : "Enter: voltar ao menu   |   R: jogar de novo", centro, 250f, 0.85f, TEXTO_SECUNDARIO);
        });
    }

    /** Uma linha com o andamento do envio ao servidor (dentro de {@code textos}). */
    private void desenharSituacaoDoEnvio(float centro) {
        switch (envio.estado()) {
            case CARREGANDO -> textoCentralizado("Enviando resultado ao servidor" + ".".repeat(1 + ((int) (tempo * 3f)) % 3),
                    centro, 274f, 0.95f, CIANO);
            case PRONTA -> textoCentralizado("Resultado enviado ao servidor.", centro, 274f, 0.95f, SUCESSO);
            case FALHOU -> {
                FalhaServidor falha = envio.falha().orElseThrow();
                textoCentralizado("Falha ao enviar: " + falha.mensagem(), centro, 274f, 0.85f, ALERTA);
                if (envio.podeTentarDeNovo()) {
                    textoCentralizado("T: tentar de novo (a partida só é gravada se o envio der certo)",
                            centro, 126f, 0.75f, TEXTO_SECUNDARIO);
                }
            }
            default -> {
            }
        }
    }
}
