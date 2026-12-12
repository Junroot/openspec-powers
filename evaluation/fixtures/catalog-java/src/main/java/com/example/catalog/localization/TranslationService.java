package com.example.catalog.localization;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TranslationService {

    private final TranslationRepository translationRepository;
    private final ItemRepository itemRepository;

    public TranslationService(TranslationRepository translationRepository, ItemRepository itemRepository) {
        this.translationRepository = translationRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public TranslationResponse create(TranslationRequest request) {
        return TranslationResponse.from(translationRepository.save(new Translation(request.quantity(), request.label(), request.priority(), request.amountCents(), request.active(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public TranslationResponse get(long id) {
        return TranslationResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<TranslationResponse> list() {
        return translationRepository.findAll().stream().map(TranslationResponse::from).toList();
    }

    @Transactional
    public TranslationResponse close(long id) {
        Translation value = find(id);
        value.close();
        return TranslationResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<TranslationResponse> byStatus(String status) {
        return translationRepository.findByStatus(status).stream().map(TranslationResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(38));
        int closed = 0;
        for (Translation value : translationRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    @Transactional(readOnly = true)
    public TranslationItemView itemView(long id) {
        Translation value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new TranslationItemView(id, value.getItemId(), itemName);
    }

    private Translation find(long id) {
        return translationRepository.findById(id).orElseThrow(() -> new NotFoundException("Translation", id));
    }
}
