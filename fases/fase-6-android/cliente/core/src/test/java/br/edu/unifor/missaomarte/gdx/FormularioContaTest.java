package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.gdx.FormularioConta.Campo;
import br.edu.unifor.missaomarte.gdx.FormularioConta.Modo;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FormularioContaTest {

    private final FormularioConta formulario = new FormularioConta();

    @Test
    @DisplayName("nome aceita letras com acento, números, _ e -, até 16; recusa espaço e símbolos")
    void caracteresDoNome() {
        digitar("Lúcia_2-x");
        assertFalse(formulario.digitar(' '));
        assertFalse(formulario.digitar(';'));
        assertFalse(formulario.digitar('\t'));
        assertEquals("Lúcia_2-x", formulario.nome());

        digitar("abcdefghij");
        assertEquals(16, formulario.nome().length());
    }

    @Test
    @DisplayName("senha aceita símbolos e espaço, aparece só como asteriscos e para em 72 bytes")
    void senhaMascaradaELimitada() {
        formulario.proximoCampo();
        digitar("a\"b\\c d!");
        assertEquals("a\"b\\c d!", formulario.senha());
        assertEquals("********", formulario.senhaMascarada());
        assertFalse(formulario.digitar('\n'));

        formulario.esquecerSenha();
        for (int i = 0; i < 40; i++) {
            formulario.digitar('é'); // 2 bytes cada
        }
        assertEquals(36, formulario.senha().length());
    }

    @Test
    @DisplayName("Tab troca o campo, apagar age só no campo em foco e F2 alterna o modo")
    void camposEModo() {
        digitar("Lara");
        formulario.proximoCampo();
        assertEquals(Campo.SENHA, formulario.campo());
        digitar("12");
        formulario.apagar();
        assertEquals("1", formulario.senha());
        assertEquals("Lara", formulario.nome());

        formulario.focar(Campo.NOME);
        formulario.apagar();
        assertEquals("Lar", formulario.nome());

        assertEquals(Modo.ENTRAR, formulario.modo());
        formulario.alternarModo();
        assertEquals(Modo.CRIAR_CONTA, formulario.modo());
    }

    @Test
    @DisplayName("valida antes de enviar: nome curto, senha vazia e, ao criar conta, senha curta")
    void validacao() {
        digitar("Li");
        assertTrue(formulario.problema().orElseThrow().contains("3 a 16"));

        digitar("a");
        assertEquals(Optional.of("Digite a senha."), formulario.problema());

        formulario.proximoCampo();
        digitar("1234");
        assertEquals(Optional.empty(), formulario.problema(), "para entrar, o servidor decide");

        formulario.modo(Modo.CRIAR_CONTA);
        assertTrue(formulario.problema().orElseThrow().contains("8 caracteres"));
        digitar("5678");
        assertEquals(Optional.empty(), formulario.problema());
    }

    @Test
    @DisplayName("definir texto (caixa do celular) aplica as mesmas regras e não muda o foco")
    void definirTexto() {
        formulario.definirTexto(Campo.NOME, "Lara Magalhães!_123456789");
        formulario.definirTexto(Campo.SENHA, "abc\tdef");

        assertEquals("LaraMagalhães_12", formulario.nome(), "sem espaço nem '!', cortado em 16");
        assertEquals("abcdef", formulario.senha());
        assertEquals("******", formulario.senhaMascarada());
        assertEquals(Campo.NOME, formulario.campo());

        formulario.definirTexto(Campo.SENHA, "é".repeat(40));
        assertEquals(36, formulario.senha().length(), "limite de 72 bytes");
    }

    private void digitar(String texto) {
        for (char caractere : texto.toCharArray()) {
            formulario.digitar(caractere);
        }
    }
}
