package com.example.catalog.media.settings;

import com.example.catalog.category.Category;
import com.example.catalog.category.CategoryRepository;
import com.example.catalog.category.CategoryService;
import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MediaAssetSettingService {

    private final MediaAssetSettingRepository mediaAssetSettingRepository;
    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    public MediaAssetSettingService(MediaAssetSettingRepository mediaAssetSettingRepository, ItemRepository itemRepository, CategoryRepository categoryRepository, CategoryService categoryService) {
        this.mediaAssetSettingRepository = mediaAssetSettingRepository;
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public MediaAssetSettingResponse create(MediaAssetSettingRequest request) {
        return MediaAssetSettingResponse.from(mediaAssetSettingRepository.save(new MediaAssetSetting(request.label(), request.priority(), request.reason(), request.customerId(), request.weightGrams(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public MediaAssetSettingResponse get(long id) {
        return MediaAssetSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<MediaAssetSettingResponse> list() {
        return mediaAssetSettingRepository.findAll().stream().map(MediaAssetSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MediaAssetSettingResponse> recent(int limit) {
        return mediaAssetSettingRepository.findAll().stream()
                .sorted(Comparator.comparing(MediaAssetSetting::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(MediaAssetSettingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(118));
        return (int) mediaAssetSettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    @Transactional(readOnly = true)
    public MediaAssetSettingItemView itemView(long id) {
        MediaAssetSetting value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new MediaAssetSettingItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public MediaAssetSettingBadge badge(long categoryId) {
        String categoryName = categoryRepository.findById(categoryId)
                .map(Category::getName)
                .orElseThrow(() -> new NotFoundException("Category", categoryId));
        return new MediaAssetSettingBadge(categoryId, categoryName, categoryService.discountPercent(categoryId));
    }

    private MediaAssetSetting find(long id) {
        return mediaAssetSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("MediaAssetSetting", id));
    }
}
