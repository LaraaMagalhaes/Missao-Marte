package br.edu.unifor.missaomarte.servidor.usuario;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** O Spring Data gera a implementação a partir dos nomes dos métodos. */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNomeNormalizado(String nomeNormalizado);

    boolean existsByNomeNormalizado(String nomeNormalizado);
}
