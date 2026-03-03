package com.example.cardmanagement.controller;

import com.example.cardmanagement.dto.CardholderCreateRequest;
import com.example.cardmanagement.dto.CardholderResponse;
import com.example.cardmanagement.dto.UpdateCardholderRequest;
import com.example.cardmanagement.service.CardholderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cardholders")
@RequiredArgsConstructor
public class CardholderController {
    private final CardholderService cardholderService;

    @PostMapping
    public ResponseEntity<CardholderResponse> create(@Valid @RequestBody CardholderCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cardholderService.createCardholder(request));
    }

    @GetMapping("/{id}")
    public CardholderResponse get(@PathVariable Long id) {
        return cardholderService.getCardholder(id);
    }

    @PutMapping("/{id}")
    public CardholderResponse update(@PathVariable Long id, @Valid @RequestBody UpdateCardholderRequest request) {
        return cardholderService.updateCardholder(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        cardholderService.deleteCardholder(id);
        return ResponseEntity.noContent().build();
    }
}
