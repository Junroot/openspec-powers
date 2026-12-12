package com.example.catalog.content.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContentPageEventService {

    private final ContentPageEventRepository contentPageEventRepository;

    public ContentPageEventService(ContentPageEventRepository contentPageEventRepository) {
        this.contentPageEventRepository = contentPageEventRepository;
    }

    @Transactional
    public ContentPageEventResponse create(ContentPageEventRequest request) {
        return ContentPageEventResponse.from(contentPageEventRepository.save(new ContentPageEvent(request.rating(), request.channel(), request.region(), request.customerId(), request.active())));
    }

    @Transactional(readOnly = true)
    public ContentPageEventResponse get(long id) {
        return ContentPageEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ContentPageEventResponse> list() {
        return contentPageEventRepository.findAll().stream().map(ContentPageEventResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<ContentPageEvent> old = contentPageEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        contentPageEventRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(133);
    }

    private ContentPageEvent find(long id) {
        return contentPageEventRepository.findById(id).orElseThrow(() -> new NotFoundException("ContentPageEvent", id));
    }
}
