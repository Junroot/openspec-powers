package com.example.catalog.survey;

import com.example.catalog.common.web.NotFoundException;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SurveyService {

    private final SurveyRepository surveyRepository;

    public SurveyService(SurveyRepository surveyRepository) {
        this.surveyRepository = surveyRepository;
    }

    @Transactional
    public SurveyResponse create(SurveyRequest request) {
        return SurveyResponse.from(surveyRepository.save(new Survey(request.points(), request.channel(), request.reason())));
    }

    @Transactional(readOnly = true)
    public SurveyResponse get(long id) {
        return SurveyResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<SurveyResponse> list() {
        return surveyRepository.findAll().stream().map(SurveyResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<SurveyResponse> recent(int limit) {
        return surveyRepository.findAll().stream()
                .sorted(Comparator.comparing(Survey::getCreatedAt).reversed())
                .limit(Math.max(1, Math.min(limit, 100)))
                .map(SurveyResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public int sweep() {
        Instant since = Instant.now().minus(Duration.ofDays(11));
        return (int) surveyRepository.findAll().stream().filter(v -> v.getCreatedAt().isAfter(since)).count();
    }

    private Survey find(long id) {
        return surveyRepository.findById(id).orElseThrow(() -> new NotFoundException("Survey", id));
    }
}
