package com.example.catalog.question;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import com.example.catalog.pricing.ShelfPriceCalculator;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductQuestionService {

    private final ProductQuestionRepository productQuestionRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public ProductQuestionService(ProductQuestionRepository productQuestionRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.productQuestionRepository = productQuestionRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public ProductQuestionResponse create(ProductQuestionRequest request) {
        return ProductQuestionResponse.from(productQuestionRepository.save(new ProductQuestion(request.note(), request.rating(), request.quantity(), request.active(), request.reference(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public ProductQuestionResponse get(long id) {
        return ProductQuestionResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ProductQuestionResponse> list() {
        return productQuestionRepository.findAll().stream().map(ProductQuestionResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<ProductQuestion> old = productQuestionRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        productQuestionRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(165);
    }

    @Transactional(readOnly = true)
    public ProductQuestionItemView itemView(long id) {
        ProductQuestion value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new ProductQuestionItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public ProductQuestionPriceView priceView(long id) {
        ProductQuestion value = find(id);
        if (value.getItemId() == null) {
            return new ProductQuestionPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new ProductQuestionPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private ProductQuestion find(long id) {
        return productQuestionRepository.findById(id).orElseThrow(() -> new NotFoundException("ProductQuestion", id));
    }
}
