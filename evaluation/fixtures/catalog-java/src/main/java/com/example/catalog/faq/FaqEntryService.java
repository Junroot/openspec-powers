package com.example.catalog.faq;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FaqEntryService {

    private final FaqEntryRepository faqEntryRepository;

    public FaqEntryService(FaqEntryRepository faqEntryRepository) {
        this.faqEntryRepository = faqEntryRepository;
    }

    @Transactional
    public FaqEntryResponse create(FaqEntryRequest request) {
        return FaqEntryResponse.from(faqEntryRepository.save(new FaqEntry(request.rating(), request.points(), request.amountCents(), request.attempts(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public FaqEntryResponse get(long id) {
        return FaqEntryResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<FaqEntryResponse> list() {
        return faqEntryRepository.findAll().stream().map(FaqEntryResponse::from).toList();
    }

    @Transactional
    public FaqEntryResponse close(long id) {
        FaqEntry value = find(id);
        value.close();
        return FaqEntryResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<FaqEntryResponse> byStatus(String status) {
        return faqEntryRepository.findByStatus(status).stream().map(FaqEntryResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(83));
        int closed = 0;
        for (FaqEntry value : faqEntryRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private FaqEntry find(long id) {
        return faqEntryRepository.findById(id).orElseThrow(() -> new NotFoundException("FaqEntry", id));
    }
}
