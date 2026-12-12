package com.example.catalog.membership;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipRepository extends JpaRepository<Membership, Long> {

    List<Membership> findByStatus(String status);

    long countByStatus(String status);
}
