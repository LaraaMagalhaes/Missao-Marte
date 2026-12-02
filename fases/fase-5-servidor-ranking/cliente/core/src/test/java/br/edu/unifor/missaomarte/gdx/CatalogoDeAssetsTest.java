package br.edu.unifor.missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.unifor.missaomarte.gdx.CatalogoDeAssets.Imagem;
import br.edu.unifor.missaomarte.gdx.VisualDaNave.EstagioDano;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Confere os arquivos de verdade, na pasta assets/ da fase (o teste roda dentro de core/).
 * O tamanho do PNG é lido do cabeçalho (bytes 16 a 23), sem carregar a imagem nem usar OpenGL.
 */
class CatalogoDeAssetsTest {

    private static final Path ASSETS = Path.of("..", "assets");

    @Test
    @DisplayName("toda imagem do catálogo existe e tem o tamanho declarado na sua folha")
    void imagensExistemComOTamanhoCerto() throws IOException {
        for (Imagem imagem : CatalogoDeAssets.imagens()) {
            Path arquivo = ASSETS.resolve(imagem.caminho());
            assertTrue(Files.isRegularFile(arquivo), "Arquivo não encontrado: " + arquivo);

            int[] tamanho = tamanhoDoPng(arquivo);
            assertEquals(imagem.folha().largura(), tamanho[0], imagem.caminho() + ": largura");
            assertEquals(imagem.folha().altura(), tamanho[1], imagem.caminho() + ": altura");
        }
    }

    @Test
    @DisplayName("todo som do catálogo existe e é um arquivo Ogg")
    void sonsExistem() throws IOException {
        for (String som : CatalogoDeAssets.sons()) {
            Path arquivo = ASSETS.resolve(som);
            assertTrue(Files.isRegularFile(arquivo), "Arquivo não encontrado: " + arquivo);
            try (InputStream entrada = Files.newInputStream(arquivo)) {
                assertEquals("OggS", new String(entrada.readNBytes(4)), som);
            }
        }
    }

    @Test
    @DisplayName("há um sprite de nave para cada estágio de dano")
    void naveParaCadaEstagio() {
        for (EstagioDano estagio : EstagioDano.values()) {
            assertTrue(CatalogoDeAssets.NAVE.containsKey(estagio), estagio.name());
        }
    }

    @Test
    @DisplayName("as folhas dos personagens têm a quantidade de quadros esperada")
    void quadrosDosPersonagens() {
        assertEquals(6, CatalogoDeAssets.PROFESSOR.folha().quantidade());
        assertEquals(6, CatalogoDeAssets.ENGENHEIRO.folha().quantidade());
        assertEquals(4, CatalogoDeAssets.ASTRONAUTA.folha().quantidade());
        assertEquals(3, CatalogoDeAssets.BARRA_DE_VIDA.folha().quantidade());
    }

    private static int[] tamanhoDoPng(Path arquivo) throws IOException {
        try (DataInputStream entrada = new DataInputStream(Files.newInputStream(arquivo))) {
            byte[] assinatura = entrada.readNBytes(8);
            assertEquals((byte) 0x89, assinatura[0], arquivo + " não é PNG");
            entrada.skipNBytes(8); // tamanho e tipo do bloco IHDR
            return new int[] {entrada.readInt(), entrada.readInt()};
        }
    }
}
