package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.gdx.MenuPrincipal.Opcao;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MenuPrincipalTest {

    private final MenuPrincipal menu = MenuPrincipal.convidado();

    @Test
    @DisplayName("convidado vê ranking local, entrar e resetar; conectado vê ranking global, histórico e sair da conta")
    void opcoesPorModo() {
        assertEquals(List.of(Opcao.NOVA_MISSAO, Opcao.COMO_JOGAR, Opcao.RANKING_LOCAL, Opcao.ENTRAR,
                Opcao.RESETAR_RANKING, Opcao.SAIR), MenuPrincipal.convidado().opcoes());
        assertEquals(List.of(Opcao.NOVA_MISSAO, Opcao.COMO_JOGAR, Opcao.RANKING_GLOBAL, Opcao.MEU_HISTORICO,
                Opcao.SAIR_DA_CONTA, Opcao.SAIR), MenuPrincipal.conectado().opcoes());
    }

    @Test
    @DisplayName("começa na primeira opção, e os números seguem a ordem da tela")
    void ordemENumeros() {
        assertEquals(Opcao.NOVA_MISSAO, menu.selecionada());
        assertEquals(1, menu.numero(Opcao.NOVA_MISSAO));
        assertEquals(4, menu.numero(Opcao.ENTRAR));
        assertEquals(6, menu.numero(Opcao.SAIR));
        assertEquals(4, MenuPrincipal.conectado().numero(Opcao.MEU_HISTORICO));
        assertThrows(IllegalArgumentException.class, () -> menu.numero(Opcao.MEU_HISTORICO));
    }

    @Test
    @DisplayName("as setas percorrem as opções e dão a volta nas pontas; opção de outro modo não é selecionada")
    void navegacaoCircular() {
        menu.subir();
        assertEquals(Opcao.SAIR, menu.selecionada());

        menu.descer();
        menu.descer();
        assertEquals(Opcao.COMO_JOGAR, menu.selecionada());

        menu.selecionar(Opcao.SAIR_DA_CONTA);
        assertEquals(Opcao.COMO_JOGAR, menu.selecionada());
    }

    @Test
    @DisplayName("atalho numérico só vale de 1 até a quantidade de opções")
    void atalhos() {
        assertEquals(Optional.of(Opcao.RANKING_LOCAL), menu.porNumero(3));
        assertEquals(Optional.of(Opcao.SAIR), menu.porNumero(6));
        assertEquals(Optional.of(Opcao.RANKING_GLOBAL), MenuPrincipal.conectado().porNumero(3));
        assertTrue(menu.porNumero(0).isEmpty());
        assertTrue(menu.porNumero(7).isEmpty());
    }

    @Test
    @DisplayName("o ponto no meio de cada linha corresponde à opção daquela linha")
    void pontoSobreCadaOpcao() {
        float meioX = MenuPrincipal.X + MenuPrincipal.LARGURA / 2f;
        for (MenuPrincipal modo : List.of(MenuPrincipal.convidado(), MenuPrincipal.conectado())) {
            for (Opcao opcao : modo.opcoes()) {
                float meioY = modo.baseDaFaixa(opcao) + MenuPrincipal.ALTURA_LINHA / 2f;
                assertEquals(Optional.of(opcao), modo.opcaoEm(meioX, meioY), opcao.name());
            }
        }
    }

    @Test
    @DisplayName("as faixas são vizinhas, sem buraco nem sobreposição, e cobrem o texto")
    void faixasContinuas() {
        List<Opcao> opcoes = menu.opcoes();
        for (int i = 1; i < opcoes.size(); i++) {
            assertEquals(menu.baseDaFaixa(opcoes.get(i - 1)),
                    menu.baseDaFaixa(opcoes.get(i)) + MenuPrincipal.ALTURA_LINHA, 0.001f);
        }
        for (Opcao opcao : opcoes) {
            float topo = menu.topoDoTexto(opcao);
            assertEquals(Optional.of(opcao), menu.opcaoEm(MenuPrincipal.X + 5f, topo - 10f), "meio do texto");
        }
    }

    @Test
    @DisplayName("fora da coluna do menu nenhum clique escolhe opção; a última faixa fica acima do rodapé")
    void pontoFora() {
        float y = menu.baseDaFaixa(Opcao.RANKING_LOCAL) + 5f;
        assertTrue(menu.opcaoEm(MenuPrincipal.X - 1f, y).isEmpty());
        assertTrue(menu.opcaoEm(MenuPrincipal.X + MenuPrincipal.LARGURA + 1f, y).isEmpty());
        assertTrue(menu.opcaoEm(400f, menu.topoDoTexto(Opcao.NOVA_MISSAO) + 40f).isEmpty());
        assertTrue(menu.opcaoEm(400f, menu.baseDaFaixa(Opcao.SAIR) - 1f).isEmpty());
        assertFalse(menu.baseDaFaixa(Opcao.SAIR) < 165f, "espaço para o recorde e os avisos embaixo");
    }
}
