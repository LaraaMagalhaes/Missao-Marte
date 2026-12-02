package br.edu.unifor.missaomarte.servidor.auth;

import br.edu.unifor.missaomarte.servidor.usuario.Usuario;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface TokenAcessoRepository extends JpaRepository<TokenAcesso, Long> {

    /** Busca o token pelo hash, já trazendo o dono (o interceptor precisa do id e do nome). */
    @Query("select t from TokenAcesso t join fetch t.usuario where t.hashToken = :hash")
    Optional<TokenAcesso> buscarPorHash(String hash);

    @Modifying
    @Query("delete from TokenAcesso t where t.hashToken = :hash")
    int apagarPorHash(String hash);

    /** Limpeza feita a cada login: tokens vencidos do mesmo jogador não servem para mais nada. */
    @Modifying
    @Query("delete from TokenAcesso t where t.usuario = :usuario and t.expiraEm <= :agora")
    int apagarVencidos(Usuario usuario, Instant agora);
}
