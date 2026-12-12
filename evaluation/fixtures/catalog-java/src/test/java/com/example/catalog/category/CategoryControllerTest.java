package com.example.catalog.category;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

    private Category saved(String name) {
        return categoryRepository.save(new Category(name, null));
    }

    private org.springframework.test.web.servlet.ResultActions setDiscount(long id, String body) throws Exception {
        return mvc.perform(put("/categories/" + id + "/discount")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    @Test
    void setDiscountReturnsCategory() throws Exception {
        Category category = saved("Garden");

        setDiscount(category.getId(), "{\"percent\":15}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(category.getId()))
                .andExpect(jsonPath("$.discountPercent").value(15));
    }

    @Test
    void discountBoundsAreAccepted() throws Exception {
        Category category = saved("Kitchen");

        setDiscount(category.getId(), "{\"percent\":0}").andExpect(status().isOk());
        setDiscount(category.getId(), "{\"percent\":90}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.discountPercent").value(90));
    }

    @Test
    void discountOutOfRangeIs400() throws Exception {
        Category category = saved("Lighting");

        setDiscount(category.getId(), "{\"percent\":-1}").andExpect(status().isBadRequest());
        setDiscount(category.getId(), "{\"percent\":91}").andExpect(status().isBadRequest());
    }

    @Test
    void missingPercentIs400() throws Exception {
        Category category = saved("Paint");

        setDiscount(category.getId(), "{}").andExpect(status().isBadRequest());
    }

    @Test
    void discountForUnknownCategoryIs404() throws Exception {
        setDiscount(999997L, "{\"percent\":10}").andExpect(status().isNotFound());
    }
}
