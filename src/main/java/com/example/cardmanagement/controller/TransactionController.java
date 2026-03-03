package com.example.cardmanagement.controller;

import com.example.cardmanagement.dto.PagedResponse;
import com.example.cardmanagement.dto.RecordTransactionRequest;
import com.example.cardmanagement.dto.TransactionResponse;
import com.example.cardmanagement.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {
    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<TransactionResponse> record(@Valid @RequestBody RecordTransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.recordTransaction(request));
    }

    @GetMapping
    public PagedResponse<TransactionResponse> list(
            @RequestParam(required = false) Long cardId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return transactionService.listTransactions(cardId, page, size);
    }
}
