package com.example.catalog.alert;

import com.example.catalog.category.Category;
import com.example.catalog.category.CategoryRepository;
import com.example.catalog.category.CategoryService;
import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockAlertService {

    private final StockAlertRepository stockAlertRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public StockAlertService(StockAlertRepository stockAlertRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.stockAlertRepository = stockAlertRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public StockAlertResponse create(StockAlertRequest request) {
        return StockAlertResponse.from(stockAlertRepository.save(new StockAlert(request.rating(), request.points(), request.source())));
    }

    @Transactional(readOnly = true)
    public StockAlertResponse get(long id) {
        return StockAlertResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<StockAlertResponse> list() {
        return stockAlertRepository.findAll().stream().map(StockAlertResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return stockAlertRepository.findAll().stream()
                .collect(Collectors.groupingBy(StockAlert::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) stockAlertRepository.countByStatus("OPEN");
    }

    @Transactional
    public StockAlertResponse recordEvent(String payload) {
        return StockAlertResponse.from(stockAlertRepository.save(StockAlert.fromEvent(payload)));
    }

    @Transactional(readOnly = true)
    public StockAlertBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new StockAlertBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private StockAlert find(long id) {
        return stockAlertRepository.findById(id).orElseThrow(() -> new NotFoundException("StockAlert", id));
    }
}
