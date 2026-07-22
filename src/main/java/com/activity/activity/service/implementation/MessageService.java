package com.activity.activity.service.implementation;

import com.activity.activity.config.rabbit.publisher.RabbitMqProperties;
import com.activity.activity.dtos.payment.PaymentResponse;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Service;

@Service
public class MessageService {

    private final AmqpTemplate amqpTemplate;
    private final RabbitMqProperties properties;

    public MessageService(AmqpTemplate amqpTemplate, RabbitMqProperties properties){
        this.amqpTemplate = amqpTemplate;
        this.properties = properties;
    }

    public void publishMessage(PaymentResponse payment){
        amqpTemplate.convertAndSend(properties.exchange(), properties.routingKey(), payment);
    }
}
