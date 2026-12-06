package br.edu.unifor.missaomarte.tools;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Confere se o APK chama algum método do Java que não existe no Android mínimo ({@code minSdk}).
 *
 * <p>O compilador do Android (D8) converte recursos da <b>linguagem</b> (lambdas, records,
 * switch) e reescreve alguns métodos simples (como {@code List.of} e {@code String.isBlank}),
 * mas não cria <b>APIs</b> que o aparelho não tem. Por isso a conferência é feita no código já
 * compilado: o {@code dexdump} do SDK lista cada chamada que ficou no APK, e cada uma é procurada
 * no {@code api-versions.xml} da plataforma, que diz em que versão do Android o método apareceu.
 *
 * <p>Uso: {@code VerificadorDeApiAndroid <sdk> <apk> <minSdk> <compileSdk>}. Termina com código 1
 * se encontrar alguma chamada acima do mínimo ou inexistente no Android.
 */
public final class VerificadorDeApiAndroid {

    private static final Pattern CHAMADA =
            Pattern.compile("L((?:java|javax)/[A-Za-z0-9/$]+);\\.([A-Za-z0-9_<>$]+):(\\([^)]*\\)\\S*)");

    /**
     * O api-versions.xml não lista métodos herdados de classes internas do Android: os de
     * {@code StringBuilder} e {@code StringBuffer} (como {@code setLength}) vêm de
     * {@code AbstractStringBuilder}, que não é pública, e existem desde a API 1.
     */
    private static final Set<String> HERANCA_OCULTA = Set.of("java/lang/StringBuilder", "java/lang/StringBuffer");

    private final Map<String, Element> classes = new HashMap<>();

    VerificadorDeApiAndroid(Document apiVersions) {
        NodeList lista = apiVersions.getElementsByTagName("class");
        for (int i = 0; i < lista.getLength(); i++) {
            Element classe = (Element) lista.item(i);
            classes.put(classe.getAttribute("name"), classe);
        }
    }

    public static void main(String[] args) throws Exception {
        Path sdk = Path.of(args[0]);
        Path apk = Path.of(args[1]);
        int minSdk = Integer.parseInt(args[2]);
        String compileSdk = args[3];

        Path xml = sdk.resolve("platforms/android-" + compileSdk + "/data/api-versions.xml");
        Document documento = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.toFile());
        VerificadorDeApiAndroid verificador = new VerificadorDeApiAndroid(documento);

        Map<String, Set<String>> problemas = new TreeMap<>();
        int chamadas = 0;
        for (String linha : desmontar(sdk, apk)) {
            chamadas += verificador.verificarLinha(linha, minSdk, problemas);
        }

