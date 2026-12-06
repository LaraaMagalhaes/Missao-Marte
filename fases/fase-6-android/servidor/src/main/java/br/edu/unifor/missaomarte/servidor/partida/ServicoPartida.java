package br.edu.unifor.missaomarte.servidor.partida;

import br.edu.unifor.missaomarte.servidor.auth.UsuarioAutenticado;
import br.edu.unifor.missaomarte.servidor.usuario.UsuarioRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registro de partidas e histórico do jogador. */
@Service
public class ServicoPartida {

    private final PartidaRepository partidas;
    private final UsuarioRepository usuarios;
    private final Clock relogio;

    public ServicoPartida(PartidaRepository partidas, UsuarioRepository usuarios, Clock relogio) {
        this.partidas = partidas;
        this.usuarios = usuarios;
        this.relogio = relogio;
    }

    /** Grava a partida em nome de quem está autenticado, com a hora do servidor. */
    @Transactional
    public PartidaResposta registrar(UsuarioAutenticado dono, PartidaRequisicao pedido) {
        Partida partida = new Partida(
                usuarios.getReferenceById(dono.id()),
                pedido.dificuldade(),
                pedido.resultado(),
                pedido.pontuacao(),
                pedido.movimentos(),
                pedido.passageirosEntregues(),
                pedido.duracaoSegundos(),
                Instant.now(relogio));
        return PartidaResposta.de(partidas.save(partida));
    }

    /** Só as partidas do próprio jogador, da mais recente para a mais antiga. */
    @Transactional(readOnly = true)
    public List<PartidaResposta> historico(UsuarioAutenticado dono, int pagina, int tamanho) {
        return partidas.findByUsuarioIdOrderByRegistradaEmDescIdDesc(dono.id(), PageRequest.of(pagina, tamanho))
                .stream()
                .map(PartidaResposta::de)
                .toList();
    }
}
