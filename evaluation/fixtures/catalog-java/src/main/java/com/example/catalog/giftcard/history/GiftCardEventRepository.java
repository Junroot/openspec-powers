package com.example.catalog.giftcard.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GiftCardEventRepository extends JpaRepository<GiftCardEvent, Long> {

    List<GiftCardEvent> findByStatus(String status);

    long countByStatus(String status);
}
