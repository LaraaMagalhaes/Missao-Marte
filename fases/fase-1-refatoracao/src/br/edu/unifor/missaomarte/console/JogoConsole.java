package br.edu.unifor.missaomarte.console;

import br.edu.unifor.missaomarte.application.Comando;
import br.edu.unifor.missaomarte.application.EstadoPartida;
import br.edu.unifor.missaomarte.application.MissaoFactory;
import br.edu.unifor.missaomarte.application.Partida;
import br.edu.unifor.missaomarte.application.ResultadoTurno;
import br.edu.unifor.missaomarte.application.ResumoPartida;
import br.edu.unifor.missaomarte.application.ranking.RankingIndisponivelException;
import br.edu.unifor.missaomarte.application.ranking.RegistroRanking;
import br.edu.unifor.missaomarte.application.ranking.ServicoRanking;
import br.edu.unifor.missaomarte.domain.Dificuldade;
import br.edu.unifor.missaomarte.domain.Mapa;
import java.time.Clock;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Interface de texto: menu, leitura das escolhas e exibição dos resultados.
 * As regras ficam em {@link Partida} e {@link ServicoRanking}; aqui só há tradução de entrada e saída.
 */
public class JogoConsole {

    private static final String SEPARADOR = "================================================================";
    private static final String PILOTO_PADRAO = "Piloto Anônimo";
    private static final int TAMANHO_PADRAO = 5;
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Terminal terminal;
    private final MissaoFactory fabrica;
    private final ServicoRanking ranking;
    private final Clock relogio;
    private final InterpretadorComandos interpretador = new InterpretadorComandos();
    private final NarradorEventos narrador = new NarradorEventos();
    private final RenderizadorMapa renderizador;

    public JogoConsole(Terminal terminal, MissaoFactory fabrica, ServicoRanking ranking, Clock relogio) {
        this.terminal = Objects.requireNonNull(terminal, "terminal");
        this.fabrica = Objects.requireNonNull(fabrica, "fabrica");
        this.ranking = Objects.requireNonNull(ranking, "ranking");
        this.relogio = Objects.requireNonNull(relogio, "relogio");
        this.renderizador = new RenderizadorMapa(terminal);
    }

    public void executar() {
        exibirBoasVindas();
        while (true) {
            exibirMenu();
            Optional<String> opcao = terminal.ler("Escolha uma opção: ");
            if (opcao.isEmpty()) {
                terminal.escrever("\nEntrada encerrada. Obrigado por jogar!");
                return;
            }
            switch (opcao.get()) {
                case "1" -> jogarPartida();
                case "2" -> exibirRanking();
                case "3" -> resetarRanking();
                case "4" -> {
                    terminal.escrever("\nObrigado por jogar a Missão Marte Unifor!");
                    return;
                }
                default -> terminal.escrever("Opção inválida. Tente novamente.");
            }
        }
    }

    private void exibirBoasVindas() {
        terminal.escrever(SEPARADOR);
        terminal.escrever("             MISSÃO MARTE UNIFOR - VERSÃO 10.0                  ");
        terminal.escrever(SEPARADOR);
        terminal.escrever("  Pilote sua nave, salve os passageiros e desvie dos perigos!   ");
        terminal.escrever(SEPARADOR);
    }

    private void exibirMenu() {
        terminal.escrever("\n--- MENU PRINCIPAL ---");
        terminal.escrever("1. Iniciar Nova Missão");
        terminal.escrever("2. Visualizar Ranking Top 5");
        terminal.escrever("3. Resetar Histórico de Ranking");
        terminal.escrever("4. Sair do Jogo");
        terminal.escrever("----------------------");
    }

    private void jogarPartida() {
        String piloto = terminal.ler("\nDigite o nome do piloto: ")
                .filter(nome -> !nome.isEmpty())
                .orElse(PILOTO_PADRAO);
        Dificuldade dificuldade = Dificuldade.deTexto(
                terminal.ler("Escolha a Dificuldade (facil/medio/dificil): ").orElse("medio"));
        Mapa mapa = lerMapa(dificuldade);

        terminal.escrever("\nIniciando missão na dificuldade " + dificuldade + "...");
        if (terminal.ler("Pressione Enter para decolar!" + System.lineSeparator()).isEmpty()) {
            terminal.escrever("Entrada encerrada. Missão não iniciada.");
            return;
        }

        Partida partida = new Partida(piloto, dificuldade, fabrica.criar(dificuldade, mapa), relogio);
        while (!partida.estado().encerrada()) {
            renderizador.desenhar(partida);
            Optional<String> linha = terminal.ler("Comando (w/s/a/d/c/q): ");
            if (linha.isEmpty()) {
                partida.executar(Comando.ABORTAR);
                terminal.escrever("Entrada encerrada. Missão abortada.");
                return;
            }
            if (linha.get().isEmpty()) {
                continue;
            }
            Optional<Comando> comando = interpretador.interpretar(linha.get());
            if (comando.isEmpty()) {
                terminal.escrever("Comando inválido.");
                continue;
            }
            ResultadoTurno resultado = partida.executar(comando.get());
            resultado.eventos().forEach(evento -> terminal.escrever(narrador.mensagem(evento)));
        }

        if (partida.estado() == EstadoPartida.VITORIA) {
            concluirVitoria(partida.resumo());
        }
    }

