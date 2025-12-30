package com.fitness.aiservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    // Inject properties needed for topology definition
    @Value("${rabbitmq.exchange.name}")
    private String exchangeName;

    @Value("${rabbitmq.queue}")
    private String queueName;

    @Value("${rabbitmq.routing.key}")
    private String routingKey; // Assuming you are using routing.key for the binding

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public Queue activityQueue() {
        return new Queue(queueName, true); // Durable Queue
    }

    // --- NEW: Define the Exchange ---
    @Bean
    public TopicExchange exchange() {
        // Creates the exchange named 'fitness.exchange' on the broker
        return new TopicExchange(exchangeName);
    }

    // --- NEW: Define the Binding ---
    @Bean
    public Binding binding(Queue activityQueue, TopicExchange exchange) {
        // Links the queue to the exchange using the routing key
        return BindingBuilder.bind(activityQueue)
                .to(exchange)
                .with(routingKey);
    }
}