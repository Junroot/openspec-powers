package com.example.catalog.item;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping("/{id}")
    public ItemResponse get(@PathVariable long id) {
        return ItemResponse.from(itemService.get(id));
    }

    @PutMapping("/{id}")
    public ItemResponse update(@PathVariable long id, @RequestBody ItemUpdateRequest request) {
        return ItemResponse.from(itemService.update(id, request.name(), request.priceCents()));
    }
}
