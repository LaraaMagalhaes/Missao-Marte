package br.edu.unifor.missaomarte.servidor.saude;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Verificação de saúde (Fase 6): responde 200 se o servidor está no ar, sem token e sem tocar no
 * banco. Usada pelo "Testar conexão" do jogo e pelos provedores de nuvem, que chamam esta rota
 * para saber se o contêiner subiu.
 */
@RestController
@RequestMapping("/api/saude")
@Tag(name = "Saúde")
public class SaudeController {

    /** Corpo da resposta: só um indicador, nada sobre versões ou configuração interna. */
    public record Saude(String status) {
    }

    private static final Saude NO_AR = new Saude("ok");

    @GetMapping
    @SecurityRequirements
    @Operation(summary = "Diz se o servidor está no ar (público)")
    public Saude verificar() {
        return NO_AR;
    }
}
