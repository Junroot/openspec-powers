package com.example.catalog.label.history;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PrintLabelEventService {

    private final PrintLabelEventRepository printLabelEventRepository;

    public PrintLabelEventService(PrintLabelEventRepository printLabelEventRepository) {
        this.printLabelEventRepository = printLabelEventRepository;
    }

    @Transactional
    public PrintLabelEventResponse create(PrintLabelEventRequest request) {
        return PrintLabelEventResponse.from(printLabelEventRepository.save(new PrintLabelEvent(request.priority(), request.region(), request.locale())));
    }

    @Transactional(readOnly = true)
    public PrintLabelEventResponse get(long id) {
        return PrintLabelEventResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PrintLabelEventResponse> list() {
        return printLabelEventRepository.findAll().stream().map(PrintLabelEventResponse::from).toList();
    }

    @Transactional
    public int archiveOlderThan(int days) {
        Instant cutoff = Instant.now().minus(Duration.ofDays(Math.max(days, 1)));
        List<PrintLabelEvent> old = printLabelEventRepository.findAll().stream().filter(v -> v.getCreatedAt().isBefore(cutoff)).toList();
        printLabelEventRepository.deleteAll(old);
        return old.size();
    }

    @Transactional
    public int sweep() {
        return archiveOlderThan(179);
    }

    private PrintLabelEvent find(long id) {
        return printLabelEventRepository.findById(id).orElseThrow(() -> new NotFoundException("PrintLabelEvent", id));
    }
}
