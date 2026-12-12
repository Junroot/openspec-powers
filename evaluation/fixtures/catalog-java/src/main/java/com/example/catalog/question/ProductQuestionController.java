package com.example.catalog.question;

import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/questions")
public class ProductQuestionController {

    private final ProductQuestionService productQuestionService;

    public ProductQuestionController(ProductQuestionService productQuestionService) {
        this.productQuestionService = productQuestionService;
    }

    @GetMapping
    public List<ProductQuestionResponse> list() {
        return productQuestionService.list();
    }

    @GetMapping("/{id}")
    public ProductQuestionResponse get(@PathVariable long id) {
        return productQuestionService.get(id);
    }

    @PostMapping
    public ProductQuestionResponse create(@RequestBody ProductQuestionRequest request) {
        return productQuestionService.create(request);
    }

    @DeleteMapping("/archive")
    public int archive(@RequestParam(defaultValue = "90") int days) {
        return productQuestionService.archiveOlderThan(days);
    }

    @GetMapping("/{id}/item")
    public ProductQuestionItemView item(@PathVariable long id) {
        return productQuestionService.itemView(id);
    }

    @GetMapping("/{id}/price")
    public ProductQuestionPriceView price(@PathVariable long id) {
        return productQuestionService.priceView(id);
    }
}
