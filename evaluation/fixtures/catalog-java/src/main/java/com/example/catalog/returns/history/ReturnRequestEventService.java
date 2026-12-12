package com.example.catalog.returns.history;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReturnRequestEventService {

    private final ReturnRequestEventRepository returnRequestEventRepository;

    public ReturnRequestEventService(ReturnRequestEventRepository returnRequestEventRepository) {
        this.returnRequestEventRepository = returnRequestEventRepository;
    }

    @Transactional
    public ReturnRequestEventResponse create(ReturnRequestEventRequest request) {
        return ReturnRequestEventResponse.from(returnRequestEventRepository.save(new ReturnRequestEvent(request.points(), request.label(), request.priority(), request.active(), request.source())));
    }

    @Transactional(readOnly = true)
    public ReturnRequestEventResponse get(long id) {
        return ReturnRequestEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ReturnRequestEventResponse> list() {
        return returnRequestEventRepository.findAll().stream().map(ReturnRequestEventResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return returnRequestEventRepository.findAll().stream()
                .collect(Collectors.groupingBy(ReturnRequestEvent::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) returnRequestEventRepository.countByStatus("OPEN");
    }

    @Transactional
    public ReturnRequestEventResponse recordEvent(String payload) {
        return ReturnRequestEventResponse.from(returnRequestEventRepository.save(ReturnRequestEvent.fromEvent(payload)));
    }

    private ReturnRequestEvent find(long id) {
        return returnRequestEventRepository.findById(id).orElseThrow(() -> new NotFoundException("ReturnRequestEvent", id));
    }
}
