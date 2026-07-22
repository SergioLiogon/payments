package com.activity.activity.config.rabbit.publisher;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rabbitmq")
public record RabbitMqProperties(String exchange, String routingKey, Queues queues) {
    public record Queues(String notification, String audit) {
    }
}
