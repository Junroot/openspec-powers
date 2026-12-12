package com.example.catalog.localization.settings;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TranslationSettingService {

    private final TranslationSettingRepository translationSettingRepository;
    private final ItemRepository itemRepository;

    public TranslationSettingService(TranslationSettingRepository translationSettingRepository, ItemRepository itemRepository) {
        this.translationSettingRepository = translationSettingRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public TranslationSettingResponse create(TranslationSettingRequest request) {
        return TranslationSettingResponse.from(translationSettingRepository.save(new TranslationSetting(request.points(), request.quantity(), request.source(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public TranslationSettingResponse get(long id) {
        return TranslationSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<TranslationSettingResponse> list() {
        return translationSettingRepository.findAll().stream().map(TranslationSettingResponse::from).toList();
    }

    @Transactional
    public TranslationSettingResponse close(long id) {
        TranslationSetting value = find(id);
        value.close();
        return TranslationSettingResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<TranslationSettingResponse> byStatus(String status) {
        return translationSettingRepository.findByStatus(status).stream().map(TranslationSettingResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(36));
        int closed = 0;
        for (TranslationSetting value : translationSettingRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    @Transactional(readOnly = true)
    public TranslationSettingItemView itemView(long id) {
        TranslationSetting value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new TranslationSettingItemView(id, value.getItemId(), itemName);
    }

    private TranslationSetting find(long id) {
        return translationSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("TranslationSetting", id));
    }
}
