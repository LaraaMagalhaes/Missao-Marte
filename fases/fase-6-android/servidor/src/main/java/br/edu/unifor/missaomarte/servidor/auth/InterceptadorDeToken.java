package br.edu.unifor.missaomarte.servidor.auth;

import br.edu.unifor.missaomarte.servidor.erro.ErroDeAutenticacao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Onde o token é validado. Roda antes de todo controller em {@code /api/**}, exceto cadastro e
 * login (ver {@code ConfiguracaoWeb}): lê {@code Authorization: Bearer <token>}, pergunta ao
 * {@link ServicoAutenticacao} de quem ele é e guarda a resposta na requisição. Sem token, token
 * desconhecido ou vencido, lança {@link ErroDeAutenticacao}, que vira 401 em ProblemDetail.
 */
@Component
public class InterceptadorDeToken implements HandlerInterceptor {

    /** Nome do atributo da requisição com o {@link UsuarioAutenticado}. */
    public static final String USUARIO = "missaomarte.usuario";

    private static final String PREFIXO = "Bearer ";

    private final ServicoAutenticacao autenticacao;

    public InterceptadorDeToken(ServicoAutenticacao autenticacao) {
        this.autenticacao = autenticacao;
    }

    @Override
    public boolean preHandle(HttpServletRequest requisicao, HttpServletResponse resposta, Object destino) {
        String token = tokenDo(requisicao.getHeader(HttpHeaders.AUTHORIZATION));
        UsuarioAutenticado usuario = autenticacao.validar(token).orElseThrow(() -> {
            resposta.setHeader(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
            return new ErroDeAutenticacao(ServicoAutenticacao.SESSAO_INVALIDA);
        });
        requisicao.setAttribute(USUARIO, usuario);
        return true;
    }

    /** O token do cabeçalho {@code Authorization}, ou vazio se o cabeçalho faltar ou não for Bearer. */
    static String tokenDo(String cabecalho) {
        if (cabecalho == null || !cabecalho.regionMatches(true, 0, PREFIXO, 0, PREFIXO.length())) {
            return "";
        }
        return cabecalho.substring(PREFIXO.length()).strip();
    }
}
