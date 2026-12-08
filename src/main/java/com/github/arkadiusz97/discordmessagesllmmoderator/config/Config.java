package com.github.arkadiusz97.discordmessagesllmmoderator.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import discord4j.common.JacksonResources;
import discord4j.core.DiscordClientBuilder;
import discord4j.discordjson.possible.PossibleModule;
import discord4j.core.GatewayDiscordClient;
import discord4j.gateway.intent.Intent;
import discord4j.gateway.intent.IntentSet;
import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class Config {

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, Jackson2JsonMessageConverter converter) {
        var template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter converter, @Value("${app.queue-prefetch-count}") Integer queuePrefetchCount,
            @Value("${app.max-concurrent-consumers}") Integer maxConcurrentConsumers,
            @Value("${app.concurrent-consumers}") Integer concurrentConsumers) {
        var factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setPrefetchCount(queuePrefetchCount);
        factory.setMaxConcurrentConsumers(maxConcurrentConsumers);
        factory.setConcurrentConsumers(concurrentConsumers);
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        factory.setMessageConverter(converter);
        return factory;
    }

    @Bean
    public Queue myQueue(@Value("${app.queue-name}") String queueName) {
        return new Queue(queueName);
    }

    @Bean
    public JacksonResources discordJacksonResources() {
        var mapper = new ObjectMapper()
                .registerModule(new PossibleModule().configureReadNullAsAbsent(true));
        return JacksonResources.createFromObjectMapper(mapper);
    }

    @Bean
    public GatewayDiscordClient gatewayDiscordClient(@Value("${app.discord-bot-token}") String discordBotToken,
            JacksonResources discordJacksonResources) {
        return DiscordClientBuilder.create(discordBotToken)
                .setJacksonResources(discordJacksonResources)
                .build()
                .gateway()
                .setEnabledIntents(IntentSet.of(
                        Intent.GUILDS,
                        Intent.GUILD_MESSAGES,
                        Intent.MESSAGE_CONTENT
                ))
                .login()
                .block();
    }

    @Bean
    public RestClient.Builder restClientBuilder(
            HttpClient httpClient,
            @Value("${app.rest-client-timeout-seconds}") long restClientTimeoutSeconds
    ) {
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(restClientTimeoutSeconds));
        return RestClient.builder().requestFactory(requestFactory);
    }

    @Bean
    public HttpClient httpClient(@Value("${app.rest-client-timeout-seconds}") long restClientTimeoutSeconds) {
        return HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(restClientTimeoutSeconds))
                .build();
    }

}
