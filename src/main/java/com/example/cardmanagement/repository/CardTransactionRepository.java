package com.example.cardmanagement.repository;

import com.example.cardmanagement.entity.CardTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardTransactionRepository extends JpaRepository<CardTransaction, Long> {
    Page<CardTransaction> findByCardId(Long cardId, Pageable pageable);
    boolean existsByCardId(Long cardId);
}
