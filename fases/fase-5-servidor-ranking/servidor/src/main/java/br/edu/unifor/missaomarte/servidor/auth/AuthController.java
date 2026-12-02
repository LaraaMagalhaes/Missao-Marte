package br.edu.unifor.missaomarte.servidor.auth;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticação")
public class AuthController {

    private final ServicoAutenticacao servico;

    public AuthController(ServicoAutenticacao servico) {
        this.servico = servico;
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Entra na conta e recebe um token (200; 401 se nome ou senha não conferem)")
    public TokenResposta entrar(@Valid @RequestBody LoginRequisicao pedido) {
        return servico.entrar(pedido);
    }

    /** Protegida: o interceptor já confirmou que o token é válido antes de chegar aqui. */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Sai da conta: o token deixa de valer (204)")
    public void sair(@Parameter(hidden = true) @RequestHeader(HttpHeaders.AUTHORIZATION) String cabecalho) {
        servico.sair(InterceptadorDeToken.tokenDo(cabecalho));
    }
}
