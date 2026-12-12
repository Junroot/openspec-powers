package com.example.catalog.address;

import com.example.catalog.category.Category;
import com.example.catalog.category.CategoryRepository;
import com.example.catalog.category.CategoryService;
import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddressBookService {

    private final AddressBookRepository addressBookRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public AddressBookService(AddressBookRepository addressBookRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.addressBookRepository = addressBookRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public AddressBookResponse create(AddressBookRequest request) {
        return AddressBookResponse.from(addressBookRepository.save(new AddressBook(request.note(), request.quantity(), request.label(), request.priority(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public AddressBookResponse get(long id) {
        return AddressBookResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<AddressBookResponse> list() {
        return addressBookRepository.findAll().stream().map(AddressBookResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AddressBookResponse> recent(int limit) {
        return addressBookRepository.findAll().stream()
                .sorted(Comparator.comparing(AddressBook::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(AddressBookResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(88));
        return (int) addressBookRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    @Transactional(readOnly = true)
    public AddressBookBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new AddressBookBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private AddressBook find(long id) {
        return addressBookRepository.findById(id).orElseThrow(() -> new NotFoundException("AddressBook", id));
    }
}
