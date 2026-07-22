package com.activity.activity.consumer;

import com.activity.activity.dtos.payment.PaymentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
public class AuditConsumer {

    @RabbitListener(queues = "${rabbitmq.queues.audit}")
    public void handle(PaymentResponse payment){
        log.info("AUDIT: payment {} status changed to {} at {}",
                payment.getId(), payment.getPaymentStatus(), LocalDateTime.now());
    }
}
