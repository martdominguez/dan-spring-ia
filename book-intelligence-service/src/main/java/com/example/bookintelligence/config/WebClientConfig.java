package com.example.bookintelligence.config;

import io.netty.channel.ChannelOption;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

@Configuration
class WebClientConfig {

    @Bean
    WebClient.Builder webClientBuilder(BookIntelligenceProperties properties) {
        Duration connectTimeout = properties.http().connectTimeout();
        Duration readTimeout = properties.http().readTimeout();
        HttpClient client = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, Math.toIntExact(connectTimeout.toMillis()))
                .responseTimeout(readTimeout);
        return WebClient.builder().clientConnector(new ReactorClientHttpConnector(client));
    }
}
