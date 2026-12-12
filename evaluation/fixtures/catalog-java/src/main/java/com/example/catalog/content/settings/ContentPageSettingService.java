package com.example.catalog.content.settings;

import com.example.catalog.common.web.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContentPageSettingService {

    private final ContentPageSettingRepository contentPageSettingRepository;

    public ContentPageSettingService(ContentPageSettingRepository contentPageSettingRepository) {
        this.contentPageSettingRepository = contentPageSettingRepository;
    }

    @Transactional
    public ContentPageSettingResponse create(ContentPageSettingRequest request) {
        return ContentPageSettingResponse.from(contentPageSettingRepository.save(new ContentPageSetting(request.title(), request.priority(), request.source(), request.weightGrams())));
    }

    @Transactional(readOnly = true)
    public ContentPageSettingResponse get(long id) {
        return ContentPageSettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<ContentPageSettingResponse> list() {
        return contentPageSettingRepository.findAll().stream().map(ContentPageSettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Long> countsByStatus() {
        return contentPageSettingRepository.findAll().stream()
                .collect(Collectors.groupingBy(ContentPageSetting::getStatus, Collectors.counting()));
    }

    @Transactional(readOnly = true)
    public int sweep() {
        return (int) contentPageSettingRepository.countByStatus("OPEN");
    }

    @Transactional
    public ContentPageSettingResponse recordEvent(String payload) {
        return ContentPageSettingResponse.from(contentPageSettingRepository.save(ContentPageSetting.fromEvent(payload)));
    }

    private ContentPageSetting find(long id) {
        return contentPageSettingRepository.findById(id).orElseThrow(() -> new NotFoundException("ContentPageSetting", id));
    }
}
