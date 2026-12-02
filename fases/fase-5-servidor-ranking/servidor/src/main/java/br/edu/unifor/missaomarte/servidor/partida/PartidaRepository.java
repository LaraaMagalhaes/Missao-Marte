package br.edu.unifor.missaomarte.servidor.partida;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartidaRepository extends JpaRepository<Partida, Long> {

    /** Partidas de um jogador, da mais recente para a mais antiga (id desempata o mesmo instante). */
    List<Partida> findByUsuarioIdOrderByRegistradaEmDescIdDesc(Long usuarioId, Pageable pagina);
}
