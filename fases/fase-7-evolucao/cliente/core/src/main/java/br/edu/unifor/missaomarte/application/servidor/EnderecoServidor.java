package br.edu.unifor.missaomarte.application.servidor;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Endereço do servidor (máquina, porta e HTTPS), validado na criação: um objeto desta classe
 * nunca é inválido. Não interpreta texto livre: {@code http://x/a@b}, espaços, barras ou
 * {@code @} são recusados, e não "consertados".
 *
 * <p>A máquina é um IPv4 (quatro números de 0 a 255) ou um nome (letras, números, hífen e
 * pontos, até 253 caracteres). A porta vai de 1 a 65535. Tudo em minúsculas.
 */
public record EnderecoServidor(String maquina, int porta, boolean https) {

    public static final int PORTA_MINIMA = 1;
    public static final int PORTA_MAXIMA = 65_535;

    private static final Pattern IPV4 = Pattern.compile("(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})");
    private static final Pattern PARTE_DO_NOME = Pattern.compile("[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?");
    private static final Pattern URL = Pattern.compile("(https?)://([^:/]+)(?::(\\d{1,5}))?/?");

    public EnderecoServidor {
        Objects.requireNonNull(maquina, "maquina");
        maquina = maquina.strip().toLowerCase(Locale.ROOT);
        if (!maquinaValida(maquina)) {
            throw new EnderecoInvalidoException(
                    "Endereço inválido. Use um IP (ex.: 192.168.0.10) ou um nome (ex.: servidor.exemplo.com).");
        }
        if (porta < PORTA_MINIMA || porta > PORTA_MAXIMA) {
            throw new EnderecoInvalidoException("A porta deve ser um número de 1 a 65535.");
        }
    }

    /**
     * Lê um endereço completo, como {@code http://10.0.2.2:8080} ou {@code https://exemplo.com}.
     * Sem porta, vale a padrão do protocolo (80 ou 443). Caminho, usuário ou parâmetros são recusados.
     */
    public static EnderecoServidor deUrl(String url) {
        Matcher partes = URL.matcher(url == null ? "" : url.strip());
        if (!partes.matches()) {
            throw new EnderecoInvalidoException("Endereço inválido: use http://máquina:porta ou https://máquina.");
        }
        boolean https = partes.group(1).equals("https");
        int porta = partes.group(3) == null ? (https ? 443 : 80) : Integer.parseInt(partes.group(3));
        return new EnderecoServidor(partes.group(2), porta, https);
    }

    /** URL base para as chamadas, sem a porta quando ela é a padrão do protocolo. */
    public String url() {
        boolean portaPadrao = https ? porta == 443 : porta == 80;
        return (https ? "https" : "http") + "://" + maquina + (portaPadrao ? "" : ":" + porta);
    }

    /**
     * A própria máquina ou uma rede privada (casa, laboratório, emulador): {@code localhost},
     * {@code 127.x}, {@code 10.x}, {@code 172.16.x} a {@code 172.31.x}, {@code 192.168.x} e
     * {@code 169.254.x}. Fora disso, o tráfego pode passar pela internet.
     */
    public boolean redeLocal() {
        if (maquina.equals("localhost")) {
            return true;
        }
        Matcher ip = IPV4.matcher(maquina);
        if (!ip.matches()) {
            return false;
        }
        int a = Integer.parseInt(ip.group(1));
        int b = Integer.parseInt(ip.group(2));
        return a == 127 || a == 10 || (a == 172 && b >= 16 && b <= 31) || (a == 192 && b == 168) || (a == 169 && b == 254);
    }

    /** HTTP fora da rede local: senha e token iriam sem criptografia por redes de terceiros. */
    public boolean precisaDeAvisoDeHttp() {
        return !https && !redeLocal();
    }

    @Override
    public String toString() {
        return url();
    }

    private static boolean maquinaValida(String maquina) {
        Matcher ip = IPV4.matcher(maquina);
        if (ip.matches()) {
            for (int i = 1; i <= 4; i++) {
                if (Integer.parseInt(ip.group(i)) > 255) {
                    return false;
                }
            }
            return true;
        }
        if (maquina.isEmpty() || maquina.length() > 253 || maquina.matches("[\\d.]+")) {
            return false; // vazio, longo demais ou números que não formam um IPv4
        }
        for (String parte : maquina.split("\\.", -1)) {
            if (!PARTE_DO_NOME.matcher(parte).matches()) {
                return false;
            }
        }
        return true;
    }
}
