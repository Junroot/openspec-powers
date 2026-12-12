package com.example.catalog.media.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MediaAssetEventRepository extends JpaRepository<MediaAssetEvent, Long> {

    List<MediaAssetEvent> findByStatus(String status);

    long countByStatus(String status);
}
