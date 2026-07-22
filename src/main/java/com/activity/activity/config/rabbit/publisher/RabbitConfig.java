package com.activity.activity.config.rabbit.publisher;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;


@Configuration
@EnableConfigurationProperties(RabbitMqProperties.class)
public class RabbitConfig {

    private final RabbitMqProperties properties;

    public RabbitConfig(RabbitMqProperties properties){
        this.properties = properties;
    }

    @Bean
    public Queue notificationQueue(){
       return new Queue(properties.queues().notification(), true);
    }

    @Bean
    public Queue auditQueue(){
       return new Queue(properties.queues().audit(), true);
    }

    @Bean
    public TopicExchange topicExchange(){
        return new TopicExchange(properties.exchange());
    }

    @Bean
    public Binding notificationBinding(){
        return BindingBuilder.bind(notificationQueue()).to(topicExchange()).with(properties.routingKey());
    }

    @Bean
    public Binding auditBinding(){
        return BindingBuilder.bind(auditQueue()).to(topicExchange()).with(properties.routingKey());
    }

    @Bean
    public MessageConverter jsonMessageConverter(JsonMapper jsonMapper){
        return new JacksonJsonMessageConverter(jsonMapper);
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter){
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter);
        return rabbitTemplate;
    }
}
