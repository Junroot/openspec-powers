package com.example.catalog.survey;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/surveys")
public class SurveyController {

    private final SurveyService surveyService;

    public SurveyController(SurveyService surveyService) {
        this.surveyService = surveyService;
    }

    @GetMapping
    public List<SurveyResponse> list() {
        return surveyService.list();
    }

    @GetMapping("/{id}")
    public SurveyResponse get(@PathVariable long id) {
        return surveyService.get(id);
    }

    @PostMapping
    public SurveyResponse create(@RequestBody SurveyRequest request) {
        return surveyService.create(request);
    }

    @GetMapping("/recent")
    public List<SurveyResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return surveyService.recent(limit);
    }
}
