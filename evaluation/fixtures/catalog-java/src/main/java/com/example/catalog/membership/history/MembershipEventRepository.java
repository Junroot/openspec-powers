package com.example.catalog.membership.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipEventRepository extends JpaRepository<MembershipEvent, Long> {

    List<MembershipEvent> findByStatus(String status);

    long countByStatus(String status);
}
