package com.example.catalog.referral.history;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReferralEventService {

    private final ReferralEventRepository referralEventRepository;
    private final ItemRepository itemRepository;

    public ReferralEventService(ReferralEventRepository referralEventRepository, ItemRepository itemRepository) {
        this.referralEventRepository = referralEventRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public ReferralEventResponse create(ReferralEventRequest request) {
        return ReferralEventResponse.from(referralEventRepository.save(new ReferralEvent(request.label(), request.reason(), request.active(), request.weightGrams(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public ReferralEventResponse get(long id) {
        return ReferralEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ReferralEventResponse> list() {
        return referralEventRepository.findAll().stream().map(ReferralEventResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<ReferralEvent> old = referralEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        referralEventRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(51);
    }

    @Transactional(readOnly = true)
    public ReferralEventItemView itemView(long id) {
        ReferralEvent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new ReferralEventItemView(id, value.getItemId(), itemName);
    }

    private ReferralEvent find(long id) {
        return referralEventRepository.findById(id).orElseThrow(() -> new NotFoundException("ReferralEvent", id));
    }
}
