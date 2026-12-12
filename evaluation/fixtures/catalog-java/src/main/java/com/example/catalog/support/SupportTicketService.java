package com.example.catalog.support;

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
public class SupportTicketService {

    private final SupportTicketRepository supportTicketRepository;
    private final ItemRepository itemRepository;
    private final ShelfPriceCalculator shelfPriceCalculator;

    public SupportTicketService(SupportTicketRepository supportTicketRepository, ItemRepository itemRepository, ShelfPriceCalculator shelfPriceCalculator) {
        this.supportTicketRepository = supportTicketRepository;
        this.itemRepository = itemRepository;
        this.shelfPriceCalculator = shelfPriceCalculator;
    }

    @Transactional
    public SupportTicketResponse create(SupportTicketRequest request) {
        return SupportTicketResponse.from(supportTicketRepository.save(new SupportTicket(request.note(), request.quantity(), request.region(), request.amountCents(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public SupportTicketResponse get(long id) {
        return SupportTicketResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<SupportTicketResponse> list() {
        return supportTicketRepository.findAll().stream().map(SupportTicketResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<SupportTicket> old = supportTicketRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        supportTicketRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(7);
    }

    @Transactional(readOnly = true)
    public SupportTicketItemView itemView(long id) {
        SupportTicket value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new SupportTicketItemView(id, value.getItemId(), itemName);
    }

    @Transactional(readOnly = true)
    public SupportTicketPriceView priceView(long id) {
        SupportTicket value = find(id);
        if (value.getItemId() == null) {
            return new SupportTicketPriceView(id, null, 0L);
        }
        Item item = itemRepository.findById(value.getItemId())
                .orElseThrow(() -> new NotFoundException("Item", value.getItemId()));
        return new SupportTicketPriceView(id, item.getId(), shelfPriceCalculator.salePriceCents(item.getPriceCents(), item.getCategoryId()));
    }

    private SupportTicket find(long id) {
        return supportTicketRepository.findById(id).orElseThrow(() -> new NotFoundException("SupportTicket", id));
    }
}
