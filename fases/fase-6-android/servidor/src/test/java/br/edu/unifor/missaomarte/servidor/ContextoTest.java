package br.edu.unifor.missaomarte.servidor;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/** O servidor sobe com a configuração de teste (banco em memória). */
@SpringBootTest
class ContextoTest {

    @Test
    void contextoSobe() {
        // falha se algum bean não puder ser criado
    }
}
