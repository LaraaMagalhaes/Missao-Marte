package br.edu.unifor.missaomarte.servidor.config;

import br.edu.unifor.missaomarte.servidor.auth.InterceptadorDeToken;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Tudo em {@code /api/**} exige token, inclusive rotas que ainda não existem; só o cadastro e o
 * login ficam liberados, e a verificação de saúde (Fase 6). Protegido por padrão, liberando o
 * que é público, e não o contrário.
 */
@Configuration
public class ConfiguracaoWeb implements WebMvcConfigurer {

    private final InterceptadorDeToken interceptador;

    public ConfiguracaoWeb(InterceptadorDeToken interceptador) {
        this.interceptador = interceptador;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(interceptador)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/usuarios", "/api/auth/login", "/api/saude");
    }
}
