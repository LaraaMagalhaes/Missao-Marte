package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.gdx.MenuPrincipal.Opcao;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MenuPrincipalTest {

    private final MenuPrincipal menu = new MenuPrincipal();

    @Test
    @DisplayName("começa na primeira opção, e os números seguem a ordem da tela")
    void ordemENumeros() {
        assertEquals(Opcao.NOVA_MISSAO, menu.selecionada());
        assertEquals(1, Opcao.NOVA_MISSAO.numero());
        assertEquals(2, Opcao.COMO_JOGAR.numero());
        assertEquals(5, Opcao.SAIR.numero());
    }

    @Test
    @DisplayName("as setas percorrem as opções e dão a volta nas pontas")
    void navegacaoCircular() {
        menu.subir();
        assertEquals(Opcao.SAIR, menu.selecionada());

        menu.descer();
        menu.descer();
        assertEquals(Opcao.COMO_JOGAR, menu.selecionada());
    }

    @Test
    @DisplayName("atalho numérico só vale de 1 a 5")
    void atalhos() {
        assertEquals(Optional.of(Opcao.RANKING), menu.porNumero(3));
        assertEquals(Optional.of(Opcao.SAIR), menu.porNumero(5));
        assertTrue(menu.porNumero(0).isEmpty());
        assertTrue(menu.porNumero(6).isEmpty());
    }

    @Test
    @DisplayName("o ponto no meio de cada linha corresponde à opção daquela linha")
    void pontoSobreCadaOpcao() {
        float meioX = MenuPrincipal.X + MenuPrincipal.LARGURA / 2f;
        for (Opcao opcao : Opcao.values()) {
            float meioY = menu.baseDaFaixa(opcao) + MenuPrincipal.ALTURA_LINHA / 2f;
            assertEquals(Optional.of(opcao), menu.opcaoEm(meioX, meioY), opcao.name());
        }
    }

    @Test
    @DisplayName("as faixas são vizinhas, sem buraco nem sobreposição, e cobrem o texto")
    void faixasContinuas() {
        Opcao[] opcoes = Opcao.values();
        for (int i = 1; i < opcoes.length; i++) {
            assertEquals(menu.baseDaFaixa(opcoes[i - 1]),
                    menu.baseDaFaixa(opcoes[i]) + MenuPrincipal.ALTURA_LINHA, 0.001f);
        }
        for (Opcao opcao : opcoes) {
            float topo = menu.topoDoTexto(opcao);
            assertEquals(Optional.of(opcao), menu.opcaoEm(MenuPrincipal.X + 5f, topo - 10f), "meio do texto");
        }
    }

    @Test
    @DisplayName("fora da coluna do menu nenhum clique escolhe opção")
    void pontoFora() {
        float y = menu.baseDaFaixa(Opcao.RANKING) + 5f;
        assertTrue(menu.opcaoEm(MenuPrincipal.X - 1f, y).isEmpty());
        assertTrue(menu.opcaoEm(MenuPrincipal.X + MenuPrincipal.LARGURA + 1f, y).isEmpty());
        assertTrue(menu.opcaoEm(400f, menu.topoDoTexto(Opcao.NOVA_MISSAO) + 40f).isEmpty());
        assertTrue(menu.opcaoEm(400f, menu.baseDaFaixa(Opcao.SAIR) - 1f).isEmpty());
    }
}
