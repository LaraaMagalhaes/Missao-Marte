package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.application.MissaoFactory;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FormularioNovaPartidaTest {

    private final FormularioNovaPartida formulario = new FormularioNovaPartida();

    @Test
    @DisplayName("começa com os padrões do console: piloto anônimo, médio e tamanho 5")
    void padroes() {
        assertEquals("Piloto Anônimo", formulario.piloto());
        assertEquals(Dificuldade.MEDIO, formulario.dificuldade());
        assertEquals(5, formulario.raio());
        assertEquals(5, formulario.mapa().raio());
    }

    @Test
    @DisplayName("digita e apaga o nome, aceitando acentos")
    void digitarEApagar() {
        digitar("Conceição");
        assertEquals("Conceição", formulario.piloto());

        formulario.apagar();
        formulario.apagar();
        assertEquals("Conceiç", formulario.piloto());

        for (int i = 0; i < 20; i++) {
            formulario.apagar();
        }
        assertEquals("", formulario.nomeDigitado());
        assertEquals("Piloto Anônimo", formulario.piloto());
    }

    @Test
    @DisplayName("recusa teclas de controle e caracteres que a fonte não desenha")
    void recusaCaracteresInvalidos() {
        assertFalse(formulario.digitar('\b'));
        assertFalse(formulario.digitar('\r'));
        assertFalse(formulario.digitar('\t'));
        assertFalse(formulario.digitar('€'));
        assertFalse(formulario.digitar('\uD83D')); // metade de um emoji
        assertTrue(formulario.digitar('ç'));
        assertEquals("ç", formulario.nomeDigitado());
    }

    @Test
    @DisplayName("não começa com espaço nem repete espaços")
    void espacos() {
        assertFalse(formulario.digitar(' '));
        digitar("Ana  Bia");
        assertEquals("Ana Bia", formulario.piloto());
    }

    @Test
    @DisplayName("o nome tem no máximo 16 caracteres")
    void limiteDoNome() {
        digitar("Comandante_Lara_");

        assertFalse(formulario.digitar('X'));
        assertEquals(FormularioNovaPartida.TAMANHO_MAXIMO_NOME, formulario.nomeDigitado().length());
        assertEquals("Comandante_Lara_", formulario.piloto());
    }

    @Test
    @DisplayName("a dificuldade dá a volta nos dois sentidos")
    void cicloDeDificuldade() {
        formulario.proximaDificuldade();
        assertEquals(Dificuldade.DIFICIL, formulario.dificuldade());
        formulario.proximaDificuldade();
        assertEquals(Dificuldade.FACIL, formulario.dificuldade());
        formulario.dificuldadeAnterior();
        assertEquals(Dificuldade.DIFICIL, formulario.dificuldade());
    }

    @Test
    @DisplayName("o mapa não passa do máximo da tela nem fica abaixo do mínimo da dificuldade")
    void limitesDoMapa() {
        for (int i = 0; i < 20; i++) {
            formulario.aumentarMapa();
        }
        assertEquals(FormularioNovaPartida.RAIO_MAXIMO_NA_TELA, formulario.raio());

        for (int i = 0; i < 20; i++) {
            formulario.diminuirMapa();
        }
        assertEquals(MissaoFactory.raioMinimo(Dificuldade.MEDIO), formulario.raio());
    }

    @Test
    @DisplayName("trocar para uma dificuldade maior amplia o mapa se ele não comportar os elementos")
    void dificuldadeAmpliaMapa() {
        formulario.dificuldadeAnterior(); // fácil
        for (int i = 0; i < 20; i++) {
            formulario.diminuirMapa();
        }
        assertEquals(MissaoFactory.raioMinimo(Dificuldade.FACIL), formulario.raio());

        formulario.dificuldadeAnterior(); // difícil

        assertEquals(Dificuldade.DIFICIL, formulario.dificuldade());
        assertEquals(MissaoFactory.raioMinimo(Dificuldade.DIFICIL), formulario.raio());
        assertTrue(MissaoFactory.comporta(Dificuldade.DIFICIL, formulario.mapa()));
    }

    @Test
    @DisplayName("escolher a dificuldade direto também respeita o mapa mínimo")
    void selecionarDireto() {
        for (int i = 0; i < 20; i++) {
            formulario.diminuirMapa();
        }
        formulario.selecionar(Dificuldade.DIFICIL);

        assertEquals(Dificuldade.DIFICIL, formulario.dificuldade());
        assertTrue(MissaoFactory.comporta(Dificuldade.DIFICIL, formulario.mapa()));
    }

    @Test
    @DisplayName("conectado, o piloto é o nome da conta e o campo não aceita digitação nem apagar")
    void nomeDaContaNaoEditavel() {
        digitar("Outro");
        formulario.usarNomeDaConta("Lara");

        assertFalse(formulario.digitar('x'));
        formulario.apagar();

        assertTrue(formulario.nomeDaConta());
        assertEquals("Lara", formulario.piloto());
    }

    @Test
    @DisplayName("definir o nome (caixa do celular) aplica as regras; com conta conectada, nada muda")
    void definirNome() {
        formulario.definirNome("  Ana  Clara#   da Silva Souza");
        assertEquals("Ana Clara da Sil", formulario.nomeDigitado(), "sem '#', sem espaço duplo, até 16");

        formulario.usarNomeDaConta("Lara");
        formulario.definirNome("Outro");
        assertEquals("Lara", formulario.piloto());
    }

    private void digitar(String texto) {
        texto.chars().forEach(c -> formulario.digitar((char) c));
    }
}
