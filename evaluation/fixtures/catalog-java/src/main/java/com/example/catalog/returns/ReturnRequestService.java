package com.example.catalog.returns;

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
public class ReturnRequestService {

    private final ReturnRequestRepository returnRequestRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public ReturnRequestService(ReturnRequestRepository returnRequestRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.returnRequestRepository = returnRequestRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public ReturnRequestResponse create(ReturnRequestRequest request) {
        return ReturnRequestResponse.from(returnRequestRepository.save(new ReturnRequest(request.channel(), request.customerId(), request.reference())));
    }

    @Transactional(readOnly = true)
    public ReturnRequestResponse get(long id) {
        return ReturnRequestResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ReturnRequestResponse> list() {
        return returnRequestRepository.findAll().stream().map(ReturnRequestResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<ReturnRequest> old = returnRequestRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        returnRequestRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(83);
    }

    @Transactional(readOnly = true)
    public ReturnRequestBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new ReturnRequestBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private ReturnRequest find(long id) {
        return returnRequestRepository.findById(id).orElseThrow(() -> new NotFoundException("ReturnRequest", id));
    }
}
