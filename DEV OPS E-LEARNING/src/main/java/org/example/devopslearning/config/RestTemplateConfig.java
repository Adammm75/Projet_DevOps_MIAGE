package org.example.devopslearning.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Déclare RestTemplate comme bean Spring partagé par tous les services
 * qui effectuent des appels HTTP vers des APIs externes (Weather, NewsAPI, etc.).
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
