package com.example.catalog.media;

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
public class MediaAssetService {

    private final MediaAssetRepository mediaAssetRepository;
    private final ItemRepository itemRepository;

    public MediaAssetService(MediaAssetRepository mediaAssetRepository, ItemRepository itemRepository) {
        this.mediaAssetRepository = mediaAssetRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public MediaAssetResponse create(MediaAssetRequest request) {
        return MediaAssetResponse.from(mediaAssetRepository.save(new MediaAsset(request.note(), request.channel(), request.reason(), request.reference(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public MediaAssetResponse get(long id) {
        return MediaAssetResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<MediaAssetResponse> list() {
        return mediaAssetRepository.findAll().stream().map(MediaAssetResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MediaAssetResponse> recent(int limit) {
        return mediaAssetRepository.findAll().stream()
                .sorted(Comparator.comparing(MediaAsset::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(MediaAssetResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(117));
        return (int) mediaAssetRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    @Transactional(readOnly = true)
    public MediaAssetItemView itemView(long id) {
        MediaAsset value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new MediaAssetItemView(id, value.getItemId(), itemName);
    }

    private MediaAsset find(long id) {
        return mediaAssetRepository.findById(id).orElseThrow(() -> new NotFoundException("MediaAsset", id));
    }
}
