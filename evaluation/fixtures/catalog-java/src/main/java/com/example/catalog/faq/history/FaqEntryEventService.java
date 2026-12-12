package com.example.catalog.faq.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FaqEntryEventService {

    private final FaqEntryEventRepository faqEntryEventRepository;

    public FaqEntryEventService(FaqEntryEventRepository faqEntryEventRepository) {
        this.faqEntryEventRepository = faqEntryEventRepository;
    }

    @Transactional
    public FaqEntryEventResponse create(FaqEntryEventRequest request) {
        return FaqEntryEventResponse.from(faqEntryEventRepository.save(new FaqEntryEvent(request.note(), request.rating(), request.points(), request.region())));
    }

    @Transactional(readOnly = true)
    public FaqEntryEventResponse get(long id) {
        return FaqEntryEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<FaqEntryEventResponse> list() {
        return faqEntryEventRepository.findAll().stream().map(FaqEntryEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<FaqEntryEventResponse> recent(int limit) {
        return faqEntryEventRepository.findAll().stream()
                .sorted(Comparator.comparing(FaqEntryEvent::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(FaqEntryEventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(132));
        return (int) faqEntryEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private FaqEntryEvent find(long id) {
        return faqEntryEventRepository.findById(id).orElseThrow(() -> new NotFoundException("FaqEntryEvent", id));
    }
}
