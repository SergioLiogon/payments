package com.activity.activity.consumer;

import com.activity.activity.dtos.payment.PaymentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NotificationConsumer {

    @RabbitListener(queues = "${rabbitmq.queues.notification}")
    public void handle(PaymentResponse payment){
        log.info("Sending notification to {} about payment {} status change to {}",
                payment.getDestinatary(), payment.getId(), payment.getPaymentStatus());
    }
}
