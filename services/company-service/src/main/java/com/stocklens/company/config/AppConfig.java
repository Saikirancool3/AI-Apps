package com.stocklens.company.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(FinnhubProperties.class)
public class AppConfig {

    @Bean
    public RestClient finnhubRestClient(FinnhubProperties props) {
        return RestClient.builder()
                .baseUrl(props.getBaseUrl())
                .defaultHeader("X-Finnhub-Token", props.getApiKey())
                .build();
    }
}
