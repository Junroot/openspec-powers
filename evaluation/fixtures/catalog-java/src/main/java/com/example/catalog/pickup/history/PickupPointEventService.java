package com.example.catalog.pickup.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PickupPointEventService {

    private final PickupPointEventRepository pickupPointEventRepository;

    public PickupPointEventService(PickupPointEventRepository pickupPointEventRepository) {
        this.pickupPointEventRepository = pickupPointEventRepository;
    }

    @Transactional
    public PickupPointEventResponse create(PickupPointEventRequest request) {
        return PickupPointEventResponse.from(pickupPointEventRepository.save(new PickupPointEvent(request.priority(), request.active(), request.attempts())));
    }

    @Transactional(readOnly = true)
    public PickupPointEventResponse get(long id) {
        return PickupPointEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PickupPointEventResponse> list() {
        return pickupPointEventRepository.findAll().stream().map(PickupPointEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PickupPointEventResponse> recent(int limit) {
        return pickupPointEventRepository.findAll().stream()
                .sorted(Comparator.comparing(PickupPointEvent::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(PickupPointEventResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(78));
        return (int) pickupPointEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private PickupPointEvent find(long id) {
        return pickupPointEventRepository.findById(id).orElseThrow(() -> new NotFoundException("PickupPointEvent", id));
    }
}
