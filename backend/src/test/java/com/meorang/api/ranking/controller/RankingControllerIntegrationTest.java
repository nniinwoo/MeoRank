package com.meorang.api.ranking.controller;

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
class RankingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsDailyRankingsInRankOrder() throws Exception {
        mockMvc.perform(get("/api/rankings").param("period", "daily"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.period").value("daily"))
            .andExpect(jsonPath("$.isDemo").value(false))
            .andExpect(jsonPath("$.rankings", hasSize(5)))
            .andExpect(jsonPath("$.rankings[0].rank").value(1))
            .andExpect(jsonPath("$.rankings[0].slug").value("shadow-perm"));
    }

    @Test
    void rejectsUnknownPeriod() throws Exception {
        mockMvc.perform(get("/api/rankings").param("period", "yearly"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }
}

