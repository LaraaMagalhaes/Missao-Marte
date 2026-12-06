package br.edu.unifor.missaomarte.servidor.config;

import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Objetos compartilhados pelos serviços: o codificador de senhas e o relógio. */
@Configuration
public class ConfiguracaoBase {

    /**
     * BCrypt: gera um sal aleatório para cada senha e guarda sal e custo dentro do próprio hash.
     * Cada unidade de custo dobra o trabalho, o que encarece a força bruta.
     */
    @Bean
    PasswordEncoder codificadorDeSenha(@Value("${missaomarte.bcrypt.custo:10}") int custo) {
        return new BCryptPasswordEncoder(custo);
    }

    /** Relógio injetado: os serviços não chamam Instant.now() direto, e os testes podem fixar a hora. */
    @Bean
    Clock relogio() {
        return Clock.systemUTC();
    }
}