    private Mapa lerMapa(Dificuldade dificuldade) {
        String texto = terminal.ler("Tamanho do mapa (ex: 5 para mapa de -5 a +5): ")
                .orElse(String.valueOf(TAMANHO_PADRAO));
        int raio;
        try {
            raio = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            terminal.escrever("Entrada inválida, usando tamanho padrão (" + TAMANHO_PADRAO + ").");
            raio = TAMANHO_PADRAO;
        }
        if (raio <= 0) {
            raio = TAMANHO_PADRAO;
        }
        if (raio > Mapa.RAIO_MAXIMO) {
            terminal.escrever("Tamanho máximo é " + Mapa.RAIO_MAXIMO + "; usando " + Mapa.RAIO_MAXIMO + ".");
            raio = Mapa.RAIO_MAXIMO;
        }
        int minimo = MissaoFactory.raioMinimo(dificuldade);
        if (raio < minimo) {
            terminal.escrever("Mapa pequeno demais para a dificuldade " + dificuldade
                    + "; usando tamanho " + minimo + ".");
            raio = minimo;
        }
        return new Mapa(raio);
    }

    private void concluirVitoria(ResumoPartida resumo) {
        Optional<RegistroRanking> recorde = recordeAtual();
        terminal.escrever("Estatísticas da Partida:");
        terminal.escrever(" - Pontuação Final: %d pontos", resumo.pontuacao());
        terminal.escrever(" - Movimentos Efetuados: %d", resumo.movimentos());
        terminal.escrever(" - Tempo de Jogo: %d segundos", resumo.duracaoSegundos());
        terminal.escrever(" - Passageiros Resgatados: %d", resumo.passageirosResgatados());
        recorde.ifPresent(melhor -> {
            if (resumo.pontuacao() > melhor.pontuacao()) {
                terminal.escrever("🏆 Novo recorde absoluto do sistema!");
            } else {
                terminal.escrever(" - Recorde atual a ser batido: %d pontos (Piloto: %s)",
                        melhor.pontuacao(), melhor.piloto());
            }
        });
        terminal.escrever(SEPARADOR);

        try {
            if (ranking.registrar(resumo)) {
                terminal.escrever("Parabéns! Você entrou para o Top 5 de pilotos!");
            }
        } catch (RankingIndisponivelException e) {
            terminal.escrever("Não foi possível salvar o ranking: " + e.getMessage());
        }
    }

    private Optional<RegistroRanking> recordeAtual() {
        try {
            return ranking.recorde().filter(melhor -> melhor.pontuacao() > 0);
        } catch (RankingIndisponivelException e) {
            return Optional.empty();
        }
    }

    private void exibirRanking() {
        List<RegistroRanking> registros;
        try {
            registros = ranking.listar();
        } catch (RankingIndisponivelException e) {
            terminal.escrever("Não foi possível ler o ranking: " + e.getMessage());
            registros = List.of();
        }

        terminal.escrever("\n====== RANKING TOP 5 PILOTOS ======");
        if (registros.isEmpty()) {
            terminal.escrever(" - Nenhum registro encontrado. Seja o primeiro a jogar!");
        }
        for (int i = 0; i < registros.size(); i++) {
            RegistroRanking registro = registros.get(i);
            terminal.escrever("%d. %s - %d pts | Dificuldade: %s | Coletados: %d | Tempo: %ds | %s",
                    i + 1, registro.piloto(), registro.pontuacao(), registro.dificuldade(),
                    registro.passageirosResgatados(), registro.duracaoSegundos(),
                    FORMATO_DATA.format(registro.dataHora()));
        }
        terminal.escrever("===================================");
    }

    private void resetarRanking() {
        String resposta = terminal.ler("Você realmente deseja limpar o histórico de ranking? (s/n): ")
                .orElse("n")
                .toLowerCase();
        if (!resposta.equals("s") && !resposta.equals("sim")) {
            terminal.escrever("Operação cancelada.");
            return;
        }
        try {
            ranking.limpar();
            terminal.escrever("Ranking resetado com sucesso!");
        } catch (RankingIndisponivelException e) {
            terminal.escrever("Erro ao resetar ranking: " + e.getMessage());
        }
    }
}
