package com.example.catalog.label;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PrintLabelService {

    private final PrintLabelRepository printLabelRepository;

    public PrintLabelService(PrintLabelRepository printLabelRepository) {
        this.printLabelRepository = printLabelRepository;
    }

    @Transactional
    public PrintLabelResponse create(PrintLabelRequest request) {
        return PrintLabelResponse.from(printLabelRepository.save(new PrintLabel(request.label(), request.active(), request.attempts(), request.source())));
    }

    @Transactional(readOnly = true)
    public PrintLabelResponse get(long id) {
        return PrintLabelResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PrintLabelResponse> list() {
        return printLabelRepository.findAll().stream().map(PrintLabelResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return printLabelRepository.findAll().stream()
                .collect(Collectors.groupingBy(PrintLabel::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) printLabelRepository.countByStatus("OPEN");
    }

    @Transactional
    public PrintLabelResponse recordEvent(String payload) {
        return PrintLabelResponse.from(printLabelRepository.save(PrintLabel.fromEvent(payload)));
    }

    private PrintLabel find(long id) {
        return printLabelRepository.findById(id).orElseThrow(() -> new NotFoundException("PrintLabel", id));
    }
}
