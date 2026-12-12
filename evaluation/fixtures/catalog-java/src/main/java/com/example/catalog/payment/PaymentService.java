package com.example.catalog.payment;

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
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public PaymentService(PaymentRepository paymentRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.paymentRepository = paymentRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public PaymentResponse create(PaymentRequest request) {
        return PaymentResponse.from(paymentRepository.save(new Payment(request.note(), request.reason(), request.amountCents(), request.active())));
    }

    @Transactional(readOnly = true)
    public PaymentResponse get(long id) {
        return PaymentResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> list() {
        return paymentRepository.findAll().stream().map(PaymentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> recent(int limit) {
        return paymentRepository.findAll().stream()
                .sorted(Comparator.comparing(Payment::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(PaymentResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(122));
        return (int) paymentRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    @Transactional(readOnly = true)
    public PaymentBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new PaymentBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private Payment find(long id) {
        return paymentRepository.findById(id).orElseThrow(() -> new NotFoundException("Payment", id));
    }
}
