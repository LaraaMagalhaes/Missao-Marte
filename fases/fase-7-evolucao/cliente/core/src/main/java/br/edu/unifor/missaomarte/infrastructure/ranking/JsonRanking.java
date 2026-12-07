package br.edu.unifor.missaomarte.infrastructure.ranking;

import br.edu.unifor.missaomarte.application.ranking.RegistroRanking;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Converte o ranking de/para JSON sem bibliotecas externas.
 *
 * <p>Mantém as chaves da versão original ({@code name}, {@code score}, {@code dificuldade},
 * {@code passageirosColetados}, {@code dataHora}, {@code tempoJogo}), então um
 * {@code ranking.json} gravado pela Fase 0 continua legível. Registros sem nome, sem
 * pontuação ou com data inválida são ignorados.
 */
final class JsonRanking {

    static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private JsonRanking() {
    }

    static String escrever(List<RegistroRanking> registros) {
        if (registros.isEmpty()) {
            return "[]" + System.lineSeparator();
        }
        StringBuilder json = new StringBuilder("[").append(System.lineSeparator());
        for (int i = 0; i < registros.size(); i++) {
            RegistroRanking registro = registros.get(i);
            json.append("  {")
                    .append("\"name\":").append(texto(registro.piloto())).append(',')
                    .append("\"score\":").append(registro.pontuacao()).append(',')
                    .append("\"dificuldade\":").append(texto(registro.dificuldade().name())).append(',')
                    .append("\"passageirosColetados\":").append(registro.passageirosResgatados()).append(',')
                    .append("\"dataHora\":").append(texto(FORMATO_DATA.format(registro.dataHora()))).append(',')
                    .append("\"tempoJogo\":").append(registro.duracaoSegundos())
                    .append('}')
                    .append(i < registros.size() - 1 ? "," : "")
                    .append(System.lineSeparator());
        }
        return json.append(']').append(System.lineSeparator()).toString();
    }

    static List<RegistroRanking> ler(String conteudo) {
        if (conteudo.isBlank()) {
            return List.of();
        }
        Object raiz = new Leitor(conteudo).lerDocumento();
        if (!(raiz instanceof List<?> itens)) {
            throw new IllegalArgumentException("O ranking deve ser uma lista JSON.");
        }
        List<RegistroRanking> registros = new ArrayList<>();
        for (Object item : itens) {
            if (item instanceof Map<?, ?> objeto) {
                converter(objeto, registros);
            }
        }
        return registros;
    }

    private static void converter(Map<?, ?> objeto, List<RegistroRanking> destino) {
        if (!(objeto.get("name") instanceof String nome) || nome.isBlank()
                || !(objeto.get("score") instanceof Number pontuacao)) {
            return;
        }
        LocalDateTime dataHora;
        try {
            dataHora = LocalDateTime.parse(String.valueOf(objeto.get("dataHora")), FORMATO_DATA);
        } catch (DateTimeParseException e) {
            return;
        }
        Object dificuldade = objeto.get("dificuldade");
        destino.add(new RegistroRanking(
                nome,
                pontuacao.intValue(),
                Dificuldade.deTexto(dificuldade instanceof String s ? s : null),
                numero(objeto.get("passageirosColetados")).intValue(),
                dataHora,
                numero(objeto.get("tempoJogo")).longValue()));
    }

    private static Number numero(Object valor) {
        return valor instanceof Number n ? n : 0;
    }

    private static String texto(String valor) {
        StringBuilder saida = new StringBuilder("\"");
        for (char c : valor.toCharArray()) {
            switch (c) {
                case '"' -> saida.append("\\\"");
                case '\\' -> saida.append("\\\\");
                case '\n' -> saida.append("\\n");
                case '\r' -> saida.append("\\r");
                case '\t' -> saida.append("\\t");
                default -> {
                    if (c < 0x20) {
                        saida.append(String.format("\\u%04x", (int) c));
                    } else {
                        saida.append(c);
                    }
                }
            }
        }
        return saida.append('"').toString();
    }

    /** Leitor JSON mínimo: objetos, listas, textos, números, booleanos e null. */
    private static final class Leitor {

        private final String json;
        private int pos;

        Leitor(String json) {
            this.json = json;
        }

