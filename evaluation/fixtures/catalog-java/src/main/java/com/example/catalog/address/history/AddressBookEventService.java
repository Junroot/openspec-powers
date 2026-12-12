package com.example.catalog.address.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddressBookEventService {

    private final AddressBookEventRepository addressBookEventRepository;

    public AddressBookEventService(AddressBookEventRepository addressBookEventRepository) {
        this.addressBookEventRepository = addressBookEventRepository;
    }

    @Transactional
    public AddressBookEventResponse create(AddressBookEventRequest request) {
        return AddressBookEventResponse.from(addressBookEventRepository.save(new AddressBookEvent(request.label(), request.priority(), request.attempts(), request.source())));
    }

    @Transactional(readOnly = true)
    public AddressBookEventResponse get(long id) {
        return AddressBookEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<AddressBookEventResponse> list() {
        return addressBookEventRepository.findAll().stream().map(AddressBookEventResponse::from).toList();
    }

    @Transactional
    public AddressBookEventResponse close(long id) {
        AddressBookEvent value = find(id);
        value.close();
        return AddressBookEventResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<AddressBookEventResponse> byStatus(String status) {
        return addressBookEventRepository.findByStatus(status).stream().map(AddressBookEventResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(144));
        int closed = 0;
        for (AddressBookEvent value : addressBookEventRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private AddressBookEvent find(long id) {
        return addressBookEventRepository.findById(id).orElseThrow(() -> new NotFoundException("AddressBookEvent", id));
    }
}
