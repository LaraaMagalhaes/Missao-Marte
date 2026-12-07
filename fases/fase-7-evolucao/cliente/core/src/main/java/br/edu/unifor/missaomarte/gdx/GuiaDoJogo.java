package br.edu.unifor.missaomarte.gdx;

import br.edu.unifor.missaomarte.application.MissaoFactory;
import br.edu.unifor.missaomarte.application.Partida;
import br.edu.unifor.missaomarte.application.ranking.ServicoRanking;
import br.edu.unifor.missaomarte.domain.Astronauta;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import br.edu.unifor.missaomarte.domain.Engenheiro;
import br.edu.unifor.missaomarte.domain.Nave;
import br.edu.unifor.missaomarte.domain.Passageiro;
import br.edu.unifor.missaomarte.domain.Posicao;
import br.edu.unifor.missaomarte.domain.Professor;
import br.edu.unifor.missaomarte.domain.TipoElemento;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Conteúdo da tela "Como jogar", montado a partir das próprias regras.
 *
 * <p>Nenhum número está escrito à mão: pontos iniciais, quantidades e capacidade vêm de
 * {@link Dificuldade}; a penalidade de colisão, de {@link Partida}; os pontos de cada passageiro,
 * da própria classe; as teclas, do {@link MapeadorTeclas}. Se uma regra mudar, o texto muda junto.
 *
 * <p>Limite: o valor de cada tipo de passageiro só existe em uma instância
 * ({@link Passageiro#pontuacao()} não é estático), então o guia cria um passageiro de cada tipo
 * apenas para ler o valor.
 */
public final class GuiaDoJogo {

    /** Um bloco da tela: título e linhas de texto. */
    public record Secao(String titulo, List<String> linhas) {

        public Secao {
            linhas = List.copyOf(linhas);
        }

        public String texto() {
            return String.join("\n", linhas);
        }
    }

    private final MapeadorTeclas teclas;

    public GuiaDoJogo(MapeadorTeclas teclas) {
        this.teclas = teclas;
    }

    public Secao objetivo() {
        return new Secao("Objetivo", List.of(
                "Resgate todos os passageiros e entregue-os na plataforma L, em (0,0).",
                "Ao chegar à plataforma, quem está a bordo desembarca sozinho e libera espaço na nave.",
                "Você vence quando todos forem entregues."));
    }

    public Secao pontuacao() {
        String passageiros = exemplosDePassageiros().stream()
                .map(p -> p.tipo().rotulo() + " +" + p.pontuacao())
                .collect(Collectors.joining(", "));
        return new Secao("Pontuação", List.of(
                "Embarcar (C): " + passageiros + ".",
                "Cada movimento: -1 ponto, mesmo contra a borda.",
                "Colisão com asteroide ou inimigo: -1 vida e -" + Partida.PENALIDADE_COLISAO + " pontos.",
                "Sem pontos ou sem vidas (" + Nave.VIDAS_INICIAIS + " no início): missão perdida."));
    }

    public Secao dificuldades() {
        List<String> linhas = new ArrayList<>();
        for (Dificuldade dificuldade : Dificuldade.values()) {
            linhas.add(String.format("%s: %d pontos, %d passageiros, nave para %d, %d asteroide(s), %d inimigo(s).",
                    dificuldade.rotulo(), dificuldade.pontuacaoInicial(), dificuldade.quantidadePassageiros(),
                    dificuldade.capacidadeNave(), dificuldade.quantidadeAsteroides(), dificuldade.quantidadeInimigos()));
        }
        // Fase 7: o patrulheiro do Difícil (alaranjado na partida).
        linhas.add("No Difícil, " + MissaoFactory.PATRULHEIROS_NO_DIFICIL
                + " inimigo é patrulheiro (alaranjado): só anda na horizontal.");
        return new Secao("Dificuldades", linhas);
    }

    public Secao simbolos() {
        String legenda = Arrays.stream(TipoElemento.values())
                .map(tipo -> AparenciaElemento.simbolo(tipo) + " " + tipo.rotulo())
                .collect(Collectors.joining("   "));
        return new Secao("Símbolos", List.of(legenda));
    }

    public Secao controles() {
        return new Secao("Controles", List.of(
                teclas.ajuda().replace("   ", "\n"),
                "Tecla sem função não gasta turno."));
    }

    public Secao ranking() {
        return new Secao("Ranking", List.of(
                "Só vitórias entram no Top " + ServicoRanking.LIMITE + " local.",
                "Com o ranking cheio, é preciso superar o último colocado."));
    }

    private static List<Passageiro> exemplosDePassageiros() {
        return List.of(
                new Professor("exemplo", Posicao.ORIGEM),
                new Engenheiro("exemplo", Posicao.ORIGEM),
                new Astronauta("exemplo", Posicao.ORIGEM));
    }
}
