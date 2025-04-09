package org.chris.config;

import org.chris.config.FastApiProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    private final FastApiProperties fastApiProperties;

    public WebClientConfig(FastApiProperties fastApiProperties) {
        this.fastApiProperties = fastApiProperties;
    }

    @Bean
    public WebClient fastApiWebClient() {
        return WebClient.create(fastApiProperties.getBaseUrl());
    }
}