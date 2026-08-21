package com.meorang.api.style.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class HairStyleControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void searchesStylesByTag() throws Exception {
        mockMvc.perform(get("/api/styles").param("query", "볼륨"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void filtersStylesByCategoryAndLength() throws Exception {
        mockMvc.perform(get("/api/styles")
                .param("category", "펌")
                .param("lengthType", "미디엄"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].slug").value("build-perm"));
    }

    @Test
    void combinesQueryCategoryAndLengthFilters() throws Exception {
        mockMvc.perform(get("/api/styles")
                .param("query", "볼륨")
                .param("category", "펌")
                .param("lengthType", "숏"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].slug").value("shadow-perm"));
    }

    @Test
    void returnsEmptyListWhenNoStyleMatches() throws Exception {
        mockMvc.perform(get("/api/styles")
                .param("query", "볼륨")
                .param("category", "커트"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void returnsStyleDetailBySlug() throws Exception {
        mockMvc.perform(get("/api/styles/shadow-perm"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.slug").value("shadow-perm"))
            .andExpect(jsonPath("$.name").value("쉐도우펌"))
            .andExpect(jsonPath("$.category").value("펌"))
            .andExpect(jsonPath("$.lengthType").value("숏"))
            .andExpect(jsonPath("$.maintenanceLevel").value("보통"))
            .andExpect(jsonPath("$.tags", hasSize(2)));
    }

    @Test
    void returnsNotFoundForUnknownSlug() throws Exception {
        mockMvc.perform(get("/api/styles/not-a-style"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }
}
