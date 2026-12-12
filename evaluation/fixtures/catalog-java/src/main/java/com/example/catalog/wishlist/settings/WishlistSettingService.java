package com.example.catalog.wishlist.settings;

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
public class WishlistSettingService {

    private final WishlistSettingRepository wishlistSettingRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public WishlistSettingService(WishlistSettingRepository wishlistSettingRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.wishlistSettingRepository = wishlistSettingRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public WishlistSettingResponse create(WishlistSettingRequest request) {
        return WishlistSettingResponse.from(wishlistSettingRepository.save(new WishlistSetting(request.priority(), request.reason(), request.reference(), request.source(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public WishlistSettingResponse get(long id) {
        return WishlistSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<WishlistSettingResponse> list() {
        return wishlistSettingRepository.findAll().stream().map(WishlistSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return wishlistSettingRepository.findAll().stream()
                .collect(Collectors.groupingBy(WishlistSetting::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) wishlistSettingRepository.countByStatus("OPEN");
    }

    @Transactional
    public WishlistSettingResponse recordEvent(String payload) {
        return WishlistSettingResponse.from(wishlistSettingRepository.save(WishlistSetting.fromEvent(payload)));
    }

    @Transactional(readOnly = true)
    public WishlistSettingBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new WishlistSettingBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private WishlistSetting find(long id) {
        return wishlistSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("WishlistSetting", id));
    }
}
