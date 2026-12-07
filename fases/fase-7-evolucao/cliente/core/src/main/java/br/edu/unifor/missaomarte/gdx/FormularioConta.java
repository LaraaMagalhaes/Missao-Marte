package br.edu.unifor.missaomarte.gdx;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Estado da tela "Entrar ou criar conta": dois campos (nome e senha), o campo em foco e o modo.
 *
 * <p>Repete no cliente as regras do servidor (nome de 3 a 16 letras, números, _ ou -; senha de 8
 * caracteres a 72 bytes) só para avisar antes de enviar. Quem decide de verdade é o servidor.
 * A senha nunca é mostrada: a tela desenha {@link #senhaMascarada()}.
 *
 * <p>Java puro, testado sem janela; a tela só repassa teclas e cliques.
 */
public final class FormularioConta {

    public enum Campo { NOME, SENHA }

    public enum Modo {
        ENTRAR("Entrar"),
        CRIAR_CONTA("Criar conta");

        private final String rotulo;

        Modo(String rotulo) {
            this.rotulo = rotulo;
        }

        public String rotulo() {
            return rotulo;
        }
    }

    public static final int NOME_MINIMO = 3;
    public static final int NOME_MAXIMO = 16;
    public static final int SENHA_MINIMA = 8;
    public static final int SENHA_MAXIMA_BYTES = 72;

    private final StringBuilder nome = new StringBuilder();
    private final StringBuilder senha = new StringBuilder();
    private Campo campo = Campo.NOME;
    private Modo modo = Modo.ENTRAR;

    /** Acrescenta um caractere ao campo em foco. Devolve false se ele foi recusado. */
    public boolean digitar(char caractere) {
        if (campo == Campo.NOME) {
            if (nome.length() >= NOME_MAXIMO || !aceitoNoNome(caractere)) {
                return false;
            }
            nome.append(caractere);
            return true;
        }
        if (!aceitoNaSenha(caractere) || bytes(senha + String.valueOf(caractere)) > SENHA_MAXIMA_BYTES) {
            return false;
        }
        senha.append(caractere);
        return true;
    }

    /**
     * Troca todo o texto de um campo (caixa de texto do celular, Fase 6), aplicando as mesmas
     * regras da digitação a cada caractere: o que seria recusado ou passaria do limite é descartado.
     * O campo em foco não muda.
     */
    public void definirTexto(Campo alvo, String texto) {
        Campo anterior = campo;
        campo = alvo;
        (alvo == Campo.NOME ? nome : senha).setLength(0);
        for (char caractere : (texto == null ? "" : texto).toCharArray()) {
            digitar(caractere);
        }
        campo = anterior;
    }

    public void apagar() {
        StringBuilder alvo = campo == Campo.NOME ? nome : senha;
        if (alvo.length() > 0) {
            alvo.deleteCharAt(alvo.length() - 1);
        }
    }

    /** Tab ou setas: troca o campo em foco. */
    public void proximoCampo() {
        campo = campo == Campo.NOME ? Campo.SENHA : Campo.NOME;
    }

    public void focar(Campo escolhido) {
        campo = escolhido;
    }

    /** F2 ou clique na aba: alterna entre entrar e criar conta. */
    public void alternarModo() {
        modo = modo == Modo.ENTRAR ? Modo.CRIAR_CONTA : Modo.ENTRAR;
    }

    public void modo(Modo escolhido) {
        modo = escolhido;
    }

    public Campo campo() {
        return campo;
    }

    public Modo modo() {
        return modo;
    }

    public String nome() {
        return nome.toString();
    }

    /** A senha digitada, só para enviar ao servidor. Nunca desenhar este valor. */
    public String senha() {
        return senha.toString();
    }

    /** Um asterisco por caractere: é o que aparece na tela. */
    public String senhaMascarada() {
        return "*".repeat(senha.length());
    }

    /** Depois de entrar, a senha não fica guardada no formulário. */
    public void esquecerSenha() {
        senha.setLength(0);
    }

    /** Primeiro problema que impede o envio, ou vazio se pode enviar. */
    public Optional<String> problema() {
        if (nome.length() < NOME_MINIMO) {
            return Optional.of("O nome precisa ter de " + NOME_MINIMO + " a " + NOME_MAXIMO + " caracteres.");
        }
        if (senha.length() == 0) {
            return Optional.of("Digite a senha.");
        }
        if (modo == Modo.CRIAR_CONTA && senha.length() < SENHA_MINIMA) {
            return Optional.of("A senha precisa ter pelo menos " + SENHA_MINIMA + " caracteres.");
        }
        return Optional.empty();
    }

    // Letras (inclusive acentuadas, dentro do Latin-1 que a fonte desenha), dígitos, _ e -.
    private static boolean aceitoNoNome(char caractere) {
        return caractere <= 0xFF && (Character.isLetterOrDigit(caractere) || caractere == '_' || caractere == '-');
    }

    // Qualquer caractere visível do Latin-1, inclusive espaço; Enter, Tab e Backspace ficam de fora.
    private static boolean aceitoNaSenha(char caractere) {
        return caractere >= 0x20 && caractere <= 0xFF && caractere != 0x7F && !Character.isISOControl(caractere);
    }

    private static int bytes(String texto) {
        return texto.getBytes(StandardCharsets.UTF_8).length;
    }
}
