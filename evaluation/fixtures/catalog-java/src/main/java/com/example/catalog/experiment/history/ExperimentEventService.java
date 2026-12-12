package com.example.catalog.experiment.history;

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
public class ExperimentEventService {

    private final ExperimentEventRepository experimentEventRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public ExperimentEventService(ExperimentEventRepository experimentEventRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.experimentEventRepository = experimentEventRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public ExperimentEventResponse create(ExperimentEventRequest request) {
        return ExperimentEventResponse.from(experimentEventRepository.save(new ExperimentEvent(request.title(), request.rating(), request.label(), request.locale(), request.attempts())));
    }

    @Transactional(readOnly = true)
    public ExperimentEventResponse get(long id) {
        return ExperimentEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ExperimentEventResponse> list() {
        return experimentEventRepository.findAll().stream().map(ExperimentEventResponse::from).toList();
    }

    @Transactional
    public ExperimentEventResponse close(long id) {
        ExperimentEvent value = find(id);
        value.close();
        return ExperimentEventResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<ExperimentEventResponse> byStatus(String status) {
        return experimentEventRepository.findByStatus(status).stream().map(ExperimentEventResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(142));
        int closed = 0;
        for (ExperimentEvent value : experimentEventRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    @Transactional(readOnly = true)
    public ExperimentEventBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new ExperimentEventBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private ExperimentEvent find(long id) {
        return experimentEventRepository.findById(id).orElseThrow(() -> new NotFoundException("ExperimentEvent", id));
    }
}
