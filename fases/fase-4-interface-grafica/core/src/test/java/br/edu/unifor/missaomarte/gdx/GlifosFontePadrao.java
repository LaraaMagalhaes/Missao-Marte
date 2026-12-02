package br.edu.unifor.missaomarte.gdx;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Lê, de dentro do jar do libGDX, a lista de caracteres que a fonte padrão sabe desenhar.
 * O arquivo .fnt é texto puro ("char id=231 ..."), então os testes conferem os textos
 * das telas sem criar a BitmapFont, que exigiria OpenGL.
 */
final class GlifosFontePadrao {

    private static final String ARQUIVO = "com/badlogic/gdx/utils/lsans-15.fnt";
    private static final Pattern CARACTERE = Pattern.compile("^char id=(\\d+)", Pattern.MULTILINE);
    private static Set<Integer> glifos;

    private GlifosFontePadrao() {
    }

    static synchronized Set<Integer> todos() {
        if (glifos == null) {
            glifos = carregar();
        }
        return glifos;
    }

    /** Caracteres do texto que a fonte não tem (quebra de linha é ignorada: não é desenhada). */
    static String ausentes(String texto) {
        return texto.chars()
                .filter(c -> c != '\n' && !todos().contains(c))
                .mapToObj(c -> new String(Character.toChars(c)))
                .distinct()
                .collect(Collectors.joining());
    }

    private static Set<Integer> carregar() {
        try (InputStream entrada = GlifosFontePadrao.class.getClassLoader().getResourceAsStream(ARQUIVO)) {
            if (entrada == null) {
                throw new IllegalStateException("Fonte padrão não encontrada no classpath: " + ARQUIVO);
            }
            Matcher ids = CARACTERE.matcher(new String(entrada.readAllBytes(), StandardCharsets.UTF_8));
            return ids.results().map(id -> Integer.parseInt(id.group(1))).collect(Collectors.toUnmodifiableSet());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
