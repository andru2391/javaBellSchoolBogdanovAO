package ru.bell.controllers;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import ru.bell.dto.PaymentRequest;
import ru.bell.model.Payment;
import ru.bell.services.PaymentService;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // POST /api/payments - зарегистрировать платеж
    @PostMapping
    public Payment registerPayment(@Valid @RequestBody PaymentRequest request) {
        return paymentService.registerPayment(
                request.getContractNumber(),
                request.getPaymentNumber(),
                request.getAmount()
        );
    }

    // GET /api/payments/contract/{number} - платежи по договору
    @GetMapping("/contract/{contractNumber}")
    public List<Payment> getPaymentsByContract(@PathVariable String contractNumber) {
        return paymentService.getPaymentsByContract(contractNumber);
    }

    // GET /api/payments/contract/{number}/pending - ожидающие платежи
    @GetMapping("/contract/{contractNumber}/pending")
    public List<Payment> getPendingPayments(@PathVariable String contractNumber) {
        return paymentService.getPendingPayments(contractNumber);
    }
}