package com.example.catalog.category

data class CategoryRequest(val name: String, val parentId: Long? = null)
