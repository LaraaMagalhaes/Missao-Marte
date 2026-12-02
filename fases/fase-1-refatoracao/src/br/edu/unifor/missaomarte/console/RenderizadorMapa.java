package br.edu.unifor.missaomarte.console;

import br.edu.unifor.missaomarte.application.Partida;
import br.edu.unifor.missaomarte.domain.ElementoMapa;
import br.edu.unifor.missaomarte.domain.Mapa;
import br.edu.unifor.missaomarte.domain.Missao;
import br.edu.unifor.missaomarte.domain.Nave;
import br.edu.unifor.missaomarte.domain.Passageiro;
import br.edu.unifor.missaomarte.domain.Posicao;
import br.edu.unifor.missaomarte.domain.TipoElemento;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Desenha o mapa e a linha de status. Apenas lê o estado da partida. */
public class RenderizadorMapa {

    private final Terminal terminal;

    public RenderizadorMapa(Terminal terminal) {
        this.terminal = Objects.requireNonNull(terminal, "terminal");
    }

    public void desenhar(Partida partida) {
        Missao missao = partida.missao();
        Mapa mapa = missao.mapa();
        Map<Posicao, TipoElemento> celulas = ocupacao(missao);

        terminal.escrever("");
        terminal.escrever("Mapa da Missão (Pontos: %d) - Piloto: %s", partida.pontuacao(), partida.piloto());

        StringBuilder eixoX = new StringBuilder("    ");
        StringBuilder borda = new StringBuilder("    ");
        for (int x = mapa.minimo(); x <= mapa.maximo(); x++) {
            eixoX.append(String.format(" %2d", x));
            borda.append(" __");
        }
        terminal.escrever(eixoX.toString());
        terminal.escrever(borda.toString());

        for (int y = mapa.minimo(); y <= mapa.maximo(); y++) {
            StringBuilder linha = new StringBuilder(String.format("%3d|", y));
            for (int x = mapa.minimo(); x <= mapa.maximo(); x++) {
                TipoElemento tipo = celulas.get(new Posicao(x, y));
                char simbolo = tipo == null ? SimbolosConsole.VAZIO : SimbolosConsole.de(tipo);
                linha.append(String.format(" %2c", simbolo));
            }
            terminal.escrever(linha.toString());
        }

        terminal.escrever(SimbolosConsole.legenda());
        terminal.escrever("Comandos: w/s/a/d (mover), c (embarcar), q (sair)");
        terminal.escrever("Passageiros na superfície marciana:");
        for (Passageiro passageiro : missao.passageirosNaSuperficie()) {
            Posicao posicao = passageiro.posicao();
            terminal.escrever(" - %s (%s) em (%d,%d)",
                    passageiro.nome(), passageiro.tipo().rotulo(), posicao.x(), posicao.y());
        }

        Nave nave = missao.nave();
        // Os três números de passageiros fecham com o total: restantes + a bordo + entregues.
        terminal.escrever("Nave em (%d,%d) | Pontos: %d | Vidas: %d | A bordo: %d/%d | Entregues: %d/%d | Restantes: %d",
                nave.posicao().x(), nave.posicao().y(), partida.pontuacao(), nave.vidas(),
                nave.quantidadeABordo(), nave.capacidade(),
                missao.passageirosEntregues().size(), missao.totalPassageiros(),
                missao.passageirosNaSuperficie().size());
    }

    // Pinta do menos para o mais prioritário, para que o último sobrescreva:
    // plataforma < inimigo < asteroide < passageiro < nave (mesma precedência da versão original).
    private static Map<Posicao, TipoElemento> ocupacao(Missao missao) {
        Map<Posicao, TipoElemento> celulas = new HashMap<>();
        pintar(celulas, List.of(missao.plataforma()));
        pintar(celulas, missao.inimigos());
        pintar(celulas, missao.asteroides());
        pintar(celulas, missao.passageirosNaSuperficie());
        pintar(celulas, List.of(missao.nave()));
        return celulas;
    }

    private static void pintar(Map<Posicao, TipoElemento> celulas, List<? extends ElementoMapa> elementos) {
        elementos.forEach(elemento -> celulas.put(elemento.posicao(), elemento.tipo()));
    }
}
