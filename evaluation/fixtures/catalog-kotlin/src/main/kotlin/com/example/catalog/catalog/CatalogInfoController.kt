package com.example.catalog.catalog

import java.util.Locale
import org.springframework.context.MessageSource
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class CatalogInfoController(private val messages: MessageSource) {

    @GetMapping("/catalog")
    fun info(): CatalogInfoResponse =
        CatalogInfoResponse(messages.getMessage("catalog.title", null, Locale.getDefault()))
}
