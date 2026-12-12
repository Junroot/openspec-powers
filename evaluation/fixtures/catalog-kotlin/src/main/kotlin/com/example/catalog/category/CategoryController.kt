package com.example.catalog.category

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/categories")
class CategoryController(private val categoryService: CategoryService) {

    @GetMapping
    fun roots(): List<CategoryResponse> = categoryService.roots()

    @GetMapping("/{id}/children")
    fun children(@PathVariable id: Long): List<CategoryResponse> = categoryService.children(id)

    @PostMapping
    fun create(@RequestBody request: CategoryRequest): CategoryResponse = categoryService.create(request)
}
