package com.barbearia.api.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration // Diz ao Spring: "esta classe contém configurações da aplicação"
public class CorsConfig implements WebMvcConfigurer {

    // Lê o valor de application.properties. Se a propriedade não existir, usa o padrão após os dois pontos
    @Value("${app.cors.allowed-origins:http://localhost:3000}")
    private String origensPermitidas;

    // Define quais origens, métodos e cabeçalhos a API aceita
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")                                              // vale para todas as rotas
                .allowedOrigins(origensPermitidas.split(","))                       // quem pode chamar (separado por vírgula)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")       // quais verbos
                .allowedHeaders("*");                                                     // quais cabeçalhos
    }
}
