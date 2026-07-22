package com.activity.activity.controller;

import com.activity.activity.dtos.payment.PaymentResponse;
import com.activity.activity.dtos.payment.PaymentStatusRequest;
import com.activity.activity.enums.PaymentStatus;
import com.activity.activity.exceptions.ApiRequestException;
import com.activity.activity.repository.PaymentRepository;
import com.activity.activity.service.interfaces.IPaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IPaymentService paymentService;

    @MockitoBean
    private PaymentRepository paymentRepository;

    private PaymentResponse samplePaymentResponse() {
        return PaymentResponse.builder()
                .id("abc123")
                .concept("Servicio de consultoria")
                .description("Pago mensual")
                .totalAmount(new BigDecimal("150.00"))
                .quantity(1L)
                .origin("Sergio")
                .destinatary("Proveedor X")
                .paymentStatus(PaymentStatus.PENDING)
                .created(LocalDateTime.now())
                .build();
    }

    @Test
    void save_returns200WithCreatedPayment() throws Exception {
        when(paymentService.save(any())).thenReturn(samplePaymentResponse());

        mockMvc.perform(post("/api/v1/payment")
                        .contentType("application/json")
                        .content("""
                                {
                                  "concept": "Servicio de consultoria",
                                  "description": "Pago mensual",
                                  "totalAmount": 150.00,
                                  "quantity": 1,
                                  "origin": "Sergio",
                                  "destinatary": "Proveedor X",
                                  "paymentStatus": "PENDING"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("abc123"))
                .andExpect(jsonPath("$.paymentStatus").value("PENDING"));
    }

    @Test
    void findById_returns404_whenServiceThrowsNotFound() throws Exception {
        when(paymentService.findById("missing"))
                .thenThrow(new ApiRequestException("Payment Not Found", HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/v1/payment/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Payment Not Found"));
    }

    @Test
    void findById_returns200_whenPaymentExists() throws Exception {
        when(paymentService.findById("abc123")).thenReturn(samplePaymentResponse());

        mockMvc.perform(get("/api/v1/payment/abc123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("abc123"));
    }

    @Test
    void updatePayment_returns200_whenTransitionIsValid() throws Exception {
        PaymentResponse updated = samplePaymentResponse();
        updated.setPaymentStatus(PaymentStatus.PROCESSING);
        when(paymentService.updatePayment(eq("abc123"), any(PaymentStatusRequest.class))).thenReturn(updated);

        mockMvc.perform(patch("/api/v1/payment/abc123")
                        .contentType("application/json")
                        .content("{\"paymentStatus\": \"PROCESSING\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentStatus").value("PROCESSING"));
    }

    @Test
    void updatePayment_returns400_whenTransitionIsInvalid() throws Exception {
        when(paymentService.updatePayment(eq("abc123"), any(PaymentStatusRequest.class)))
                .thenThrow(new ApiRequestException("Invalid status transition", HttpStatus.BAD_REQUEST));

        mockMvc.perform(patch("/api/v1/payment/abc123")
                        .contentType("application/json")
                        .content("{\"paymentStatus\": \"EXPIRED\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid status transition"));
    }

    @Test
    void save_returns400_whenBodyIsMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/payment")
                        .contentType("application/json")
                        .content("{ this is not valid json"))
                .andExpect(status().isBadRequest());
    }
}
