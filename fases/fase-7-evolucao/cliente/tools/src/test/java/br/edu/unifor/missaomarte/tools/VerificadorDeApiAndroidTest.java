package br.edu.unifor.missaomarte.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

/** Usa uma base de APIs pequena, escrita aqui, no mesmo formato do api-versions.xml do SDK. */
class VerificadorDeApiAndroidTest {

    private static final String BASE = """
            <api version="3">
              <class name="java/lang/Object" since="1">
                <method name="toString()Ljava/lang/String;"/>
              </class>
              <class name="java/util/Collection" since="1">
                <method name="stream()Ljava/util/stream/Stream;" since="24"/>
              </class>
              <class name="java/util/List" since="1">
                <implements name="java/util/Collection"/>
                <method name="of(Ljava/lang/Object;)Ljava/util/List;" since="30"/>
              </class>
              <class name="java/nio/file/Files" since="26">
                <extends name="java/lang/Object"/>
                <method name="readAllBytes(Ljava/nio/file/Path;)[B"/>
              </class>
              <class name="java/lang/StringBuilder" since="1">
                <extends name="java/lang/Object"/>
              </class>
            </api>
            """;

    private final VerificadorDeApiAndroid verificador = new VerificadorDeApiAndroid(base());

    @Test
    @DisplayName("acha a versão no próprio método, na classe ou nas interfaces")
    void versaoDoMetodo() {
        assertEquals(30, verificador.apiDoMetodo("java/util/List", "of(Ljava/lang/Object;)Ljava/util/List;"));
        assertEquals(26, verificador.apiDoMetodo("java/nio/file/Files", "readAllBytes(Ljava/nio/file/Path;)[B"));
        assertEquals(24, verificador.apiDoMetodo("java/util/List", "stream()Ljava/util/stream/Stream;"));
        assertEquals(1, verificador.apiDoMetodo("java/nio/file/Files", "toString()Ljava/lang/String;"));
    }

    @Test
    @DisplayName("método ausente numa classe do Android é inexistente; classe fora da base é desconhecida")
    void ausentes() {
        assertEquals(VerificadorDeApiAndroid.INEXISTENTE, verificador.apiDoMetodo("java/nio/file/Files",
                "readString(Ljava/nio/file/Path;)Ljava/lang/String;"));
        assertEquals(VerificadorDeApiAndroid.DESCONHECIDO, verificador.apiDoMetodo("java/lang/Inventada", "x()V"));
        assertEquals(1, verificador.apiDoMetodo("java/lang/StringBuilder", "setLength(I)V"), "herança de classe oculta");
    }

    @Test
    @DisplayName("linhas do dexdump: aponta o que passa do mínimo e quem chama")
    void linhasDoDexdump() {
        Map<String, Set<String>> problemas = new TreeMap<>();
        verificador.verificarLinha("  Class descriptor  : 'Lbr/edu/Exemplo;'", 26, problemas);
        int chamadas = verificador.verificarLinha(
                "0004: invoke-static {v0}, Ljava/util/List;.of:(Ljava/lang/Object;)Ljava/util/List; // method@0001",
                26, problemas);
        verificador.verificarLinha(
                "0008: invoke-static {v0}, Ljava/nio/file/Files;.readAllBytes:(Ljava/nio/file/Path;)[B // method@0002",
                26, problemas);
        verificador.verificarLinha(
                "000c: invoke-static {v0}, Ljava/nio/file/Files;.readString:(Ljava/nio/file/Path;)Ljava/lang/String; // m",
                26, problemas);

        assertEquals(1, chamadas);
        assertEquals(2, problemas.size());
        assertTrue(problemas.containsKey("API 30  java.util.List.of"));
        assertTrue(problemas.get("não existe no Android  java.nio.file.Files.readString").contains("Lbr/edu/Exemplo;"));
    }

    private static Document base() {
        try {
            return DocumentBuilderFactory.newInstance().newDocumentBuilder()
                    .parse(new ByteArrayInputStream(BASE.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
