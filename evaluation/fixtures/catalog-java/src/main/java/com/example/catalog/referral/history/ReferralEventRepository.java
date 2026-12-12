package com.example.catalog.referral.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReferralEventRepository extends JpaRepository<ReferralEvent, Long> {

    List<ReferralEvent> findByStatus(String status);

    long countByStatus(String status);
}
