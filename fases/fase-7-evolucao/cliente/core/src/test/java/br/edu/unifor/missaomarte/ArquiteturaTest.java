package br.edu.unifor.missaomarte;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Verifica a regra de dependência entre camadas lendo os imports do código-fonte.
 * Roda a partir da pasta do módulo core (padrão do Gradle).
 *
 * <p>Na Fase 3 a interface deixou de ser o console e passou a ser o libGDX (pacote {@code gdx}).
 * As regras continuam as mesmas: só a camada de interface conhece a biblioteca de interface.
 */
class ArquiteturaTest {

    private static final Path RAIZ = Path.of("src/main/java/br/edu/unifor/missaomarte");
    private static final String PACOTE = "br.edu.unifor.missaomarte.";
    private static final String LIBGDX = "com.badlogic.";

    @Test
    @DisplayName("domain depende apenas de Java e do próprio domain")
    void dominioIsolado() {
        List<String> violacoes = importsQueNaoComecamCom("domain", "java.", PACOTE + "domain.");

        assertTrue(violacoes.isEmpty(), "Imports proibidos no domain: " + violacoes);
    }

    @Test
    @DisplayName("application não conhece a interface gdx, a infraestrutura nem o libGDX")
    void aplicacaoIsolada() {
        List<String> violacoes = importsQueNaoComecamCom("application",
                "java.", PACOTE + "domain.", PACOTE + "application.");

        assertTrue(violacoes.isEmpty(), "Imports proibidos em application: " + violacoes);
    }

    @Test
    @DisplayName("infrastructure implementa as portas da aplicação sem conhecer a interface gdx nem o libGDX")
    void infraestruturaSemInterface() {
        List<String> violacoes = importsQueNaoComecamCom("infrastructure",
                "java.", PACOTE + "domain.", PACOTE + "application.", PACOTE + "infrastructure.");

        assertTrue(violacoes.isEmpty(), "Imports proibidos em infrastructure: " + violacoes);
    }

    @Test
    @DisplayName("nenhum arquivo fora do pacote gdx menciona com.badlogic")
    void libgdxSoNoPacoteGdx() {
        // Busca o texto, não só os imports: pega também nomes qualificados (com.badlogic.gdx.Gdx.app...).
        List<String> violacoes = Stream.of("domain", "application", "infrastructure")
                .flatMap(ArquiteturaTest::arquivosJava)
                .filter(arquivo -> ler(arquivo).contains(LIBGDX))
                .map(Path::toString)
                .collect(Collectors.toList());

        assertTrue(violacoes.isEmpty(), "libGDX fora do pacote gdx: " + violacoes);
    }

    @Test
    @DisplayName("domain e application não fazem rede: o HTTP fica no adaptador do pacote gdx (Fase 5)")
    void redeSoNoAdaptador() {
        List<String> violacoes = Stream.of("domain", "application")
                .flatMap(ArquiteturaTest::arquivosJava)
                .filter(arquivo -> ler(arquivo).contains("java.net"))
                .map(Path::toString)
                .collect(Collectors.toList());

        assertTrue(violacoes.isEmpty(), "Rede fora do adaptador: " + violacoes);
    }

    @Test
    @DisplayName("o core não conhece o Android: nenhuma camada importa android.* (Fase 6)")
    void coreSemAndroid() {
        List<String> violacoes = Stream.of("domain", "application", "infrastructure", "gdx")
                .flatMap(ArquiteturaTest::arquivosJava)
                .filter(arquivo -> ler(arquivo).lines().anyMatch(linha -> linha.trim().startsWith("import android")))
                .map(Path::toString)
                .collect(Collectors.toList());

        assertTrue(violacoes.isEmpty(), "Android dentro do core: " + violacoes);
    }

    @Test
    @DisplayName("regras não leem teclado nem escrevem no console")
    void entradaESaidaSoNaInterface() {
        List<String> violacoes = Stream.of("domain", "application", "infrastructure")
                .flatMap(ArquiteturaTest::arquivosJava)
                .filter(arquivo -> {
                    String codigo = ler(arquivo);
                    return codigo.contains("System.out") || codigo.contains("System.in") || codigo.contains("Scanner");
                })
                .map(Path::toString)
                .collect(Collectors.toList());

        assertTrue(violacoes.isEmpty(), "Entrada/saída de console nas regras: " + violacoes);
    }

    private static List<String> importsQueNaoComecamCom(String camada, String... permitidos) {
        return arquivosJava(camada)
                .flatMap(arquivo -> ler(arquivo).lines()
                        .map(String::trim)
                        .filter(linha -> linha.startsWith("import "))
                        .map(linha -> linha.replaceFirst("^import\\s+(static\\s+)?", "").replace(";", ""))
                        .filter(importado -> Stream.of(permitidos).noneMatch(importado::startsWith))
                        .map(importado -> arquivo.getFileName() + " -> " + importado))
                .collect(Collectors.toList());
    }

    private static Stream<Path> arquivosJava(String camada) {
        Path pasta = RAIZ.resolve(camada);
        assertTrue(Files.isDirectory(pasta), "Pasta não encontrada: " + pasta.toAbsolutePath());
        try (Stream<Path> arquivos = Files.walk(pasta)) {
            return arquivos.filter(arquivo -> arquivo.toString().endsWith(".java"))
                    .collect(Collectors.toList())
                    .stream();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String ler(Path arquivo) {
        try {
            return Files.readString(arquivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