        System.out.println("Chamadas ao Java conferidas no APK: " + chamadas + " (mínimo: API " + minSdk + ")");
        problemas.forEach((metodo, quem) -> System.out.println("  " + metodo + "  <- " + quem));
        if (!problemas.isEmpty()) {
            System.out.println(problemas.size() + " método(s) não disponíveis na API " + minSdk + ".");
            System.exit(1);
        }
        System.out.println("Nenhum método acima da API " + minSdk + " ou inexistente no Android.");
    }

    /** Classe atual de cada trecho do dexdump, para dizer quem faz a chamada. */
    private String classeAtual = "?";

    int verificarLinha(String linha, int minSdk, Map<String, Set<String>> problemas) {
        if (linha.contains("Class descriptor")) {
            classeAtual = linha.substring(linha.indexOf('\'') + 1, linha.lastIndexOf('\''));
            return 0;
        }
        if (!linha.contains("invoke-")) {
            return 0;
        }
        Matcher chamada = CHAMADA.matcher(linha);
        if (!chamada.find()) {
            return 0;
        }
        String classe = chamada.group(1);
        String metodo = chamada.group(2) + chamada.group(3);
        int desde = apiDoMetodo(classe, metodo);
        if (desde > minSdk || desde == INEXISTENTE) {
            String rotulo = (desde == INEXISTENTE ? "não existe no Android" : "API " + desde) + "  "
                    + classe.replace('/', '.') + "." + chamada.group(2);
            problemas.computeIfAbsent(rotulo, chave -> new TreeSet<>()).add(classeAtual);
        }
        return 1;
    }

    /** O método não aparece na classe nem nos pais, embora a classe exista no Android. */
    static final int INEXISTENTE = -1;
    /** A classe não está na base (não é do Android): não dá para afirmar nada. */
    static final int DESCONHECIDO = 0;

    /** Versão do Android em que o método apareceu, procurando também nas superclasses e interfaces. */
    int apiDoMetodo(String classe, String metodo) {
        if (!classes.containsKey(classe)) {
            return DESCONHECIDO;
        }
        int desde = procurar(classe, metodo, new HashSet<>());
        if (desde == INEXISTENTE && HERANCA_OCULTA.contains(classe)) {
            return 1;
        }
        return desde;
    }

    private int procurar(String nomeDaClasse, String metodo, Set<String> vistas) {
        Element classe = classes.get(nomeDaClasse);
        if (classe == null || !vistas.add(nomeDaClasse)) {
            return INEXISTENTE;
        }
        int desdeDaClasse = classe.hasAttribute("since") ? Integer.parseInt(classe.getAttribute("since")) : 1;
        NodeList metodos = classe.getElementsByTagName("method");
        for (int i = 0; i < metodos.getLength(); i++) {
            Element candidato = (Element) metodos.item(i);
            if (candidato.getAttribute("name").equals(metodo)) {
                return candidato.hasAttribute("since") ? Integer.parseInt(candidato.getAttribute("since")) : desdeDaClasse;
            }
        }
        for (String relacao : new String[] {"extends", "implements"}) {
            NodeList pais = classe.getElementsByTagName(relacao);
            for (int i = 0; i < pais.getLength(); i++) {
                int desde = procurar(((Element) pais.item(i)).getAttribute("name"), metodo, vistas);
                if (desde != INEXISTENTE) {
                    return desde;
                }
            }
        }
        return INEXISTENTE;
    }

    /** Extrai cada classes*.dex do APK e devolve as linhas do dexdump de todos. */
    private static List<String> desmontar(Path sdk, Path apk) throws IOException, InterruptedException {
        Path dexdump = encontrarDexdump(sdk);
        Path pasta = Files.createTempDirectory("dex-verificacao");
        List<String> linhas = new ArrayList<>();
        try (ZipFile arquivo = new ZipFile(apk.toFile())) {
            Enumeration<? extends ZipEntry> entradas = arquivo.entries();
            while (entradas.hasMoreElements()) {
                ZipEntry entrada = entradas.nextElement();
                if (!entrada.getName().matches("classes\\d*\\.dex")) {
                    continue;
                }
                Path dex = pasta.resolve(entrada.getName());
                try (InputStream conteudo = arquivo.getInputStream(entrada)) {
                    Files.copy(conteudo, dex, StandardCopyOption.REPLACE_EXISTING);
                }
                Process processo = new ProcessBuilder(dexdump.toString(), "-d", dex.toString())
                        .redirectErrorStream(true)
                        .start();
                try (BufferedReader saida = new BufferedReader(
                        new InputStreamReader(processo.getInputStream(), StandardCharsets.ISO_8859_1))) {
                    saida.lines().forEach(linhas::add);
                }
                processo.waitFor();
            }
        }
        return linhas;
    }

    /** O dexdump vem com o build-tools; usa a versão mais nova instalada. */
    private static Path encontrarDexdump(Path sdk) throws IOException {
        String nome = System.getProperty("os.name").toLowerCase().contains("win") ? "dexdump.exe" : "dexdump";
        try (var versoes = Files.list(sdk.resolve("build-tools"))) {
            return versoes.sorted((a, b) -> b.getFileName().toString().compareTo(a.getFileName().toString()))
                    .map(versao -> versao.resolve(nome))
                    .filter(Files::isRegularFile)
                    .findFirst()
                    .orElseThrow(() -> new IOException("dexdump não encontrado em " + sdk.resolve("build-tools")));
        }
    }
}
