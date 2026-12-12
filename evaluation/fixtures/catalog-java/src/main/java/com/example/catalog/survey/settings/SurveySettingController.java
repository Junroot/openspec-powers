package com.example.catalog.survey.settings;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/surveys/settings")
public class SurveySettingController {

    private final SurveySettingService surveySettingService;
    private final SurveySettingMaintenance surveySettingMaintenance;

    public SurveySettingController(SurveySettingService surveySettingService, SurveySettingMaintenance surveySettingMaintenance) {
        this.surveySettingService = surveySettingService;
        this.surveySettingMaintenance = surveySettingMaintenance;
    }

    @GetMapping
    public List<SurveySettingResponse> list() {
        return surveySettingService.list();
    }

    @GetMapping("/{id}")
    public SurveySettingResponse get(@PathVariable long id) {
        return surveySettingService.get(id);
    }

    @PostMapping
    public SurveySettingResponse create(@RequestBody SurveySettingRequest request) {
        return surveySettingService.create(request);
    }

    @GetMapping("/recent")
    public List<SurveySettingResponse> recent(@RequestParam(defaultValue = "20") int limit) {
        return surveySettingService.recent(limit);
    }

    @PostMapping("/expire")
    public int expire(@RequestParam(defaultValue = "30") int days) {
        return surveySettingMaintenance.expireStale(days);
    }
}
