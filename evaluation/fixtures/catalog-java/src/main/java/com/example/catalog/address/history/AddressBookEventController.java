package com.example.catalog.address.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/addresses/history")
public class AddressBookEventController {

    private final AddressBookEventService addressBookEventService;
    private final AddressBookEventMaintenance addressBookEventMaintenance;

    public AddressBookEventController(AddressBookEventService addressBookEventService, AddressBookEventMaintenance addressBookEventMaintenance) {
        this.addressBookEventService = addressBookEventService;
        this.addressBookEventMaintenance = addressBookEventMaintenance;
    }

    @GetMapping
    public List<AddressBookEventResponse> list() {
        return addressBookEventService.list();
    }

    @GetMapping("/{id}")
    public AddressBookEventResponse get(@PathVariable long id) {
        return addressBookEventService.get(id);
    }

    @PostMapping
    public AddressBookEventResponse create(@RequestBody AddressBookEventRequest request) {
        return addressBookEventService.create(request);
    }

    @PatchMapping("/{id}/close")
    public AddressBookEventResponse close(@PathVariable long id) {
        return addressBookEventService.close(id);
    }

    @GetMapping("/by-status")
    public List<AddressBookEventResponse> byStatus(@RequestParam String status) {
        return addressBookEventService.byStatus(status);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return addressBookEventMaintenance.expireStale(days);
    }
}
