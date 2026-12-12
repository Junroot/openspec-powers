package com.example.catalog.pickup;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import com.example.catalog.pricing.ShelfPriceCalculator;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PickupPointService {

    private final PickupPointRepository pickupPointRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public PickupPointService(PickupPointRepository pickupPointRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.pickupPointRepository = pickupPointRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public PickupPointResponse create(PickupPointRequest request) {
        return PickupPointResponse.from(pickupPointRepository.save(new PickupPoint(request.customerId(), request.active(), request.locale(), request.weightGrams(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public PickupPointResponse get(long id) {
        return PickupPointResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PickupPointResponse> list() {
        return pickupPointRepository.findAll().stream().map(PickupPointResponse::from).toList();
    }

    @Transactional
    public PickupPointResponse close(long id) {
        PickupPoint value = find(id);
        value.close();
        return PickupPointResponse.from(value);
    }

    @Transactional(readOnly = true)
    public List<PickupPointResponse> byStatus(String status) {
        return pickupPointRepository.findByStatus(status).stream().map(PickupPointResponse::from).toList();
    }

    @Transactional
    public int sweep() {
        Instant cutoff = Instant.now().minus(Duration.ofDays(27));
        int closed = 0;
        for (PickupPoint value : pickupPointRepository.findByStatus("OPEN")) {
            if (value.getCreatedAt().isBefore(cutoff)) {
                value.close();
                closed++;
            }
        }
        return closed;
    }

    @Transactional(readOnly = true)
    public PickupPointItemView itemView(long id) {
        PickupPoint value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new PickupPointItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public PickupPointPriceView priceView(long id) {
        PickupPoint value = find(id);
        if (value.getItemId() == null) {
            return new PickupPointPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new PickupPointPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private PickupPoint find(long id) {
        return pickupPointRepository.findById(id).orElseThrow(() -> new NotFoundException("PickupPoint", id));
    }
}
