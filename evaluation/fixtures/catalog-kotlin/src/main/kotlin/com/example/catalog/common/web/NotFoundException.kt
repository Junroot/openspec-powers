package com.example.catalog.common.web

class NotFoundException(entity: String, id: Long) : RuntimeException("$entity $id not found")
