package com.example.catalog.search.settings;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchQuerySettingService {

    private final SearchQuerySettingRepository searchQuerySettingRepository;
    private final ItemRepository itemRepository;

    public SearchQuerySettingService(SearchQuerySettingRepository searchQuerySettingRepository, ItemRepository itemRepository) {
        this.searchQuerySettingRepository = searchQuerySettingRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public SearchQuerySettingResponse create(SearchQuerySettingRequest request) {
        return SearchQuerySettingResponse.from(searchQuerySettingRepository.save(new SearchQuerySetting(request.rating(), request.region(), request.source(), request.weightGrams(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public SearchQuerySettingResponse get(long id) {
        return SearchQuerySettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<SearchQuerySettingResponse> list() {
        return searchQuerySettingRepository.findAll().stream().map(SearchQuerySettingResponse::from).toList();
    }

    @Transactional
    public SearchQuerySettingResponse close(long id) {
        SearchQuerySetting value = find(id);
        value.close();
        return SearchQuerySettingResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<SearchQuerySettingResponse> byStatus(String status) {
        return searchQuerySettingRepository.findByStatus(status).stream().map(SearchQuerySettingResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(120));
        int closed = 0;
        for (SearchQuerySetting value : searchQuerySettingRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    @Transactional(readOnly = true)
    public SearchQuerySettingItemView itemView(long id) {
        SearchQuerySetting value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new SearchQuerySettingItemView(id, value.getItemId(), itemName);
    }

    private SearchQuerySetting find(long id) {
        return searchQuerySettingRepository.findById(id).orElseThrow(() -> new NotFoundException("SearchQuerySetting", id));
    }
}
