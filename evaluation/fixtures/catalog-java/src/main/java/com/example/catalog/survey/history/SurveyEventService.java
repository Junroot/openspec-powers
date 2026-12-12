package com.example.catalog.survey.history;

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
public class SurveyEventService {

    private final SurveyEventRepository surveyEventRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public SurveyEventService(SurveyEventRepository surveyEventRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.surveyEventRepository = surveyEventRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public SurveyEventResponse create(SurveyEventRequest request) {
        return SurveyEventResponse.from(surveyEventRepository.save(new SurveyEvent(request.note(), request.quantity(), request.priority(), request.active(), request.locale(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public SurveyEventResponse get(long id) {
        return SurveyEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<SurveyEventResponse> list() {
        return surveyEventRepository.findAll().stream().map(SurveyEventResponse::from).toList();
    }

    @Transactional
    public SurveyEventResponse close(long id) {
        SurveyEvent value = find(id);
        value.close();
        return SurveyEventResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<SurveyEventResponse> byStatus(String status) {
        return surveyEventRepository.findByStatus(status).stream().map(SurveyEventResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(149));
        int closed = 0;
        for (SurveyEvent value : surveyEventRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    @Transactional(readOnly = true)
    public SurveyEventItemView itemView(long id) {
        SurveyEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new SurveyEventItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public SurveyEventPriceView priceView(long id) {
        SurveyEvent value = find(id);
        if (value.getItemId() == null) {
            return new SurveyEventPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new SurveyEventPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private SurveyEvent find(long id) {
        return surveyEventRepository.findById(id).orElseThrow(() -> new NotFoundException("SurveyEvent", id));
    }
}
