package br.edu.unifor.missaomarte.servidor.erro;

import br.edu.unifor.missaomarte.servidor.usuario.NomeEmUsoException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Todas as respostas de erro no formato ProblemDetail (RFC 9457): {@code status}, {@code title},
 * {@code detail} e, na validação, a lista {@code erros} com campo e mensagem.
 *
 * <p>A classe-base já responde em ProblemDetail os erros do próprio Spring MVC (rota inexistente,
 * método não permitido...). Aqui entram as exceções do projeto e as mensagens em português.
 * Nenhuma resposta mostra pilha, SQL ou o corpo recebido.
 */
@RestControllerAdvice
public class TratadorDeErros extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(TratadorDeErros.class);

    /** Um campo com problema. */
    public record ErroDeCampo(String campo, String mensagem) {
    }

    @ExceptionHandler(NomeEmUsoException.class)
    ProblemDetail nomeEmUso(NomeEmUsoException e) {
        return problema(HttpStatus.CONFLICT, "Nome em uso", e.getMessage());
    }

    @ExceptionHandler(ErroDeAutenticacao.class)
    ProblemDetail naoAutenticado(ErroDeAutenticacao e) {
        return problema(HttpStatus.UNAUTHORIZED, "Não autorizado", e.getMessage());
    }

    /** Erro inesperado: registra a causa no log do servidor e responde uma frase genérica. */
    @ExceptionHandler(Exception.class)
    ProblemDetail inesperado(Exception e) {
        LOG.error("Erro inesperado ao atender a requisição", e);
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno", "Erro interno no servidor. Tente novamente.");
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
            HttpHeaders cabecalhos, HttpStatusCode status, WebRequest requisicao) {
        List<ErroDeCampo> erros = e.getBindingResult().getFieldErrors().stream()
                .map(erro -> new ErroDeCampo(erro.getField(), erro.getDefaultMessage()))
                .sorted(Comparator.comparing(ErroDeCampo::campo).thenComparing(ErroDeCampo::mensagem))
                .toList();
        return ResponseEntity.badRequest().body(invalido(erros));
    }

    /** Parâmetros de URL fora da faixa (ex.: ?tamanho=500). */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException e,
            HttpHeaders cabecalhos, HttpStatusCode status, WebRequest requisicao) {
        List<ErroDeCampo> erros = e.getParameterValidationResults().stream()
                .flatMap(resultado -> resultado.getResolvableErrors().stream()
                        .map(erro -> new ErroDeCampo(resultado.getMethodParameter().getParameterName(),
                                erro.getDefaultMessage())))
                .toList();
        return ResponseEntity.badRequest().body(invalido(erros));
    }

    /** JSON malformado, tipo errado ou valor fora do enum (ex.: "dificuldade": "IMPOSSIVEL"). */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException e,
            HttpHeaders cabecalhos, HttpStatusCode status, WebRequest requisicao) {
        return ResponseEntity.badRequest().body(problema(HttpStatus.BAD_REQUEST, "Dados inválidos",
                "O corpo da requisição não é um JSON válido ou tem valores de tipo errado."));
    }

    private static ProblemDetail invalido(List<ErroDeCampo> erros) {
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Dados inválidos", "Um ou mais campos são inválidos.");
        problema.setProperties(Map.of("erros", erros));
        return problema;
    }

    private static ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setTitle(titulo);
        return problema;
    }
}
