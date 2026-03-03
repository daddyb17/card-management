package com.example.cardmanagement.mapper;

import com.example.cardmanagement.dto.CardResponse;
import com.example.cardmanagement.dto.CardholderResponse;
import com.example.cardmanagement.dto.TransactionResponse;
import com.example.cardmanagement.entity.Card;
import com.example.cardmanagement.entity.CardTransaction;
import com.example.cardmanagement.entity.Cardholder;

public final class DtoMapper {
    private DtoMapper() {
    }

    public static CardholderResponse toCardholderResponse(Cardholder cardholder) {
        return new CardholderResponse(
                cardholder.getId(),
                cardholder.getName(),
                cardholder.getIcNo(),
                cardholder.getEmail(),
                cardholder.getPhone(),
                cardholder.getCreatedAt()
        );
    }

    public static CardResponse toCardResponse(Card card) {
        return new CardResponse(
                card.getId(),
                card.getCardholder().getId(),
                card.getMaskedPan(),
                card.getStatus(),
                card.getCardType(),
                card.getCreatedAt(),
                card.getUpdatedAt()
        );
    }

    public static TransactionResponse toTransactionResponse(CardTransaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getCard().getId(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getMerchantName(),
                transaction.getTxnTime()
        );
    }
}
