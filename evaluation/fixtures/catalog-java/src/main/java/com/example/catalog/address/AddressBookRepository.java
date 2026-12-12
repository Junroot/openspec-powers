package com.example.catalog.address;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressBookRepository extends JpaRepository<AddressBook, Long> {

    List<AddressBook> findByStatus(String status);

    long countByStatus(String status);
}
