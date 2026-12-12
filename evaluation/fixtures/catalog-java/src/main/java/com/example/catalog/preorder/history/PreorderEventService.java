package com.example.catalog.preorder.history;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PreorderEventService {

    private final PreorderEventRepository preorderEventRepository;

    public PreorderEventService(PreorderEventRepository preorderEventRepository) {
        this.preorderEventRepository = preorderEventRepository;
    }

    @Transactional
    public PreorderEventResponse create(PreorderEventRequest request) {
        return PreorderEventResponse.from(preorderEventRepository.save(new PreorderEvent(request.note(), request.customerId(), request.attempts())));
    }

    @Transactional(readOnly = true)
    public PreorderEventResponse get(long id) {
        return PreorderEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PreorderEventResponse> list() {
        return preorderEventRepository.findAll().stream().map(PreorderEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return preorderEventRepository.findAll().stream()
                .collect(Collectors.groupingBy(PreorderEvent::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) preorderEventRepository.countByStatus("OPEN");
    }

    @Transactional
    public PreorderEventResponse recordEvent(String payload) {
        return PreorderEventResponse.from(preorderEventRepository.save(PreorderEvent.fromEvent(payload)));
    }

    private PreorderEvent find(long id) {
        return preorderEventRepository.findById(id).orElseThrow(() -> new NotFoundException("PreorderEvent", id));
    }
}
