package com.activity.activity.controller;

import com.activity.activity.dtos.genericResponse.GenericResponse;
import com.activity.activity.dtos.payment.PaymentRequest;
import com.activity.activity.dtos.payment.PaymentResponse;
import com.activity.activity.dtos.payment.PaymentStatusRequest;
import com.activity.activity.service.interfaces.IPaymentService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payment")
public class PaymentController {

    private final IPaymentService paymentService;
    public PaymentController(IPaymentService paymentService){
        this.paymentService = paymentService;
    }

    @GetMapping
    public ResponseEntity<GenericResponse<PaymentResponse>> getPayments(@PageableDefault(page = 0, size = 10) Pageable pageable){
        return ResponseEntity.ok(paymentService.findAll(pageable));
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> save(@RequestBody PaymentRequest payload){
        return ResponseEntity.ok(paymentService.save(payload));
    }

    @GetMapping("{id}")
    public ResponseEntity<PaymentResponse> findById(@PathVariable("id") String id){
        return ResponseEntity.ok(paymentService.findById(id));
    }

    @PatchMapping("{id}")
    public ResponseEntity<PaymentResponse> updatePayment(@PathVariable("id") String id, @RequestBody PaymentStatusRequest status){
        return ResponseEntity.ok(paymentService.updatePayment(id, status));
    }

}
