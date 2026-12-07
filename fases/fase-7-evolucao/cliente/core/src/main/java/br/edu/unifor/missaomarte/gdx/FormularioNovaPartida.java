package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.MissaoFactory;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import br.edu.unifor.missaomarte.domain.Mapa;

/**
 * Estado do formulário da tela "Nova partida": nome do piloto, dificuldade e tamanho do mapa.
 *
 * <p>Equivale às três perguntas do console (nome, dificuldade, tamanho), com os mesmos padrões:
 * nome vazio vira "Piloto Anônimo", a dificuldade começa em médio e o tamanho em 5.
 * O tamanho nunca fica abaixo do mínimo que a dificuldade exige ({@link MissaoFactory#raioMinimo}),
 * a mesma proteção que o console aplica para não travar o sorteio do cenário.
 *
 * <p>Separado da tela para ser testado sem janela: a tela só repassa teclas e desenha os valores.
 */
public final class FormularioNovaPartida {

    public static final String PILOTO_PADRAO = "Piloto Anônimo";
    public static final int TAMANHO_MAXIMO_NOME = 16;
    public static final int RAIO_PADRAO = 5;
    /**
     * Limite da janela, não da regra: o domínio aceita até {@link Mapa#RAIO_MAXIMO}, mas com
     * mais de 21 x 21 células cada uma ficaria pequena demais para ler a letra.
     */
    public static final int RAIO_MAXIMO_NA_TELA = 10;

    private static final Dificuldade[] DIFICULDADES = Dificuldade.values();

    private final StringBuilder nome = new StringBuilder();
    private Dificuldade dificuldade = Dificuldade.MEDIO;
    private int raio = RAIO_PADRAO;
    /** Fase 5: quem está conectado joga com o nome da conta, que não pode ser editado. */
    private boolean nomeDaConta;

    /** Usa o nome da conta conectada: o campo de nome deixa de aceitar digitação. */
    public void usarNomeDaConta(String nomeConta) {
        nome.setLength(0);
        nome.append(java.util.Objects.requireNonNull(nomeConta, "nomeConta"));
        nomeDaConta = true;
    }

    public boolean nomeDaConta() {
        return nomeDaConta;
    }

    /** Acrescenta um caractere digitado. Devolve false se ele foi recusado. */
    public boolean digitar(char caractere) {
        if (nomeDaConta || nome.length() >= TAMANHO_MAXIMO_NOME || !aceito(caractere)) {
            return false;
        }
        if (caractere == ' ' && (nome.length() == 0 || nome.charAt(nome.length() - 1) == ' ')) {
            return false;
        }
        nome.append(caractere);
        return true;
    }

    /**
     * Troca o nome inteiro (caixa de texto do celular, Fase 6), com as mesmas regras da digitação
     * a cada caractere. Não faz nada quando o nome é o da conta conectada.
     */
    public void definirNome(String texto) {
        if (nomeDaConta) {
            return;
        }
        nome.setLength(0);
        for (char caractere : (texto == null ? "" : texto).toCharArray()) {
            digitar(caractere);
        }
    }

    public void apagar() {
        if (!nomeDaConta && nome.length() > 0) {
            nome.deleteCharAt(nome.length() - 1);
        }
    }

    public void proximaDificuldade() {
        mudarDificuldade(1);
    }

    public void dificuldadeAnterior() {
        mudarDificuldade(DIFICULDADES.length - 1);
    }

    /** Escolha direta (clique no botão da dificuldade); amplia o mapa se ele ficar pequeno demais. */
    public void selecionar(Dificuldade escolhida) {
        dificuldade = java.util.Objects.requireNonNull(escolhida, "dificuldade");
        raio = Math.max(raio, raioMinimo());
    }

    public void aumentarMapa() {
        raio = Math.min(raio + 1, RAIO_MAXIMO_NA_TELA);
    }

    public void diminuirMapa() {
        raio = Math.max(raio - 1, raioMinimo());
    }

    /** O que foi digitado, sem espaços nas pontas (pode estar vazio). */
    public String nomeDigitado() {
        return nome.toString().trim();
    }

    /** Nome que vai para a partida e para o ranking. */
    public String piloto() {
        String digitado = nomeDigitado();
        return digitado.isEmpty() ? PILOTO_PADRAO : digitado;
    }

    public Dificuldade dificuldade() {
        return dificuldade;
    }

    public int raio() {
        return raio;
    }

    public Mapa mapa() {
        return new Mapa(raio);
    }

    public int raioMinimo() {
        return MissaoFactory.raioMinimo(dificuldade);
    }

    private void mudarDificuldade(int passo) {
        dificuldade = DIFICULDADES[(dificuldade.ordinal() + passo) % DIFICULDADES.length];
        // Trocar para uma dificuldade com mais elementos pode exigir um mapa maior.
        raio = Math.max(raio, raioMinimo());
    }

    // Letras (inclusive acentuadas), dígitos e alguns sinais, todos dentro do Latin-1,
    // que é a faixa coberta pela fonte padrão. Teclas de controle (Enter, Tab, Backspace) ficam de fora.
    private static boolean aceito(char caractere) {
        if (caractere > 0xFF) {
            return false;
        }
        return Character.isLetterOrDigit(caractere) || " .-_'".indexOf(caractere) >= 0;
    }
}
