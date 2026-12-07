package br.edu.unifor.missaomarte.servidor.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Descrição OpenAPI mostrada no Swagger UI ({@code /swagger-ui.html}). Declara o esquema
 * "bearer" para o botão Authorize e o aplica a todas as rotas; cadastro e login o removem com
 * {@code @SecurityRequirements}. A página só lê: quem protege as rotas continua sendo o interceptor.
 */
@Configuration
public class ConfiguracaoOpenApi {

    static final String ESQUEMA = "token";

    @Bean
    OpenAPI descricaoDaApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Missão Marte - API de ranking")
                        .version("1.0.0")
                        .description("Cadastro, login, partidas, histórico e ranking global do Missão Marte. "
                                + "Entre em /api/auth/login, copie o token e use o botão Authorize."))
                .components(new Components().addSecuritySchemes(ESQUEMA, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .description("Token opaco devolvido pelo login (válido por 2 horas)")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA));
    }
}
