package com.example.catalog.support.history;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SupportTicketEventService {

    private final SupportTicketEventRepository supportTicketEventRepository;

    public SupportTicketEventService(SupportTicketEventRepository supportTicketEventRepository) {
        this.supportTicketEventRepository = supportTicketEventRepository;
    }

    @Transactional
    public SupportTicketEventResponse create(SupportTicketEventRequest request) {
        return SupportTicketEventResponse.from(supportTicketEventRepository.save(new SupportTicketEvent(request.note(), request.reason(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public SupportTicketEventResponse get(long id) {
        return SupportTicketEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<SupportTicketEventResponse> list() {
        return supportTicketEventRepository.findAll().stream().map(SupportTicketEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return supportTicketEventRepository.findAll().stream()
                .collect(Collectors.groupingBy(SupportTicketEvent::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) supportTicketEventRepository.countByStatus("OPEN");
    }

    @Transactional
    public SupportTicketEventResponse recordEvent(String payload) {
        return SupportTicketEventResponse.from(supportTicketEventRepository.save(SupportTicketEvent.fromEvent(payload)));
    }

    private SupportTicketEvent find(long id) {
        return supportTicketEventRepository.findById(id).orElseThrow(() -> new NotFoundException("SupportTicketEvent", id));
    }
}
