package com.example.cardmanagement.repository;

import com.example.cardmanagement.entity.Cardholder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardholderRepository extends JpaRepository<Cardholder, Long> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByIcNo(String icNo);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    boolean existsByIcNoAndIdNot(String icNo, Long id);
}
