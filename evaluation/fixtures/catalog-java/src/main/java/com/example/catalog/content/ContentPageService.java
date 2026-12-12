package com.example.catalog.content;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContentPageService {

    private final ContentPageRepository contentPageRepository;

    public ContentPageService(ContentPageRepository contentPageRepository) {
        this.contentPageRepository = contentPageRepository;
    }

    @Transactional
    public ContentPageResponse create(ContentPageRequest request) {
        return ContentPageResponse.from(contentPageRepository.save(new ContentPage(request.quantity(), request.label(), request.reference())));
    }

    @Transactional(readOnly = true)
    public ContentPageResponse get(long id) {
        return ContentPageResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ContentPageResponse> list() {
        return contentPageRepository.findAll().stream().map(ContentPageResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return contentPageRepository.findAll().stream()
                .collect(Collectors.groupingBy(ContentPage::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) contentPageRepository.countByStatus("OPEN");
    }

    @Transactional
    public ContentPageResponse recordEvent(String payload) {
        return ContentPageResponse.from(contentPageRepository.save(ContentPage.fromEvent(payload)));
    }

    private ContentPage find(long id) {
        return contentPageRepository.findById(id).orElseThrow(() -> new NotFoundException("ContentPage", id));
    }
}
