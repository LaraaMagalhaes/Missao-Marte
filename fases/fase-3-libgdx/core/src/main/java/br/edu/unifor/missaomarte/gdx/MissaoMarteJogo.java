package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.MissaoFactory;
import br.edu.unifor.missaomarte.application.ranking.ServicoRanking;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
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
 * o arquivo do ranking e o relógio é o lançador de cada plataforma, não o jogo.
 */
public class MissaoMarteJogo extends Game {

    private final MissaoFactory fabrica;
    private final ServicoRanking ranking;
    private final Clock relogio;

    private RecursosGraficos recursos;

    public MissaoMarteJogo(MissaoFactory fabrica, ServicoRanking ranking, Clock relogio) {
        this.fabrica = Objects.requireNonNull(fabrica, "fabrica");
        this.ranking = Objects.requireNonNull(ranking, "ranking");
        this.relogio = Objects.requireNonNull(relogio, "relogio");
    }

    @Override
    public void create() {
        registrar("create", "janela " + Gdx.graphics.getWidth() + "x" + Gdx.graphics.getHeight());
        // Recursos de vídeo só podem ser criados aqui: no construtor o OpenGL ainda não existe.
        recursos = new RecursosGraficos();
        recursos.ajustar(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        irPara(new TelaMenu(this));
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
        if (recursos != null) {
            recursos.dispose();
        }
    }

    RecursosGraficos recursos() {
        return recursos;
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

    private void registrar(String metodo, String detalhe) {
        Gdx.app.log(TelaBase.TAG, getClass().getSimpleName() + "." + metodo + "(" + detalhe + ")");
    }
}
