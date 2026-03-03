package com.example.cardmanagement.service;

import com.example.cardmanagement.dto.CardholderCreateRequest;
import com.example.cardmanagement.dto.CardholderResponse;
import com.example.cardmanagement.dto.UpdateCardholderRequest;
import com.example.cardmanagement.entity.Cardholder;
import com.example.cardmanagement.exception.BadRequestException;
import com.example.cardmanagement.exception.ConflictException;
import com.example.cardmanagement.exception.NotFoundException;
import com.example.cardmanagement.mapper.DtoMapper;
import com.example.cardmanagement.repository.CardRepository;
import com.example.cardmanagement.repository.CardholderRepository;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CardholderService {
    private final CardholderRepository cardholderRepository;
    private final CardRepository cardRepository;

    @Transactional
    public CardholderResponse createCardholder(CardholderCreateRequest request) {
        String normalizedIcNo = request.icNo().trim();
        String normalizedEmail = normalizeEmail(request.email());
        ensureUniqueForCreate(normalizedIcNo, normalizedEmail);

        Cardholder cardholder = Cardholder.builder()
                .name(request.name().trim())
                .icNo(normalizedIcNo)
                .email(normalizedEmail)
                .phone(request.phone().trim())
                .build();

        return DtoMapper.toCardholderResponse(cardholderRepository.save(cardholder));
    }

    @Transactional(readOnly = true)
    public CardholderResponse getCardholder(Long id) {
        Cardholder cardholder = cardholderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cardholder not found for id=" + id));
        return DtoMapper.toCardholderResponse(cardholder);
    }

    @Transactional
    public CardholderResponse updateCardholder(Long id, UpdateCardholderRequest request) {
        Cardholder cardholder = cardholderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cardholder not found for id=" + id));
        String normalizedIcNo = request.icNo().trim();
        String normalizedEmail = normalizeEmail(request.email());
        ensureUniqueForUpdate(id, normalizedIcNo, normalizedEmail);

        cardholder.setName(request.name().trim());
        cardholder.setIcNo(normalizedIcNo);
        cardholder.setEmail(normalizedEmail);
        cardholder.setPhone(request.phone().trim());
        return DtoMapper.toCardholderResponse(cardholderRepository.save(cardholder));
    }

    @Transactional
    public void deleteCardholder(Long id) {
        if (!cardholderRepository.existsById(id)) {
            throw new NotFoundException("Cardholder not found for id=" + id);
        }
        if (cardRepository.existsByCardholderId(id)) {
            throw new BadRequestException("Cannot delete cardholder with existing cards");
        }
        cardholderRepository.deleteById(id);
    }

    private void ensureUniqueForCreate(String icNo, String email) {
        if (cardholderRepository.existsByIcNo(icNo)) {
            throw new ConflictException("Cardholder icNo already exists");
        }
        if (cardholderRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Cardholder email already exists");
        }
    }

    private void ensureUniqueForUpdate(Long id, String icNo, String email) {
        if (cardholderRepository.existsByIcNoAndIdNot(icNo, id)) {
            throw new ConflictException("Cardholder icNo already exists");
        }
        if (cardholderRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("Cardholder email already exists");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
