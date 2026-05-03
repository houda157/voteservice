package com.voting.voteservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    // Classe de configuration Spring.
    // Elle sert à définir des objets (Beans) utilisés dans l'application.

    @Bean
    public RestTemplate restTemplate() {

        // Déclaration d’un Bean de type RestTemplate
        // RestTemplate est utilisé pour faire des appels HTTP vers d'autres services (API) externe

        return new RestTemplate();

        // On crée une instance de RestTemplate que Spring va gérer.
        // Elle pourra être injectée ailleurs avec @Autowired
    }
}
