package br.edu.unifor.missaomarte.servidor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada do servidor. O Spring procura componentes a partir deste pacote, por isso
 * os pacotes por funcionalidade (usuario, auth, partida, ranking, erro, config) ficam abaixo dele.
 */
@SpringBootApplication
public class ServidorMissaoMarte {

    public static void main(String[] args) {
        SpringApplication.run(ServidorMissaoMarte.class, args);
    }
}
