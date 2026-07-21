package com.activity.activity.model;

import com.activity.activity.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@Document(collection = "payment")
public class Payment {
    @Id
    private String id;
    @Version
    private Long version;
    private String concept;
    private String description;
    private Long quantity;
    private Long totalAmount;
    private String origin;
    private String destinatary;
    private PaymentStatus paymentStatus;
    private LocalDateTime created;
    private LocalDateTime updated;
    private LocalDateTime deleted;
}
