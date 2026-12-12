package com.example.catalog.item

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/items")
class ItemController(private val itemService: ItemService) {

    @PostMapping
    fun create(@RequestBody request: ItemRequest): ItemResponse = itemService.create(request)

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): ItemResponse = itemService.get(id)

    @GetMapping
    fun inCategory(@RequestParam categoryId: Long): List<ItemResponse> = itemService.inCategory(categoryId)
}
