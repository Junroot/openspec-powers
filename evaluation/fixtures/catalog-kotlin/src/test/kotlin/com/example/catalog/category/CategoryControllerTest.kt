package com.example.catalog.category

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CategoryControllerTest(
    @Autowired val mvc: MockMvc,
    @Autowired val categoryRepository: CategoryRepository,
) {

    @Test
    fun childrenAreListedUnderTheirParent() {
        val root = categoryRepository.save(Category("Stationery"))
        categoryRepository.save(Category("Pens", root.id))
        categoryRepository.save(Category("Paper", root.id))

        mvc.perform(get("/categories/${root.id}/children"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))
    }

    @Test
    fun createUnderUnknownParentIs404() {
        mvc.perform(
            post("/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name":"Orphan","parentId":999999}"""),
        ).andExpect(status().isNotFound)
    }

    @Test
    fun createdRootShowsUpInRoots() {
        mvc.perform(
            post("/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name":"Furniture"}"""),
        ).andExpect(status().isOk)

        mvc.perform(get("/categories"))
            .andExpect(jsonPath("$[?(@.name == 'Furniture')]").exists())
    }
}
