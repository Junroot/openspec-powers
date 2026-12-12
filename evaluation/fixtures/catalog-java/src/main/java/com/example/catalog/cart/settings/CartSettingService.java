package com.example.catalog.cart.settings;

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
public class CartSettingService {

    private final CartSettingRepository cartSettingRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public CartSettingService(CartSettingRepository cartSettingRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.cartSettingRepository = cartSettingRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public CartSettingResponse create(CartSettingRequest request) {
        return CartSettingResponse.from(cartSettingRepository.save(new CartSetting(request.points(), request.channel(), request.customerId())));
    }

    @Transactional(readOnly = true)
    public CartSettingResponse get(long id) {
        return CartSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<CartSettingResponse> list() {
        return cartSettingRepository.findAll().stream().map(CartSettingResponse::from).toList();
    }

    @Transactional
    public CartSettingResponse close(long id) {
        CartSetting value = find(id);
        value.close();
        return CartSettingResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<CartSettingResponse> byStatus(String status) {
        return cartSettingRepository.findByStatus(status).stream().map(CartSettingResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(24));
        int closed = 0;
        for (CartSetting value : cartSettingRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    @Transactional(readOnly = true)
    public CartSettingBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new CartSettingBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private CartSetting find(long id) {
        return cartSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("CartSetting", id));
    }
}
