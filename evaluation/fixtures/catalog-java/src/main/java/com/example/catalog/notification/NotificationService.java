package com.example.catalog.notification;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import com.example.catalog.pricing.ShelfPriceCalculator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public NotificationService(NotificationRepository notificationRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.notificationRepository = notificationRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public NotificationResponse create(NotificationRequest request) {
        return NotificationResponse.from(notificationRepository.save(new Notification(request.channel(), request.amountCents(), request.locale(), request.attempts(), request.weightGrams(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public NotificationResponse get(long id) {
        return NotificationResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> list() {
        return notificationRepository.findAll().stream().map(NotificationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return notificationRepository.findAll().stream()
                .collect(Collectors.groupingBy(Notification::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) notificationRepository.countByStatus("OPEN");
    }

    @Transactional
    public NotificationResponse recordEvent(String payload) {
        return NotificationResponse.from(notificationRepository.save(Notification.fromEvent(payload)));
    }

    @Transactional(readOnly = true)
    public NotificationItemView itemView(long id) {
        Notification value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new NotificationItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public NotificationPriceView priceView(long id) {
        Notification value = find(id);
        if (value.getItemId() == null) {
            return new NotificationPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new NotificationPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private Notification find(long id) {
        return notificationRepository.findById(id).orElseThrow(() -> new NotFoundException("Notification", id));
    }
}
