package ru.bell.controllers;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import ru.bell.dto.PaymentRequest;
import ru.bell.model.Payment;
import ru.bell.services.PaymentService;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // POST /api/payments - зарегистрировать платеж
    @PostMapping
    public Payment registerPayment(@Valid @RequestBody PaymentRequest request) {
        logger.info("POST /api/payments - регистрация платежа. Договор: {}, Платеж: {}, Сумма: {}",
                request.getContractNumber(), request.getPaymentNumber(), request.getAmount());
        return paymentService.registerPayment(
                request.getContractNumber(),
                request.getPaymentNumber(),
                request.getAmount()
        );
    }

    // GET /api/payments/contract/{number} - платежи по договору
    @GetMapping("/contract/{contractNumber}")
    public List<Payment> getPaymentsByContract(@PathVariable String contractNumber) {
        logger.info("GET /api/payments/contract/{} - получение платежей по договору", contractNumber);
        return paymentService.getPaymentsByContract(contractNumber);
    }

    // GET /api/payments/contract/{number}/pending - ожидающие платежи
    @GetMapping("/contract/{contractNumber}/pending")
    public List<Payment> getPendingPayments(@PathVariable String contractNumber) {
        logger.info("GET /api/payments/contract/{}/pending - получение ожидающих платежей", contractNumber);
        return paymentService.getPendingPayments(contractNumber);
    }
}