package com.example.catalog.search.settings;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SearchQuerySettingRepository extends JpaRepository<SearchQuerySetting, Long> {

    List<SearchQuerySetting> findByStatus(String status);

    long countByStatus(String status);
}
