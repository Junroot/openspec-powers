package com.example.catalog.waitlist;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WaitlistService {

    private final WaitlistRepository waitlistRepository;

    public WaitlistService(WaitlistRepository waitlistRepository) {
        this.waitlistRepository = waitlistRepository;
    }

    @Transactional
    public WaitlistResponse create(WaitlistRequest request) {
        return WaitlistResponse.from(waitlistRepository.save(new Waitlist(request.points(), request.amountCents(), request.customerId(), request.active(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public WaitlistResponse get(long id) {
        return WaitlistResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<WaitlistResponse> list() {
        return waitlistRepository.findAll().stream().map(WaitlistResponse::from).toList();
    }

    @Transactional
    public WaitlistResponse close(long id) {
        Waitlist value = find(id);
        value.close();
        return WaitlistResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<WaitlistResponse> byStatus(String status) {
        return waitlistRepository.findByStatus(status).stream().map(WaitlistResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(36));
        int closed = 0;
        for (Waitlist value : waitlistRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    private Waitlist find(long id) {
        return waitlistRepository.findById(id).orElseThrow(() -> new NotFoundException("Waitlist", id));
    }
}
