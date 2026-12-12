package com.example.catalog.search;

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
public class SearchQueryService {

    private final SearchQueryRepository searchQueryRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public SearchQueryService(SearchQueryRepository searchQueryRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.searchQueryRepository = searchQueryRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public SearchQueryResponse create(SearchQueryRequest request) {
        return SearchQueryResponse.from(searchQueryRepository.save(new SearchQuery(request.note(), request.label(), request.active(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public SearchQueryResponse get(long id) {
        return SearchQueryResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<SearchQueryResponse> list() {
        return searchQueryRepository.findAll().stream().map(SearchQueryResponse::from).toList();
    }

    @Transactional
    public SearchQueryResponse close(long id) {
        SearchQuery value = find(id);
        value.close();
        return SearchQueryResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<SearchQueryResponse> byStatus(String status) {
        return searchQueryRepository.findByStatus(status).stream().map(SearchQueryResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(63));
        int closed = 0;
        for (SearchQuery value : searchQueryRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    @Transactional(readOnly = true)
    public SearchQueryItemView itemView(long id) {
        SearchQuery value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new SearchQueryItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public SearchQueryPriceView priceView(long id) {
        SearchQuery value = find(id);
        if (value.getItemId() == null) {
            return new SearchQueryPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new SearchQueryPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private SearchQuery find(long id) {
        return searchQueryRepository.findById(id).orElseThrow(() -> new NotFoundException("SearchQuery", id));
    }
}
