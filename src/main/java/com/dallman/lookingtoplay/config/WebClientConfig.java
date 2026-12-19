package com.dallman.lookingtoplay.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/** Supplies the shared HTTP transport used for outbound service requests. */
@Configuration
public class WebClientConfig {

    /** Creates the client used to communicate with remote services. */
    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .build();
    }
}
