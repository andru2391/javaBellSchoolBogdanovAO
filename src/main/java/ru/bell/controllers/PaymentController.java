package ru.bell.controllers;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.bell.dto.request.PaymentRequest;
import ru.bell.dto.response.PaymentResponse;
import ru.bell.model.Payment;
import ru.bell.services.PaymentService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    public ResponseEntity<Map<String, String>> registerPayment(@Valid @RequestBody PaymentRequest request) {
        logger.info("POST /api/payments - регистрация платежа. Договор: {}, Платеж: {}, Сумма: {}",
                request.getContractNumber(), request.getPaymentNumber(), request.getAmount());

        paymentService.registerPayment(
                request.getContractNumber(),
                request.getPaymentNumber(),
                request.getAmount()
        );

        return ResponseEntity.accepted()
                .body(Map.of(
                        "status", "принято в обработку",
                        "message", "Платеж поставлен в очередь на обработку"
                ));
    }

    // GET /api/payments/contract/{number} - платежи по договору
    @GetMapping("/contract/{contractNumber}")
    public List<PaymentResponse> getPaymentsByContract(@PathVariable String contractNumber) {
        logger.info("GET /api/payments/contract/{} - получение платежей по договору", contractNumber);
        return paymentService.getPaymentsByContract(contractNumber).stream()
                .map(PaymentResponse::new)
                .collect(Collectors.toList());
    }

    // GET /api/payments/contract/{number}/pending - ожидающие платежи
    @GetMapping("/contract/{contractNumber}/pending")
    public List<PaymentResponse> getPendingPayments(@PathVariable String contractNumber) {
        logger.info("GET /api/payments/contract/{}/pending - получение ожидающих платежей", contractNumber);
        return paymentService.getPendingPayments(contractNumber).stream()
                .map(PaymentResponse::new)
                .collect(Collectors.toList());
    }
}