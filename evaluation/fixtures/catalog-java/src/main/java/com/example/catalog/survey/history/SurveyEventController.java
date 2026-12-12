package com.example.catalog.survey.history;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/surveys/history")
public class SurveyEventController {

    private final SurveyEventService surveyEventService;

    public SurveyEventController(SurveyEventService surveyEventService) {
        this.surveyEventService = surveyEventService;
    }

    @GetMapping
    public List<SurveyEventResponse> list() {
        return surveyEventService.list();
    }

    @GetMapping("/{id}")
    public SurveyEventResponse get(@PathVariable long id) {
        return surveyEventService.get(id);
    }

    @PostMapping
    public SurveyEventResponse create(@RequestBody SurveyEventRequest request) {
        return surveyEventService.create(request);
    }

    @PatchMapping("/{id}/close")
    public SurveyEventResponse close(@PathVariable long id) {
        return surveyEventService.close(id);
    }

    @GetMapping("/by-status")
    public List<SurveyEventResponse> byStatus(@RequestParam String status) {
        return surveyEventService.byStatus(status);
    }

    @GetMapping("/{id}/item")
    public SurveyEventItemView item(@PathVariable long id) {
        return surveyEventService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public SurveyEventPriceView price(@PathVariable long id) {
        return surveyEventService.priceView(id);
    }
}
