package br.edu.unifor.missaomarte.gdx;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Botões de uma tela: qual está sob o mouse (destacado) e qual foi clicado.
 *
 * <p>Cada tela tem o seu painel, e a {@code TelaBase} encaminha a ele os movimentos e cliques do
 * mouse (ou toques, no Android) já convertidos para unidades do mundo. Assim toda tela ganha
 * botões clicáveis sem repetir código de entrada. Java puro, testado sem janela.
 */
public final class PainelDeBotoes {

    private final List<Botao> botoes = new ArrayList<>();
    private Botao emFoco;

    public Botao adicionar(Botao botao) {
        botoes.add(botao);
        return botao;
    }

    public void remover(Botao botao) {
        botoes.remove(botao);
        if (emFoco == botao) {
            emFoco = null;
        }
    }

    /** O botão habilitado sob o ponto; o último adicionado ganha, se houver sobreposição. */
    public Optional<Botao> sob(float x, float y) {
        for (int i = botoes.size() - 1; i >= 0; i--) {
            Botao botao = botoes.get(i);
            if (botao.habilitado() && botao.contem(x, y)) {
                return Optional.of(botao);
            }
        }
        return Optional.empty();
    }

    /** O mouse se moveu: atualiza o destaque. Devolve true se está sobre algum botão. */
    public boolean apontar(float x, float y) {
        emFoco = sob(x, y).orElse(null);
        return emFoco != null;
    }

    /** Clique: executa a ação do botão sob o ponto. Devolve true se algum botão foi acionado. */
    public boolean clicar(float x, float y) {
        Optional<Botao> clicado = sob(x, y);
        clicado.ifPresent(Botao::acionar);
        return clicado.isPresent();
    }

    public Optional<Botao> emFoco() {
        return Optional.ofNullable(emFoco).filter(Botao::habilitado);
    }

    public List<Botao> botoes() {
        return Collections.unmodifiableList(botoes);
    }
}
