package com.example.catalog.search.history;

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
public class SearchQueryEventService {

    private final SearchQueryEventRepository searchQueryEventRepository;
    private final ItemRepository itemRepository;

    public SearchQueryEventService(SearchQueryEventRepository searchQueryEventRepository, ItemRepository itemRepository) {
        this.searchQueryEventRepository = searchQueryEventRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public SearchQueryEventResponse create(SearchQueryEventRequest request) {
        return SearchQueryEventResponse.from(searchQueryEventRepository.save(new SearchQueryEvent(request.rating(), request.label(), request.channel(), request.amountCents(), request.active(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public SearchQueryEventResponse get(long id) {
        return SearchQueryEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<SearchQueryEventResponse> list() {
        return searchQueryEventRepository.findAll().stream().map(SearchQueryEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<SearchQueryEventResponse> recent(int limit) {
        return searchQueryEventRepository.findAll().stream()
                .sorted(Comparator.comparing(SearchQueryEvent::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(SearchQueryEventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(18));
        return (int) searchQueryEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    @Transactional(readOnly = true)
    public SearchQueryEventItemView itemView(long id) {
        SearchQueryEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new SearchQueryEventItemView(id, value.getItemId(), itemName);
    }

    private SearchQueryEvent find(long id) {
        return searchQueryEventRepository.findById(id).orElseThrow(() -> new NotFoundException("SearchQueryEvent", id));
    }
}
