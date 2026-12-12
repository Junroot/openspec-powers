package com.example.catalog.address;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/addresses")
public class AddressBookController {

    private final AddressBookService addressBookService;

    public AddressBookController(AddressBookService addressBookService) {
        this.addressBookService = addressBookService;
    }

    @GetMapping
    public List<AddressBookResponse> list() {
        return addressBookService.list();
    }

    @GetMapping("/{id}")
    public AddressBookResponse get(@PathVariable long id) {
        return addressBookService.get(id);
    }

    @PostMapping
    public AddressBookResponse create(@RequestBody AddressBookRequest request) {
        return addressBookService.create(request);
    }

    @GetMapping("/recent")
    public List<AddressBookResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return addressBookService.recent(limit);
    }

    @GetMapping("/badges/{categoryId}")
    public AddressBookBadge badge(@PathVariable long categoryId) {
        return addressBookService.badge(categoryId);
    }
}
