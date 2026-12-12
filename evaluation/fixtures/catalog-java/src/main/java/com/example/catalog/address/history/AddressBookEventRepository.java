package com.example.catalog.address.history;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressBookEventRepository extends JpaRepository<AddressBookEvent, Long> {

    List<AddressBookEvent> findByStatus(String status);

    long countByStatus(String status);
}
