package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import br.edu.unifor.missaomarte.application.EventoPartida;
import br.edu.unifor.missaomarte.application.TipoEvento;
import br.edu.unifor.missaomarte.domain.Engenheiro;
import br.edu.unifor.missaomarte.domain.Posicao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class TextosEventosTest {

    private final TextosEventos textos = new TextosEventos();

    @Test
    @DisplayName("embarque mostra o nome do passageiro e os pontos ganhos")
    void embarque() {
        EventoPartida evento = EventoPartida.embarque(new Engenheiro("Eng. Rosa", new Posicao(1, 2)));

        assertEquals("Eng. Rosa embarcou! +15 pontos.", textos.texto(evento));
    }

    @Test
    @DisplayName("colisão mostra a penalidade em pontos e as vidas restantes")
    void colisao() {
        assertEquals("Colisão! -5 pontos. Vidas restantes: 2.", textos.texto(EventoPartida.colisao(2)));
    }

    @Test
    @DisplayName("entrega na plataforma mostra quantos passageiros desembarcaram")
    void entrega() {
        assertEquals("Plataforma alcançada! 3 passageiro(s) entregue(s).", textos.texto(EventoPartida.entrega(3)));
    }

    // Um caractere que a fonte não tem (os emojis do console, por exemplo) some da tela
    // sem erro nenhum. O teste confere cada letra contra a lista de glifos da fonte padrão.
    @ParameterizedTest(name = "{0}")
    @EnumSource(TipoEvento.class)
    @DisplayName("todo evento tem texto, e a fonte padrão desenha todas as letras dele")
    void todoEventoTemTextoDesenhavel(TipoEvento tipo) {
        String texto = textos.texto(new EventoPartida(tipo, "Dr. Silva", 1));

        assertFalse(texto.isBlank());
        assertEquals("", GlifosFontePadrao.ausentes(texto), "Caracteres sem glifo em: " + texto);
    }

    @Test
    @DisplayName("a lista de glifos reconhece acentos e recusa emojis")
    void conferenciaDaFonte() {
        assertEquals("", GlifosFontePadrao.ausentes("Missão Difícil: ação, você, Ângela"));
        assertEquals("🚀", GlifosFontePadrao.ausentes("Decolagem 🚀"));
    }
}
