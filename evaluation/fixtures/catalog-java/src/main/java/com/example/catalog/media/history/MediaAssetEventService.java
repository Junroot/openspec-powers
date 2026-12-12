package com.example.catalog.media.history;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MediaAssetEventService {

    private final MediaAssetEventRepository mediaAssetEventRepository;
    private final ItemRepository itemRepository;

    public MediaAssetEventService(MediaAssetEventRepository mediaAssetEventRepository, ItemRepository itemRepository) {
        this.mediaAssetEventRepository = mediaAssetEventRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public MediaAssetEventResponse create(MediaAssetEventRequest request) {
        return MediaAssetEventResponse.from(mediaAssetEventRepository.save(new MediaAssetEvent(request.quantity(), request.priority(), request.reference(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public MediaAssetEventResponse get(long id) {
        return MediaAssetEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<MediaAssetEventResponse> list() {
        return mediaAssetEventRepository.findAll().stream().map(MediaAssetEventResponse::from).toList();
    }

    @Transactional
    public MediaAssetEventResponse close(long id) {
        MediaAssetEvent value = find(id);
        value.close();
        return MediaAssetEventResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<MediaAssetEventResponse> byStatus(String status) {
        return mediaAssetEventRepository.findByStatus(status).stream().map(MediaAssetEventResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(69));
        int closed = 0;
        for (MediaAssetEvent value : mediaAssetEventRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    @Transactional(readOnly = true)
    public MediaAssetEventItemView itemView(long id) {
        MediaAssetEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new MediaAssetEventItemView(id, value.getItemId(), itemName);
    }

    private MediaAssetEvent find(long id) {
        return mediaAssetEventRepository.findById(id).orElseThrow(() -> new NotFoundException("MediaAssetEvent", id));
    }
}
