package com.example.cardmanagement.controller;

import com.example.cardmanagement.dto.CardBinInfoResponse;
import com.example.cardmanagement.dto.CardResponse;
import com.example.cardmanagement.dto.IssueCardRequest;
import com.example.cardmanagement.dto.PagedResponse;
import com.example.cardmanagement.dto.UpdateCardRequest;
import com.example.cardmanagement.dto.UpdateCardStatusRequest;
import com.example.cardmanagement.service.CardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cards")
@RequiredArgsConstructor
public class CardController {
    private final CardService cardService;

    @PostMapping
    public ResponseEntity<CardResponse> issueCard(@Valid @RequestBody IssueCardRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cardService.issueCard(request));
    }

    @PutMapping("/{id}/status")
    public CardResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateCardStatusRequest request) {
        return cardService.updateCardStatus(id, request);
    }

    @GetMapping("/{id}")
    public CardResponse get(@PathVariable Long id) {
        return cardService.getCard(id);
    }

    @PutMapping("/{id}")
    public CardResponse update(@PathVariable Long id, @RequestBody UpdateCardRequest request) {
        return cardService.updateCard(id, request);
    }

    @GetMapping
    public PagedResponse<CardResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return cardService.listCards(page, size);
    }

    @GetMapping("/{id}/bin-info")
    public CardBinInfoResponse getBinInfo(@PathVariable Long id) {
        return cardService.getCardBinInfo(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }
}
