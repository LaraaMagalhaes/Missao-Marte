package br.edu.unifor.missaomarte.servidor.usuario;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Rota pública de cadastro. Só traduz HTTP para o serviço. */
@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuários")
public class UsuarioController {

    private final ServicoUsuario servico;

    public UsuarioController(ServicoUsuario servico) {
        this.servico = servico;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirements
    @Operation(summary = "Cria uma conta (201; 400 se inválido; 409 se o nome já existe)")
    public UsuarioResposta cadastrar(@Valid @RequestBody CadastroRequisicao pedido) {
        return servico.cadastrar(pedido);
    }
}
