package com.example.catalog.referral;

import com.example.catalog.category.Category;
import com.example.catalog.category.CategoryRepository;
import com.example.catalog.category.CategoryService;
import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReferralService {

    private final ReferralRepository referralRepository;
    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public ReferralService(ReferralRepository referralRepository, ItemRepository itemRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.referralRepository = referralRepository;
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public ReferralResponse create(ReferralRequest request) {
        return ReferralResponse.from(referralRepository.save(new Referral(request.title(), request.rating(), request.label(), request.priority(), request.attempts(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public ReferralResponse get(long id) {
        return ReferralResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ReferralResponse> list() {
        return referralRepository.findAll().stream().map(ReferralResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return referralRepository.findAll().stream()
                .collect(Collectors.groupingBy(Referral::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) referralRepository.countByStatus("OPEN");
    }

    @Transactional
    public ReferralResponse recordEvent(String payload) {
        return ReferralResponse.from(referralRepository.save(Referral.fromEvent(payload)));
    }

    @Transactional(readOnly = true)
    public ReferralItemView itemView(long id) {
        Referral value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new ReferralItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public ReferralBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new ReferralBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private Referral find(long id) {
        return referralRepository.findById(id).orElseThrow(() -> new NotFoundException("Referral", id));
    }
}
