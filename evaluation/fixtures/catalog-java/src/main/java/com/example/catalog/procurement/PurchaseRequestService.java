package com.example.catalog.procurement;

import com.example.catalog.category.Category;
import com.example.catalog.category.CategoryRepository;
import com.example.catalog.category.CategoryService;
import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PurchaseRequestService {

    private final PurchaseRequestRepository purchaseRequestRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public PurchaseRequestService(PurchaseRequestRepository purchaseRequestRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.purchaseRequestRepository = purchaseRequestRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public PurchaseRequestResponse create(PurchaseRequestRequest request) {
        return PurchaseRequestResponse.from(purchaseRequestRepository.save(new PurchaseRequest(request.note(), request.points(), request.amountCents())));
    }

    @Transactional(readOnly = true)
    public PurchaseRequestResponse get(long id) {
        return PurchaseRequestResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PurchaseRequestResponse> list() {
        return purchaseRequestRepository.findAll().stream().map(PurchaseRequestResponse::from).toList();
    }

    @Transactional
    public PurchaseRequestResponse close(long id) {
        PurchaseRequest value = find(id);
        value.close();
        return PurchaseRequestResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<PurchaseRequestResponse> byStatus(String status) {
        return purchaseRequestRepository.findByStatus(status).stream().map(PurchaseRequestResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(78));
        int closed = 0;
        for (PurchaseRequest value : purchaseRequestRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    @Transactional(readOnly = true)
    public PurchaseRequestBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new PurchaseRequestBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private PurchaseRequest find(long id) {
        return purchaseRequestRepository.findById(id).orElseThrow(() -> new NotFoundException("PurchaseRequest", id));
    }
}
