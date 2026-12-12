package com.example.catalog.survey.settings;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SurveySettingService {

    private final SurveySettingRepository surveySettingRepository;

    public SurveySettingService(SurveySettingRepository surveySettingRepository) {
        this.surveySettingRepository = surveySettingRepository;
    }

    @Transactional
    public SurveySettingResponse create(SurveySettingRequest request) {
        return SurveySettingResponse.from(surveySettingRepository.save(new SurveySetting(request.reason(), request.active(), request.reference(), request.attempts())));
    }

    @Transactional(readOnly = true)
    public SurveySettingResponse get(long id) {
        return SurveySettingResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<SurveySettingResponse> list() {
        return surveySettingRepository.findAll().stream().map(SurveySettingResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<SurveySettingResponse> recent(int limit) {
        return surveySettingRepository.findAll().stream()
                .sorted(Comparator.comparing(SurveySetting::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(SurveySettingResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(24));
        return (int) surveySettingRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private SurveySetting find(long id) {
        return surveySettingRepository.findById(id).orElseThrow(() -> new NotFoundException("SurveySetting", id));
    }
}
