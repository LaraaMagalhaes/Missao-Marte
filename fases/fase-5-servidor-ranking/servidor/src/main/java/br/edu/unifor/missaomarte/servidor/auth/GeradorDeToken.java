package br.edu.unifor.missaomarte.servidor.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.stereotype.Component;

/**
 * Cria tokens opacos: 32 bytes de {@link SecureRandom} (256 bits) em Base64 sem padding, seguros
 * para cabeçalho HTTP. "Opaco" quer dizer que o token não carrega dado nenhum; só o banco sabe a
 * quem ele pertence.
 */
@Component
public class GeradorDeToken {

    private static final int BYTES = 32;

    private final SecureRandom aleatorio = new SecureRandom();

    public String novo() {
        byte[] bytes = new byte[BYTES];
        aleatorio.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * SHA-256 do token, o que vai para o banco. Um hash rápido basta aqui (diferente da senha):
     * o token já é aleatório com 256 bits, então não dá para adivinhá-lo testando candidatos.
     */
    public String hash(String token) {
        try {
            byte[] resumo = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumo);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível na JVM", e);
        }
    }
}
