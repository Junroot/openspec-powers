package com.example.catalog.delivery;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeliverySlotService {

    private final DeliverySlotRepository deliverySlotRepository;

    public DeliverySlotService(DeliverySlotRepository deliverySlotRepository) {
        this.deliverySlotRepository = deliverySlotRepository;
    }

    @Transactional
    public DeliverySlotResponse create(DeliverySlotRequest request) {
        return DeliverySlotResponse.from(deliverySlotRepository.save(new DeliverySlot(request.quantity(), request.channel(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public DeliverySlotResponse get(long id) {
        return DeliverySlotResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<DeliverySlotResponse> list() {
        return deliverySlotRepository.findAll().stream().map(DeliverySlotResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<DeliverySlot> old = deliverySlotRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        deliverySlotRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(95);
    }

    private DeliverySlot find(long id) {
        return deliverySlotRepository.findById(id).orElseThrow(() -> new NotFoundException("DeliverySlot", id));
    }
}
