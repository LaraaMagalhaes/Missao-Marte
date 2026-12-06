package br.edu.unifor.missaomarte.servidor.partida;

import br.edu.unifor.missaomarte.servidor.auth.InterceptadorDeToken;
import br.edu.unifor.missaomarte.servidor.auth.UsuarioAutenticado;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Rotas protegidas: o {@link UsuarioAutenticado} chega pronto do interceptor. */
@RestController
@RequestMapping("/api/partidas")
@Tag(name = "Partidas")
public class PartidaController {

    private final ServicoPartida servico;

    public PartidaController(ServicoPartida servico) {
        this.servico = servico;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra uma partida do dono do token (201)")
    public PartidaResposta registrar(
            @Parameter(hidden = true) @RequestAttribute(InterceptadorDeToken.USUARIO) UsuarioAutenticado usuario,
            @Valid @RequestBody PartidaRequisicao pedido) {
        return servico.registrar(usuario, pedido);
    }

    @GetMapping("/minhas")
    @Operation(summary = "Histórico do dono do token, da mais recente para a mais antiga")
    public List<PartidaResposta> minhas(
            @Parameter(hidden = true) @RequestAttribute(InterceptadorDeToken.USUARIO) UsuarioAutenticado usuario,
            @RequestParam(defaultValue = "0") @Min(0) int pagina,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int tamanho) {
        return servico.historico(usuario, pagina, tamanho);
    }
}
