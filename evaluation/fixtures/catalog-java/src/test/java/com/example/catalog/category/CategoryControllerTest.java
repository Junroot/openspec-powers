package com.example.catalog.category;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CategoryControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    CategoryRepository categoryRepository;

    @Test
    void childrenListUnderTheirParent() throws Exception {
        Category parent = categoryRepository.save(new Category("Hardware", null));
        categoryRepository.save(new Category("Fasteners", parent.getId()));

        mvc.perform(get("/categories/" + parent.getId() + "/children"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Fasteners"));
    }

    @Test
    void unknownParentIsRejected() throws Exception {
        mvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Orphan\",\"parentId\":999999}"))
                .andExpect(status().isNotFound());
    }
}
