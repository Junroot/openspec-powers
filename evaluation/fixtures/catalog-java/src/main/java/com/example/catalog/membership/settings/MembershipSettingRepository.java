package com.example.catalog.membership.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipSettingRepository extends JpaRepository<MembershipSetting, Long> {

    List<MembershipSetting> findByStatus(String status);

    long countByStatus(String status);
}