        Object lerDocumento() {
            Object valor = lerValor();
            pularEspacos();
            if (pos != json.length()) {
                throw erro("conteúdo inesperado após o fim do JSON");
            }
            return valor;
        }

        private Object lerValor() {
            pularEspacos();
            if (pos >= json.length()) {
                throw erro("fim inesperado");
            }
            char c = json.charAt(pos);
            return switch (c) {
                case '{' -> lerObjeto();
                case '[' -> lerLista();
                case '"' -> lerTexto();
                case 't' -> lerLiteral("true", Boolean.TRUE);
                case 'f' -> lerLiteral("false", Boolean.FALSE);
                case 'n' -> lerLiteral("null", null);
                default -> lerNumero();
            };
        }

        private Map<String, Object> lerObjeto() {
            Map<String, Object> objeto = new LinkedHashMap<>();
            pos++;
            pularEspacos();
            if (consumir('}')) {
                return objeto;
            }
            do {
                pularEspacos();
                if (pos >= json.length() || json.charAt(pos) != '"') {
                    throw erro("esperava o nome de um campo");
                }
                String chave = lerTexto();
                pularEspacos();
                exigir(':');
                objeto.put(chave, lerValor());
                pularEspacos();
            } while (consumir(','));
            exigir('}');
            return objeto;
        }

        private List<Object> lerLista() {
            List<Object> lista = new ArrayList<>();
            pos++;
            pularEspacos();
            if (consumir(']')) {
                return lista;
            }
            do {
                lista.add(lerValor());
                pularEspacos();
            } while (consumir(','));
            exigir(']');
            return lista;
        }

        private String lerTexto() {
            StringBuilder texto = new StringBuilder();
            pos++;
            while (pos < json.length()) {
                char c = json.charAt(pos++);
                if (c == '"') {
                    return texto.toString();
                }
                if (c != '\\') {
                    texto.append(c);
                    continue;
                }
                if (pos >= json.length()) {
                    break;
                }
                char escape = json.charAt(pos++);
                switch (escape) {
                    case '"', '\\', '/' -> texto.append(escape);
                    case 'b' -> texto.append('\b');
                    case 'f' -> texto.append('\f');
                    case 'n' -> texto.append('\n');
                    case 'r' -> texto.append('\r');
                    case 't' -> texto.append('\t');
                    case 'u' -> {
                        if (pos + 4 > json.length()) {
                            throw erro("escape unicode incompleto");
                        }
                        try {
                            texto.append((char) Integer.parseInt(json.substring(pos, pos + 4), 16));
                        } catch (NumberFormatException e) {
                            throw erro("escape unicode inválido");
                        }
                        pos += 4;
                    }
                    default -> throw erro("escape inválido \\" + escape);
                }
            }
            throw erro("texto sem aspas de fechamento");
        }

        private Number lerNumero() {
            int inicio = pos;
            while (pos < json.length() && "+-0123456789.eE".indexOf(json.charAt(pos)) >= 0) {
                pos++;
            }
            String numero = json.substring(inicio, pos);
            if (numero.isEmpty()) {
                throw erro("valor inesperado '" + json.charAt(pos) + "'");
            }
            try {
                if (numero.contains(".") || numero.contains("e") || numero.contains("E")) {
                    return Double.parseDouble(numero);
                }
                return Long.parseLong(numero);
            } catch (NumberFormatException e) {
                throw erro("número inválido " + numero);
            }
        }

        private Object lerLiteral(String literal, Object valor) {
            if (!json.startsWith(literal, pos)) {
                throw erro("valor inesperado");
            }
            pos += literal.length();
            return valor;
        }

        private void pularEspacos() {
            while (pos < json.length() && Character.isWhitespace(json.charAt(pos))) {
                pos++;
            }
        }

        private boolean consumir(char esperado) {
            if (pos < json.length() && json.charAt(pos) == esperado) {
                pos++;
                return true;
            }
            return false;
        }

        private void exigir(char esperado) {
            if (!consumir(esperado)) {
                throw erro("esperava '" + esperado + "'");
            }
        }

        private IllegalArgumentException erro(String detalhe) {
            return new IllegalArgumentException("JSON inválido na posição " + pos + ": " + detalhe);
        }
    }
}
