package com.example.catalog.giftcard;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GiftCardRepository extends JpaRepository<GiftCard, Long> {

    List<GiftCard> findByStatus(String status);

    long countByStatus(String status);
}
