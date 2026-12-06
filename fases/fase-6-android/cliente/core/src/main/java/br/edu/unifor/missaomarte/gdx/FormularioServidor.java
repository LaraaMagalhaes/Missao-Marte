package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.servidor.EnderecoInvalidoException;
import br.edu.unifor.missaomarte.application.servidor.EnderecoServidor;
import java.util.Objects;

/**
 * Estado da tela "Servidor": máquina, porta, HTTPS e o campo em foco. Só aceita os caracteres
 * que podem formar um endereço; a validação completa é a do {@link EnderecoServidor}, feita em
 * {@link #montar()}. Java puro, testado sem janela.
 */
public final class FormularioServidor {

    public enum Campo { MAQUINA, PORTA }

    public static final int MAQUINA_MAXIMA = 253;
    public static final int PORTA_MAXIMA_DIGITOS = 5;

    private final StringBuilder maquina = new StringBuilder();
    private final StringBuilder porta = new StringBuilder();
    private boolean https;
    private Campo campo = Campo.MAQUINA;

    /** Começa mostrando o endereço em uso. */
    public FormularioServidor(EnderecoServidor atual) {
        carregar(atual);
    }

    public void carregar(EnderecoServidor endereco) {
        Objects.requireNonNull(endereco, "endereco");
        maquina.setLength(0);
        maquina.append(endereco.maquina());
        porta.setLength(0);
        porta.append(endereco.porta());
        https = endereco.https();
    }

    /** Acrescenta um caractere ao campo em foco. Devolve false se ele foi recusado. */
    public boolean digitar(char caractere) {
        if (campo == Campo.MAQUINA) {
            if (maquina.length() >= MAQUINA_MAXIMA || !aceitoNaMaquina(caractere)) {
                return false;
            }
            maquina.append(caractere);
            return true;
        }
        if (porta.length() >= PORTA_MAXIMA_DIGITOS || caractere < '0' || caractere > '9') {
            return false;
        }
        porta.append(caractere);
        return true;
    }

    /**
     * Troca todo o texto de um campo (caixa de texto do celular), aplicando as mesmas regras da
     * digitação a cada caractere: o que seria recusado é descartado.
     */
    public void definirTexto(Campo alvo, String texto) {
        Campo anterior = campo;
        campo = alvo;
        (alvo == Campo.MAQUINA ? maquina : porta).setLength(0);
        for (char caractere : (texto == null ? "" : texto).toCharArray()) {
            digitar(caractere);
        }
        campo = anterior;
    }

    public void apagar() {
        StringBuilder alvo = campo == Campo.MAQUINA ? maquina : porta;
        if (alvo.length() > 0) {
            alvo.deleteCharAt(alvo.length() - 1);
        }
    }

    public void proximoCampo() {
        campo = campo == Campo.MAQUINA ? Campo.PORTA : Campo.MAQUINA;
    }

    public void focar(Campo escolhido) {
        campo = Objects.requireNonNull(escolhido, "campo");
    }

    public void alternarHttps() {
        https = !https;
    }

    public Campo campo() {
        return campo;
    }

    public String maquina() {
        return maquina.toString();
    }

    public String porta() {
        return porta.toString();
    }

    public boolean https() {
        return https;
    }

    /** O endereço digitado, validado. A mensagem da exceção é para o jogador. */
    public EnderecoServidor montar() {
        if (maquina.length() == 0) {
            throw new EnderecoInvalidoException("Informe o endereço do servidor.");
        }
        if (porta.length() == 0) {
            throw new EnderecoInvalidoException("Informe a porta.");
        }
        return new EnderecoServidor(maquina.toString(), Integer.parseInt(porta.toString()), https);
    }

    // Letras, números, ponto e hífen: o que forma um IPv4 ou um nome de máquina.
    private static boolean aceitoNaMaquina(char caractere) {
        return (caractere >= 'a' && caractere <= 'z') || (caractere >= 'A' && caractere <= 'Z')
                || (caractere >= '0' && caractere <= '9') || caractere == '.' || caractere == '-';
    }
}
