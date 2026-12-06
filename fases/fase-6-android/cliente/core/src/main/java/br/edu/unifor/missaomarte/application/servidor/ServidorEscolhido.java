package br.edu.unifor.missaomarte.application.servidor;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Qual servidor o jogo usa agora. Precedência: o endereço que o jogador salvou, depois o padrão
 * informado pelo lançador ({@code -Dmissaomarte.servidor} no desktop, {@code -PservidorPadrao}
 * no Android) e, por fim, {@code http://localhost:8080}.
 *
 * <p>As preferências são lidas na primeira vez em que o endereço é pedido, e não no construtor:
 * no libGDX elas só existem depois que o jogo começa. Só três textos são gravados (máquina,
 * porta e HTTPS): nunca senha nem token. Um valor salvo que não forma um endereço válido é
 * ignorado, como se não existisse.
 */
public final class ServidorEscolhido {

    public static final EnderecoServidor PADRAO_FIXO = EnderecoServidor.deUrl("http://localhost:8080");

    static final String CHAVE_MAQUINA = "servidor.maquina";
    static final String CHAVE_PORTA = "servidor.porta";
    static final String CHAVE_HTTPS = "servidor.https";
    /** Todas as chaves que esta classe grava. */
    static final List<String> CHAVES = List.of(CHAVE_MAQUINA, CHAVE_PORTA, CHAVE_HTTPS);

    private final Supplier<PreferenciasDeTexto> fonteDasPreferencias;
    private final EnderecoServidor padrao;
    private PreferenciasDeTexto preferencias;
    private EnderecoServidor atual;

    /**
     * @param preferencias chamado só no primeiro uso
     * @param padraoDoLancador vazio quando o lançador não informou nenhum
     */
    public ServidorEscolhido(Supplier<PreferenciasDeTexto> preferencias, Optional<EnderecoServidor> padraoDoLancador) {
        this.fonteDasPreferencias = Objects.requireNonNull(preferencias, "preferencias");
        this.padrao = padraoDoLancador.orElse(PADRAO_FIXO);
    }

    /** O endereço em uso: o salvo, se houver um válido; senão, o padrão. */
    public EnderecoServidor atual() {
        if (atual == null) {
            atual = lerSalvo().orElse(padrao);
        }
        return atual;
    }

    public EnderecoServidor padrao() {
        return padrao;
    }

    /** O jogador salvou um endereço próprio (que ainda está valendo). */
    public boolean personalizado() {
        return lerSalvo().isPresent();
    }

    public void salvar(EnderecoServidor endereco) {
        Objects.requireNonNull(endereco, "endereco");
        PreferenciasDeTexto destino = preferencias();
        destino.gravar(CHAVE_MAQUINA, endereco.maquina());
        destino.gravar(CHAVE_PORTA, String.valueOf(endereco.porta()));
        destino.gravar(CHAVE_HTTPS, String.valueOf(endereco.https()));
        atual = endereco;
    }

    /** Esquece o endereço salvo e volta ao padrão do lançador. */
    public void restaurarPadrao() {
        PreferenciasDeTexto destino = preferencias();
        CHAVES.forEach(destino::apagar);
        atual = padrao;
    }

    private Optional<EnderecoServidor> lerSalvo() {
        PreferenciasDeTexto fonte = preferencias();
        Optional<String> maquina = fonte.ler(CHAVE_MAQUINA);
        Optional<String> porta = fonte.ler(CHAVE_PORTA);
        Optional<String> https = fonte.ler(CHAVE_HTTPS);
        if (maquina.isEmpty() || porta.isEmpty() || https.isEmpty()) {
            return Optional.empty();
        }
        if (!https.get().equals("true") && !https.get().equals("false")) {
            return Optional.empty();
        }
        try {
            return Optional.of(new EnderecoServidor(maquina.get(), Integer.parseInt(porta.get()),
                    Boolean.parseBoolean(https.get())));
        } catch (IllegalArgumentException e) { // NumberFormatException também é IllegalArgumentException
            return Optional.empty();
        }
    }

    private PreferenciasDeTexto preferencias() {
        if (preferencias == null) {
            preferencias = Objects.requireNonNull(fonteDasPreferencias.get(), "preferencias");
        }
        return preferencias;
    }
}
