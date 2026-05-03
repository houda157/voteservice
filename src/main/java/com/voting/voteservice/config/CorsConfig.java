package com.voting.voteservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
/*
CORS
 */
@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {

        // Déclaration d’un Bean Spring : cet objet sera créé et géré automatiquement par Spring
        // Il sert à configurer le comportement du serveur web (Spring MVC)

        return new WebMvcConfigurer() {

            @Override
            public void addCorsMappings(CorsRegistry registry) {

                // On applique la configuration CORS à toutes les routes de l’application (/**)
                registry.addMapping("/**")

                        // Autorise toutes les origines (tous les frontends peuvent appeler l’API)
                        .allowedOrigins("*")

                        // Autorise ces méthodes HTTP
                        // GET : lecture, POST : création, PUT : mise à jour, DELETE : suppression
                        // OPTIONS : utilisé par le navigateur pour vérifier les permissions (preflight)
                        .allowedMethods("GET", "POST", "PUT","PATCH","DELETE", "OPTIONS")

                        // Autorise tous les headers (ex: Authorization, Content-Type, etc.)
                        .allowedHeaders("*");
            }
        };
    }
}