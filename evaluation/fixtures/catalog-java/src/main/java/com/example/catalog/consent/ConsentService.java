package com.example.catalog.consent;

import com.example.catalog.common.web.NotFoundException;
import com.example.catalog.item.Item;
import com.example.catalog.item.ItemRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsentService {

    private final ConsentRepository consentRepository;
    private final ItemRepository itemRepository;

    public ConsentService(ConsentRepository consentRepository, ItemRepository itemRepository) {
        this.consentRepository = consentRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public ConsentResponse create(ConsentRequest request) {
        return ConsentResponse.from(consentRepository.save(new Consent(request.region(), request.customerId(), request.source(), request.weightGrams(), request.itemId())));
    }

    @Transactional(readOnly = true)
    public ConsentResponse get(long id) {
        return ConsentResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ConsentResponse> list() {
        return consentRepository.findAll().stream().map(ConsentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return consentRepository.findAll().stream()
                .collect(Collectors.groupingBy(Consent::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) consentRepository.countByStatus("OPEN");
    }

    @Transactional
    public ConsentResponse recordEvent(String payload) {
        return ConsentResponse.from(consentRepository.save(Consent.fromEvent(payload)));
    }

    @Transactional(readOnly = true)
    public ConsentItemView itemView(long id) {
        Consent value = find(id);
        String itemName = value.getItemId() == null ? "none" : itemRepository.findById(value.getItemId())
                .map(Item::getName)
                .orElse("missing");
        return new ConsentItemView(id, value.getItemId(), itemName);
    }

    private Consent find(long id) {
        return consentRepository.findById(id).orElseThrow(() -> new NotFoundException("Consent", id));
    }
}
