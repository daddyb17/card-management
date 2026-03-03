package com.example.cardmanagement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.cardmanagement.client.BinLookupClient;
import com.example.cardmanagement.dto.CardBinInfoResponse;
import com.example.cardmanagement.dto.ExternalBinInfo;
import com.example.cardmanagement.dto.IssueCardRequest;
import com.example.cardmanagement.dto.UpdateCardRequest;
import com.example.cardmanagement.dto.UpdateCardStatusRequest;
import com.example.cardmanagement.entity.Card;
import com.example.cardmanagement.entity.CardStatus;
import com.example.cardmanagement.entity.CardType;
import com.example.cardmanagement.entity.Cardholder;
import com.example.cardmanagement.exception.BadRequestException;
import com.example.cardmanagement.exception.NotFoundException;
import com.example.cardmanagement.repository.CardRepository;
import com.example.cardmanagement.repository.CardTransactionRepository;
import com.example.cardmanagement.repository.CardholderRepository;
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
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private CardholderRepository cardholderRepository;
    @Mock
    private CardTransactionRepository cardTransactionRepository;
    @Mock
    private BinLookupClient binLookupClient;

    private CardService cardService;

    @BeforeEach
    void setUp() {
        cardService = new CardService(cardRepository, cardholderRepository, cardTransactionRepository, binLookupClient);
    }

    @Test
    void issueCard_masksPanAndSetsDefaultStatus() {
        Cardholder cardholder = Cardholder.builder().id(1L).name("John").build();
        when(cardholderRepository.findById(1L)).thenReturn(Optional.of(cardholder));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> {
            Card saved = invocation.getArgument(0, Card.class);
            saved.setId(100L);
            saved.setCreatedAt(LocalDateTime.now());
            saved.setUpdatedAt(LocalDateTime.now());
            return saved;
        });

        IssueCardRequest request = new IssueCardRequest(1L, "4571736000001111", CardType.DEBIT);
        var response = cardService.issueCard(request);

        assertThat(response.id()).isEqualTo(100L);
        assertThat(response.maskedPan()).isEqualTo("457173******1111");
        assertThat(response.status()).isEqualTo(CardStatus.ACTIVE);
    }

    @Test
    void issueCard_throwsWhenCardholderMissing() {
        when(cardholderRepository.findById(99L)).thenReturn(Optional.empty());

        IssueCardRequest request = new IssueCardRequest(99L, "4571736000001111", CardType.DEBIT);

        assertThatThrownBy(() -> cardService.issueCard(request))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Cardholder not found");
    }

    @Test
    void updateCardStatus_updatesStatus() {
        Card card = card(7L, CardStatus.ACTIVE, CardType.CREDIT);
        when(cardRepository.findById(7L)).thenReturn(Optional.of(card));
        when(cardRepository.save(card)).thenReturn(card);

        var response = cardService.updateCardStatus(7L, new UpdateCardStatusRequest(CardStatus.BLOCKED));

        assertThat(card.getStatus()).isEqualTo(CardStatus.BLOCKED);
        assertThat(response.status()).isEqualTo(CardStatus.BLOCKED);
    }

    @Test
    void getCard_throwsWhenMissing() {
        when(cardRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cardService.getCard(404L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Card not found");
    }

    @Test
    void updateCard_throwsWhenNoFieldsProvided() {
        assertThatThrownBy(() -> cardService.updateCard(1L, new UpdateCardRequest(null, null)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("At least one field");
    }

    @Test
    void updateCard_updatesOnlyProvidedFields() {
        Card card = card(8L, CardStatus.ACTIVE, CardType.DEBIT);
        when(cardRepository.findById(8L)).thenReturn(Optional.of(card));
        when(cardRepository.save(card)).thenReturn(card);

        var response = cardService.updateCard(8L, new UpdateCardRequest(CardType.CREDIT, null));

        assertThat(card.getCardType()).isEqualTo(CardType.CREDIT);
        assertThat(card.getStatus()).isEqualTo(CardStatus.ACTIVE);
        assertThat(response.cardType()).isEqualTo(CardType.CREDIT);
        assertThat(response.status()).isEqualTo(CardStatus.ACTIVE);
    }

    @Test
    void deleteCard_throwsWhenCardMissing() {
        when(cardRepository.existsById(55L)).thenReturn(false);

        assertThatThrownBy(() -> cardService.deleteCard(55L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Card not found");
    }

    @Test
    void deleteCard_throwsWhenTransactionsExist() {
        when(cardRepository.existsById(22L)).thenReturn(true);
        when(cardTransactionRepository.existsByCardId(22L)).thenReturn(true);

        assertThatThrownBy(() -> cardService.deleteCard(22L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("existing transactions");
    }

    @Test
    void deleteCard_deletesWhenNoTransactionsExist() {
        when(cardRepository.existsById(23L)).thenReturn(true);
        when(cardTransactionRepository.existsByCardId(23L)).thenReturn(false);

        cardService.deleteCard(23L);

        verify(cardRepository).deleteById(23L);
    }

    @Test
    void listCards_enforcesFixedPageSizeTenAndNonNegativePage() {
        Card card = card(9L, CardStatus.ACTIVE, CardType.CREDIT);
        when(cardRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(card), PageRequest.of(0, 10), 1));

        var response = cardService.listCards(-5, 99);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(cardRepository).findAll(captor.capture());
        assertThat(captor.getValue().getPageSize()).isEqualTo(10);
        assertThat(captor.getValue().getPageNumber()).isEqualTo(0);
        assertThat(response.size()).isEqualTo(10);
    }

    @Test
    void getCardBinInfo_combinesLocalAndExternalPayload() {
        Card card = card(7L, CardStatus.ACTIVE, CardType.DEBIT);
        card.setMaskedPan("457173******9999");
        card.setBin("457173");

        when(cardRepository.findById(7L)).thenReturn(Optional.of(card));
        when(binLookupClient.lookupBin("457173")).thenReturn(new ExternalBinInfo(
                "457173", "VISA", "DEBIT", "CLASSIC", "MAYBANK", "MY", "MYS", "MALAYSIA"));

        CardBinInfoResponse response = cardService.getCardBinInfo(7L);

        assertThat(response.card().id()).isEqualTo(7L);
        assertThat(response.binInfo().issuer()).isEqualTo("MAYBANK");
        assertThat(response.binInfo().isoCode2()).isEqualTo("MY");
    }

    @Test
    void getCardBinInfo_throwsWhenCardMissing() {
        when(cardRepository.findById(701L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cardService.getCardBinInfo(701L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Card not found");
    }

    private Card card(Long id, CardStatus status, CardType cardType) {
        Cardholder cardholder = Cardholder.builder().id(2L).build();
        return Card.builder()
                .id(id)
                .cardholder(cardholder)
                .maskedPan("457173******1111")
                .bin("457173")
                .status(status)
                .cardType(cardType)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
