package com.example.cardmanagement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.cardmanagement.dto.CardholderCreateRequest;
import com.example.cardmanagement.dto.UpdateCardholderRequest;
import com.example.cardmanagement.entity.Cardholder;
import com.example.cardmanagement.exception.BadRequestException;
import com.example.cardmanagement.exception.ConflictException;
import com.example.cardmanagement.exception.NotFoundException;
import com.example.cardmanagement.repository.CardRepository;
import com.example.cardmanagement.repository.CardholderRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CardholderServiceTest {

    @Mock
    private CardholderRepository cardholderRepository;
    @Mock
    private CardRepository cardRepository;

    private CardholderService cardholderService;

    @BeforeEach
    void setUp() {
        cardholderService = new CardholderService(cardholderRepository, cardRepository);
    }

    @Test
    void createCardholder_trimsAndPersistsInput() {
        when(cardholderRepository.save(org.mockito.ArgumentMatchers.any(Cardholder.class))).thenAnswer(invocation -> {
            Cardholder saved = invocation.getArgument(0, Cardholder.class);
            saved.setId(1L);
            saved.setCreatedAt(LocalDateTime.now());
            return saved;
        });

        when(cardholderRepository.existsByIcNo("900101-01-1234")).thenReturn(false);
        when(cardholderRepository.existsByEmailIgnoreCase("john@example.com")).thenReturn(false);

        CardholderCreateRequest request = new CardholderCreateRequest(
                "  John Doe  ", " 900101-01-1234 ", "  john@example.com ", " 0123456789 "
        );

        var response = cardholderService.createCardholder(request);

        ArgumentCaptor<Cardholder> captor = ArgumentCaptor.forClass(Cardholder.class);
        verify(cardholderRepository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("John Doe");
        assertThat(captor.getValue().getIcNo()).isEqualTo("900101-01-1234");
        assertThat(captor.getValue().getEmail()).isEqualTo("john@example.com");
        assertThat(captor.getValue().getPhone()).isEqualTo("0123456789");
        assertThat(response.id()).isEqualTo(1L);
    }

    @Test
    void createCardholder_throwsConflictWhenEmailExists() {
        when(cardholderRepository.existsByIcNo("900101-01-1234")).thenReturn(false);
        when(cardholderRepository.existsByEmailIgnoreCase("john@example.com")).thenReturn(true);

        CardholderCreateRequest request = new CardholderCreateRequest(
                "John", "900101-01-1234", "john@example.com", "0123"
        );

        assertThatThrownBy(() -> cardholderService.createCardholder(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("email already exists");
    }

    @Test
    void getCardholder_throwsWhenMissing() {
        when(cardholderRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cardholderService.getCardholder(9L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Cardholder not found");
    }

    @Test
    void updateCardholder_updatesAndTrimsAllFields() {
        Cardholder existing = Cardholder.builder()
                .id(2L)
                .name("Old")
                .icNo("OldIc")
                .email("old@example.com")
                .phone("000")
                .createdAt(LocalDateTime.now().minusDays(2))
                .build();
        when(cardholderRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(cardholderRepository.save(existing)).thenReturn(existing);

        when(cardholderRepository.existsByIcNoAndIdNot("800101-03-9999", 2L)).thenReturn(false);
        when(cardholderRepository.existsByEmailIgnoreCaseAndIdNot("new@example.com", 2L)).thenReturn(false);

        UpdateCardholderRequest request = new UpdateCardholderRequest(
                "  New Name ", " 800101-03-9999 ", " new@example.com ", " 0190001111 "
        );
        var response = cardholderService.updateCardholder(2L, request);

        assertThat(existing.getName()).isEqualTo("New Name");
        assertThat(existing.getIcNo()).isEqualTo("800101-03-9999");
        assertThat(existing.getEmail()).isEqualTo("new@example.com");
        assertThat(existing.getPhone()).isEqualTo("0190001111");
        assertThat(response.name()).isEqualTo("New Name");
    }

    @Test
    void updateCardholder_throwsConflictWhenIcNoBelongsToAnotherRecord() {
        Cardholder existing = Cardholder.builder().id(2L).build();
        when(cardholderRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(cardholderRepository.existsByIcNoAndIdNot("800101-03-9999", 2L)).thenReturn(true);

        UpdateCardholderRequest request = new UpdateCardholderRequest(
                "Name", "800101-03-9999", "new@example.com", "0190001111"
        );

        assertThatThrownBy(() -> cardholderService.updateCardholder(2L, request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("icNo already exists");
    }

    @Test
    void deleteCardholder_throwsWhenMissing() {
        when(cardholderRepository.existsById(3L)).thenReturn(false);

        assertThatThrownBy(() -> cardholderService.deleteCardholder(3L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Cardholder not found");

        verify(cardholderRepository, never()).deleteById(3L);
    }

    @Test
    void deleteCardholder_throwsWhenCardsExist() {
        when(cardholderRepository.existsById(4L)).thenReturn(true);
        when(cardRepository.existsByCardholderId(4L)).thenReturn(true);

        assertThatThrownBy(() -> cardholderService.deleteCardholder(4L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("existing cards");

        verify(cardholderRepository, never()).deleteById(4L);
    }

    @Test
    void deleteCardholder_deletesWhenNoCardsExist() {
        when(cardholderRepository.existsById(5L)).thenReturn(true);
        when(cardRepository.existsByCardholderId(5L)).thenReturn(false);

        cardholderService.deleteCardholder(5L);

        verify(cardholderRepository).deleteById(5L);
    }
}
