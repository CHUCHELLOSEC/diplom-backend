package ru.skypro.homework.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Настройка OpenAPI/Swagger UI.
 * <p>
 * Swagger UI: {@code http://localhost:8080/swagger-ui.html},
 * спецификация: {@code http://localhost:8080/v3/api-docs}.
 * Схема безопасности basicAuth позволяет выполнять защищённые запросы прямо из Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    private static final String BASIC_AUTH_SCHEME = "basicAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Ads platform API")
                        .version("1.0")
                        .description("Backend площадки по перепродаже вещей: пользователи, объявления, комментарии, картинки."))
                .components(new Components()
                        .addSecuritySchemes(BASIC_AUTH_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")
                                .description("Логин и пароль пользователя (HTTP Basic)")));
    }
}
