package com.example.cardmanagement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.cardmanagement.dto.RecordTransactionRequest;
import com.example.cardmanagement.entity.Card;
import com.example.cardmanagement.entity.CardStatus;
import com.example.cardmanagement.entity.CardTransaction;
import com.example.cardmanagement.entity.CardType;
import com.example.cardmanagement.entity.Cardholder;
import com.example.cardmanagement.exception.BadRequestException;
import com.example.cardmanagement.exception.NotFoundException;
import com.example.cardmanagement.repository.CardRepository;
import com.example.cardmanagement.repository.CardTransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private CardTransactionRepository cardTransactionRepository;

    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionService = new TransactionService(cardRepository, cardTransactionRepository);
    }

    @Test
    void recordTransaction_throwsWhenCardMissing() {
        when(cardRepository.findById(99L)).thenReturn(Optional.empty());

        RecordTransactionRequest request = new RecordTransactionRequest(
                99L, BigDecimal.TEN, "MYR", "Merchant", null
        );

        assertThatThrownBy(() -> transactionService.recordTransaction(request))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Card not found");
    }

    @Test
    void recordTransaction_throwsForBlockedCard() {
        Card blockedCard = card(10L, CardStatus.BLOCKED);
        when(cardRepository.findById(10L)).thenReturn(Optional.of(blockedCard));

        RecordTransactionRequest request = new RecordTransactionRequest(
                10L, BigDecimal.valueOf(100), "MYR", "Merchant", null
        );

        assertThatThrownBy(() -> transactionService.recordTransaction(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("blocked card");
    }

    @Test
    void recordTransaction_normalizesCurrencyAndUsesProvidedTime() {
        Card activeCard = card(11L, CardStatus.ACTIVE);
        LocalDateTime txnTime = LocalDateTime.of(2026, 1, 1, 10, 11, 12);

        when(cardRepository.findById(11L)).thenReturn(Optional.of(activeCard));
        when(cardTransactionRepository.save(any(CardTransaction.class))).thenAnswer(invocation -> {
            CardTransaction saved = invocation.getArgument(0, CardTransaction.class);
            saved.setId(1000L);
            return saved;
        });

        RecordTransactionRequest request = new RecordTransactionRequest(
                11L, BigDecimal.valueOf(19.8), " myr ", "  Shop Name ", txnTime
        );

        var response = transactionService.recordTransaction(request);

        ArgumentCaptor<CardTransaction> captor = ArgumentCaptor.forClass(CardTransaction.class);
        verify(cardTransactionRepository).save(captor.capture());
        assertThat(captor.getValue().getCurrency()).isEqualTo("MYR");
        assertThat(captor.getValue().getMerchantName()).isEqualTo("Shop Name");
        assertThat(captor.getValue().getTxnTime()).isEqualTo(txnTime);
        assertThat(response.currency()).isEqualTo("MYR");
        assertThat(response.id()).isEqualTo(1000L);
    }

    @Test
    void recordTransaction_setsCurrentTimeWhenTxnTimeMissing() {
        Card activeCard = card(12L, CardStatus.ACTIVE);
        when(cardRepository.findById(12L)).thenReturn(Optional.of(activeCard));
        when(cardTransactionRepository.save(any(CardTransaction.class))).thenAnswer(invocation -> {
            CardTransaction saved = invocation.getArgument(0, CardTransaction.class);
            saved.setId(1001L);
            return saved;
        });

        LocalDateTime before = LocalDateTime.now().minusSeconds(1);
        RecordTransactionRequest request = new RecordTransactionRequest(
                12L, BigDecimal.valueOf(20), "MYR", "Store", null
        );
        var response = transactionService.recordTransaction(request);
        LocalDateTime after = LocalDateTime.now().plusSeconds(1);

        assertThat(response.txnTime()).isAfterOrEqualTo(before).isBeforeOrEqualTo(after);
    }

    @Test
    void listTransactions_enforcesFixedPageSizeTenForCardFilter() {
        Card card = card(13L, CardStatus.ACTIVE);
        CardTransaction txn = CardTransaction.builder()
                .id(5L)
                .card(card)
                .amount(BigDecimal.TEN)
                .currency("MYR")
                .merchantName("Store")
                .txnTime(LocalDateTime.now())
                .build();
        when(cardRepository.existsById(13L)).thenReturn(true);
        when(cardTransactionRepository.findByCardId(any(Long.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(txn), PageRequest.of(0, 10), 1));

        var response = transactionService.listTransactions(13L, 0, 100);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(cardTransactionRepository).findByCardId(any(Long.class), captor.capture());
        assertThat(captor.getValue().getPageSize()).isEqualTo(10);
        assertThat(response.size()).isEqualTo(10);
    }

    @Test
    void listTransactions_withoutCardIdUsesFindAllAndClampsNegativePage() {
        Card card = card(14L, CardStatus.ACTIVE);
        CardTransaction txn = CardTransaction.builder()
                .id(6L)
                .card(card)
                .amount(BigDecimal.ONE)
                .currency("MYR")
                .merchantName("All")
                .txnTime(LocalDateTime.now())
                .build();
        when(cardTransactionRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(txn), PageRequest.of(0, 10), 1));

        transactionService.listTransactions(null, -2, 3);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(cardTransactionRepository).findAll(captor.capture());
        assertThat(captor.getValue().getPageNumber()).isEqualTo(0);
        assertThat(captor.getValue().getPageSize()).isEqualTo(10);
    }

    @Test
    void listTransactions_throwsWhenCardIdFilterDoesNotExist() {
        when(cardRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> transactionService.listTransactions(999L, 0, 10))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Card not found");
    }

    private Card card(Long id, CardStatus status) {
        Cardholder holder = Cardholder.builder().id(1L).build();
        return Card.builder()
                .id(id)
                .cardholder(holder)
                .status(status)
                .cardType(CardType.DEBIT)
                .maskedPan("457173******1111")
                .bin("457173")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
