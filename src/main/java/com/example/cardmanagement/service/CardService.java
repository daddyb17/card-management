package com.example.cardmanagement.service;

import com.example.cardmanagement.client.BinLookupClient;
import com.example.cardmanagement.dto.CardBinInfoResponse;
import com.example.cardmanagement.dto.CardResponse;
import com.example.cardmanagement.dto.ExternalBinInfo;
import com.example.cardmanagement.dto.IssueCardRequest;
import com.example.cardmanagement.dto.PagedResponse;
import com.example.cardmanagement.dto.UpdateCardRequest;
import com.example.cardmanagement.dto.UpdateCardStatusRequest;
import com.example.cardmanagement.entity.Card;
import com.example.cardmanagement.entity.CardStatus;
import com.example.cardmanagement.entity.Cardholder;
import com.example.cardmanagement.exception.BadRequestException;
import com.example.cardmanagement.exception.NotFoundException;
import com.example.cardmanagement.mapper.DtoMapper;
import com.example.cardmanagement.repository.CardRepository;
import com.example.cardmanagement.repository.CardTransactionRepository;
import com.example.cardmanagement.repository.CardholderRepository;
import com.example.cardmanagement.util.PanUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CardService {
    private static final int FIXED_PAGE_SIZE = 10;

    private final CardRepository cardRepository;
    private final CardholderRepository cardholderRepository;
    private final CardTransactionRepository cardTransactionRepository;
    private final BinLookupClient binLookupClient;

    @Transactional
    public CardResponse issueCard(IssueCardRequest request) {
        Cardholder cardholder = cardholderRepository.findById(request.cardholderId())
                .orElseThrow(() -> new NotFoundException("Cardholder not found for id=" + request.cardholderId()));

        Card card = Card.builder()
                .cardholder(cardholder)
                .maskedPan(PanUtil.maskPan(request.pan()))
                .bin(PanUtil.extractBin(request.pan()))
                .status(CardStatus.ACTIVE)
                .cardType(request.cardType())
                .build();

        return DtoMapper.toCardResponse(cardRepository.save(card));
    }

    @Transactional
    public CardResponse updateCardStatus(Long cardId, UpdateCardStatusRequest request) {
        Card card = getCardEntity(cardId);
        card.setStatus(request.status());
        return DtoMapper.toCardResponse(cardRepository.save(card));
    }

    @Transactional(readOnly = true)
    public CardResponse getCard(Long cardId) {
        return DtoMapper.toCardResponse(getCardEntity(cardId));
    }

    @Transactional
    public CardResponse updateCard(Long cardId, UpdateCardRequest request) {
        if (request.cardType() == null && request.status() == null) {
            throw new BadRequestException("At least one field (cardType/status) must be provided");
        }
        Card card = getCardEntity(cardId);
        if (request.cardType() != null) {
            card.setCardType(request.cardType());
        }
        if (request.status() != null) {
            card.setStatus(request.status());
        }
        return DtoMapper.toCardResponse(cardRepository.save(card));
    }

    @Transactional
    public void deleteCard(Long cardId) {
        if (!cardRepository.existsById(cardId)) {
            throw new NotFoundException("Card not found for id=" + cardId);
        }
        if (cardTransactionRepository.existsByCardId(cardId)) {
            throw new BadRequestException("Cannot delete card with existing transactions");
        }
        cardRepository.deleteById(cardId);
    }

    @Transactional(readOnly = true)
    public PagedResponse<CardResponse> listCards(int page, int ignoredSize) {
        int safePage = Math.max(page, 0);
        PageRequest pageable = PageRequest.of(safePage, FIXED_PAGE_SIZE, Sort.by(Sort.Direction.DESC, "id"));
        Page<CardResponse> mapped = cardRepository.findAll(pageable).map(DtoMapper::toCardResponse);
        return new PagedResponse<>(
                mapped.getContent(),
                mapped.getNumber(),
                FIXED_PAGE_SIZE,
                mapped.getTotalElements(),
                mapped.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public CardBinInfoResponse getCardBinInfo(Long cardId) {
        Card card = getCardEntity(cardId);
        ExternalBinInfo binInfo = binLookupClient.lookupBin(card.getBin());
        return new CardBinInfoResponse(DtoMapper.toCardResponse(card), binInfo);
    }

    private Card getCardEntity(Long cardId) {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found for id=" + cardId));
    }
}
