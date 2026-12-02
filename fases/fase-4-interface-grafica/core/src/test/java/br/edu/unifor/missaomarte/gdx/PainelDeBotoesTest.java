package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.gdx.Botao.Estilo;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PainelDeBotoesTest {

    private final List<String> acionados = new ArrayList<>();
    private final PainelDeBotoes painel = new PainelDeBotoes();
    private final Botao voltar = painel.adicionar(botao("Voltar", 10f, 10f));
    private final Botao jogar = painel.adicionar(botao("Jogar", 200f, 10f));

    @Test
    @DisplayName("clicar dentro de um botão executa a ação dele, e só dele")
    void cliqueAciona() {
        assertTrue(painel.clicar(250f, 30f));

        assertEquals(List.of("Jogar"), acionados);
    }

    @Test
    @DisplayName("clicar fora de todos os botões não aciona nada")
    void cliqueFora() {
        assertFalse(painel.clicar(150f, 30f));
        assertFalse(painel.clicar(250f, 500f));
        assertTrue(acionados.isEmpty());
    }

    @Test
    @DisplayName("o botão sob o mouse fica em foco; ao sair, o foco some")
    void foco() {
        assertTrue(painel.apontar(20f, 20f));
        assertEquals(Optional.of(voltar), painel.emFoco());

        assertFalse(painel.apontar(150f, 20f));
        assertTrue(painel.emFoco().isEmpty());
    }

    @Test
    @DisplayName("botão desabilitado não recebe foco nem clique")
    void desabilitado() {
        jogar.habilitado(false);

        assertFalse(painel.apontar(250f, 30f));
        assertFalse(painel.clicar(250f, 30f));
        assertTrue(acionados.isEmpty());
    }

    @Test
    @DisplayName("bordas: esquerda e de baixo contam, direita e de cima não")
    void bordas() {
        assertTrue(voltar.contem(10f, 10f));
        assertFalse(voltar.contem(10f + 100f, 20f));
        assertFalse(voltar.contem(20f, 10f + 40f));
    }

    @Test
    @DisplayName("rótulo pode mudar, e botão sem tamanho é recusado")
    void rotuloETamanho() {
        voltar.rotulo("Menu");
        assertEquals("Menu", voltar.rotulo());
        voltar.estilo(Estilo.PRINCIPAL);
        assertEquals(Estilo.PRINCIPAL, voltar.estilo());
        assertThrows(IllegalArgumentException.class,
                () -> new Botao("x", 0f, 0f, 0f, 10f, Estilo.ICONE, () -> { }));
    }

    @Test
    @DisplayName("remover um botão tira o foco e o clique dele")
    void remover() {
        painel.apontar(20f, 20f);
        painel.remover(voltar);

        assertTrue(painel.emFoco().isEmpty());
        assertFalse(painel.clicar(20f, 20f));
    }

    private Botao botao(String rotulo, float x, float y) {
        return new Botao(rotulo, x, y, 100f, 40f, Estilo.SECUNDARIO, () -> acionados.add(rotulo));
    }
}
