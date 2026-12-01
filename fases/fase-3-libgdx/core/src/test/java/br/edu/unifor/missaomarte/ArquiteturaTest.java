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
 * Roda a partir da pasta do projeto (padrão do Gradle).
 */
class ArquiteturaTest {

    private static final Path RAIZ = Path.of("src/main/java/br/edu/unifor/missaomarte");
    private static final String PACOTE = "br.edu.unifor.missaomarte.";

    @Test
    @DisplayName("domain depende apenas de Java e do próprio domain")
    void dominioIsolado() {
        List<String> violacoes = importsQueNaoComecamCom("domain", "java.", PACOTE + "domain.");

        assertTrue(violacoes.isEmpty(), "Imports proibidos no domain: " + violacoes);
    }

    @Test
    @DisplayName("application não conhece console, infraestrutura nem bibliotecas de interface")
    void aplicacaoIsolada() {
        List<String> violacoes = importsQueNaoComecamCom("application",
                "java.", PACOTE + "domain.", PACOTE + "application.");

        assertTrue(violacoes.isEmpty(), "Imports proibidos em application: " + violacoes);
    }

    @Test
    @DisplayName("só o console lê o teclado e escreve na tela")
    void entradaESaidaSoNoConsole() {
        List<String> violacoes = Stream.of("domain", "application", "infrastructure")
                .flatMap(ArquiteturaTest::arquivosJava)
                .filter(arquivo -> {
                    String codigo = ler(arquivo);
                    return codigo.contains("System.out") || codigo.contains("System.in") || codigo.contains("Scanner");
                })
                .map(Path::toString)
                .collect(Collectors.toList());

        assertTrue(violacoes.isEmpty(), "Entrada/saída fora do console: " + violacoes);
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
