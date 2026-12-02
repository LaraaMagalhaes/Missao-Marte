package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.MissaoFactory;
import br.edu.unifor.missaomarte.application.ranking.ServicoRanking;
import br.edu.unifor.missaomarte.application.servidor.ContaDoJogador;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import java.time.Clock;
import java.util.Objects;

/**
 * Aplicação libGDX do Missão Marte.
 *
 * <p>Ciclo de vida (chamado pelo backend, nunca por nós): {@code create()} uma vez, com o OpenGL
 * pronto; {@code resize()} quando a janela muda de tamanho (e logo no início);
 * {@code render()} a cada quadro, cerca de 60 vezes por segundo; {@code pause()} e
 * {@code resume()} ao minimizar e restaurar (no desktop, {@code pause()} também vem antes de fechar);
 * {@code dispose()} uma vez, no fim. A classe {@link Game} repassa render, resize, pause e
 * resume para a tela atual, e cada {@link Screen} é um estado do jogo (padrão State).
 *
 * <p>As regras chegam prontas pelo construtor (injeção de dependência): quem escolhe a fábrica,
 * o arquivo do ranking, o relógio e o servidor é o lançador de cada plataforma, não o jogo. A
 * {@link ContaDoJogador} diz se quem joga é convidado (ranking local) ou está conectado. Os recursos de
 * vídeo ({@link RecursosGraficos}) e as imagens e sons ({@link AssetsDoJogo}) são do jogo, criados
 * no {@code create()} e liberados no {@code dispose()}.
 */
public class MissaoMarteJogo extends Game {

    private static final String PREFERENCIAS = "missao-marte";
    private static final String CHAVE_SOM = "som";

    private final MissaoFactory fabrica;
    private final ServicoRanking ranking;
    private final Clock relogio;
    private final ContaDoJogador conta;

    private RecursosGraficos recursos;
    private AssetsDoJogo assets;
    private Preferences preferencias;

    public MissaoMarteJogo(MissaoFactory fabrica, ServicoRanking ranking, Clock relogio, ContaDoJogador conta) {
        this.fabrica = Objects.requireNonNull(fabrica, "fabrica");
        this.ranking = Objects.requireNonNull(ranking, "ranking");
        this.relogio = Objects.requireNonNull(relogio, "relogio");
        this.conta = Objects.requireNonNull(conta, "conta");
    }

    @Override
    public void create() {
        registrar("create", "janela " + Gdx.graphics.getWidth() + "x" + Gdx.graphics.getHeight());
        // Recursos de vídeo e áudio só podem ser criados aqui: no construtor o OpenGL ainda não existe.
        preferencias = Gdx.app.getPreferences(PREFERENCIAS);
        recursos = new RecursosGraficos();
        recursos.ajustar(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        assets = new AssetsDoJogo(somInicial());
        registrar("create", "assets carregados");
        irPara(new TelaMenu(this));
    }

    /** Som ligado ou não ao abrir: a última escolha do jogador (ligado na primeira vez). */
    protected boolean somInicial() {
        return preferencias.getBoolean(CHAVE_SOM, true);
    }

    /**
     * Troca a tela atual e descarta a anterior. O {@link Game#setScreen} chama {@code hide()} da
     * tela que sai, mas não o {@code dispose()}; sem este método nenhuma tela seria descartada.
     */
    void irPara(Screen nova) {
        Screen anterior = getScreen();
        setScreen(nova);
        if (anterior != null) {
            anterior.dispose();
        }
    }

    /** Liga ou desliga música e efeitos e lembra a escolha na próxima vez que o jogo abrir. */
    void alternarSom() {
        boolean ligado = !assets.somLigado();
        assets.somLigado(ligado);
        preferencias.putBoolean(CHAVE_SOM, ligado);
        preferencias.flush();
        registrar("alternarSom", ligado ? "ligado" : "desligado");
    }

    void sair() {
        registrar("sair", "pedido pelo menu");
        Gdx.app.exit();
    }

    @Override
    public void resize(int largura, int altura) {
        registrar("resize", largura + ", " + altura);
        super.resize(largura, altura);
    }

    @Override
    public void pause() {
        registrar("pause", "");
        super.pause();
    }

    @Override
    public void resume() {
        registrar("resume", "");
        super.resume();
    }

    @Override
    public void dispose() {
        registrar("dispose", "");
        Screen atual = getScreen();
        super.dispose(); // chama hide() da tela atual
        if (atual != null) {
            atual.dispose();
        }
        if (assets != null) {
            assets.dispose();
        }
        if (recursos != null) {
            recursos.dispose();
        }
    }

    RecursosGraficos recursos() {
        return recursos;
    }

    AssetsDoJogo assets() {
        return assets;
    }

    MissaoFactory fabrica() {
        return fabrica;
    }

    ServicoRanking ranking() {
        return ranking;
    }

    Clock relogio() {
        return relogio;
    }

    ContaDoJogador conta() {
        return conta;
    }

    private void registrar(String metodo, String detalhe) {
        Gdx.app.log(TelaBase.TAG, getClass().getSimpleName() + "." + metodo + "(" + detalhe + ")");
    }
}
