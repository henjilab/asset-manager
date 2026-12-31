package br.com.henjilab.assetmanager.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;

@Configuration
public class RabbitMqConfig {
    public static final String EXCHANGE = "asset.events";
    public static final String QUEUE = "asset.created.notifications";
    public static final String ROUTING_KEY = "asset.created";

    @Bean
    public TopicExchange assetEventsExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue assetCreatedQueue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    public Binding assetCreatedBinding() {
        return BindingBuilder.bind(assetCreatedQueue())
                .to(assetEventsExchange())
                .with(ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
