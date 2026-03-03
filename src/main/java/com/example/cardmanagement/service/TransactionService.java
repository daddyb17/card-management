package com.example.cardmanagement.service;

import com.example.cardmanagement.dto.PagedResponse;
import com.example.cardmanagement.dto.RecordTransactionRequest;
import com.example.cardmanagement.dto.TransactionResponse;
import com.example.cardmanagement.entity.Card;
import com.example.cardmanagement.entity.CardStatus;
import com.example.cardmanagement.entity.CardTransaction;
import com.example.cardmanagement.exception.BadRequestException;
import com.example.cardmanagement.exception.NotFoundException;
import com.example.cardmanagement.mapper.DtoMapper;
import com.example.cardmanagement.repository.CardRepository;
import com.example.cardmanagement.repository.CardTransactionRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private static final int FIXED_PAGE_SIZE = 10;

    private final CardRepository cardRepository;
    private final CardTransactionRepository cardTransactionRepository;

    @Transactional
    public TransactionResponse recordTransaction(RecordTransactionRequest request) {
        Card card = cardRepository.findById(request.cardId())
                .orElseThrow(() -> new NotFoundException("Card not found for id=" + request.cardId()));

        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new BadRequestException("Cannot record transaction for blocked card");
        }

        CardTransaction transaction = CardTransaction.builder()
                .card(card)
                .amount(request.amount())
                .currency(request.currency().trim().toUpperCase())
                .merchantName(request.merchantName().trim())
                .txnTime(request.txnTime() == null ? LocalDateTime.now() : request.txnTime())
                .build();

        return DtoMapper.toTransactionResponse(cardTransactionRepository.save(transaction));
    }

    @Transactional(readOnly = true)
    public PagedResponse<TransactionResponse> listTransactions(Long cardId, int page, int ignoredSize) {
        if (cardId != null && !cardRepository.existsById(cardId)) {
            throw new NotFoundException("Card not found for id=" + cardId);
        }
        int safePage = Math.max(page, 0);
        PageRequest pageable = PageRequest.of(safePage, FIXED_PAGE_SIZE, Sort.by(Sort.Direction.DESC, "txnTime"));
        Page<CardTransaction> paged = cardId == null
                ? cardTransactionRepository.findAll(pageable)
                : cardTransactionRepository.findByCardId(cardId, pageable);
        Page<TransactionResponse> mapped = paged.map(DtoMapper::toTransactionResponse);
        return new PagedResponse<>(
                mapped.getContent(),
                mapped.getNumber(),
                FIXED_PAGE_SIZE,
                mapped.getTotalElements(),
                mapped.getTotalPages()
        );
    }
}
