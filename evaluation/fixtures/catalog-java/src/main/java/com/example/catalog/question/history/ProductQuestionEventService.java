package com.example.catalog.question.history;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductQuestionEventService {

    private final ProductQuestionEventRepository productQuestionEventRepository;
    private final ItemRepository itemRepository;

    public ProductQuestionEventService(ProductQuestionEventRepository productQuestionEventRepository, ItemRepository itemRepository) {
        this.productQuestionEventRepository = productQuestionEventRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public ProductQuestionEventResponse create(ProductQuestionEventRequest request) {
        return ProductQuestionEventResponse.from(productQuestionEventRepository.save(new ProductQuestionEvent(request.title(), request.quantity(), request.priority(), request.source(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public ProductQuestionEventResponse get(long id) {
        return ProductQuestionEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ProductQuestionEventResponse> list() {
        return productQuestionEventRepository.findAll().stream().map(ProductQuestionEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return productQuestionEventRepository.findAll().stream()
                .collect(Collectors.groupingBy(ProductQuestionEvent::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) productQuestionEventRepository.countByStatus("OPEN");
    }

    @Transactional
    public ProductQuestionEventResponse recordEvent(String payload) {
        return ProductQuestionEventResponse.from(productQuestionEventRepository.save(ProductQuestionEvent.fromEvent(payload)));
    }

    @Transactional(readOnly = true)
    public ProductQuestionEventItemView itemView(long id) {
        ProductQuestionEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new ProductQuestionEventItemView(id, value.getItemId(), itemName);
    }

    private ProductQuestionEvent find(long id) {
        return productQuestionEventRepository.findById(id).orElseThrow(() -> new NotFoundException("ProductQuestionEvent", id));
    }
}
