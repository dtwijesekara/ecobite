package com.ecobite.impactservice.controller;

import com.ecobite.impactservice.dto.ImpactRequest;
import com.ecobite.impactservice.entity.FoodCategory;
import com.ecobite.impactservice.repository.ImpactRecordRepository;
import com.ecobite.impactservice.service.ImpactService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.concurrent.*;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ImpactControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ImpactRecordRepository repository;

    @Autowired
    private ImpactService impactService;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void emptySummaryReturnsZeros() throws Exception {
        mockMvc.perform(get("/api/impact/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalClaims").value(0))
                .andExpect(jsonPath("$.totalWeightKg").value(0.0))
                .andExpect(jsonPath("$.totalEstimatedCo2eKg").value(0.0))
                .andExpect(jsonPath("$.totalEstimatedMeals").value(0.0));
    }

    @Test
    void createAndReplayAndConflictAndSummary() throws Exception {
        ImpactRequest req = new ImpactRequest(100L, 1L, 2L, FoodCategory.BAKED_GOODS, 5.0);

        // First insert -> 201 Created
        mockMvc.perform(post("/api/impact/records")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.claimId").value(100))
                .andExpect(jsonPath("$.estimatedCo2eKg").value(7.0));

        // Identical replay -> 200 OK
        mockMvc.perform(post("/api/impact/records")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.claimId").value(100));

        // Conflicting replay -> 409 Conflict
        ImpactRequest conflicting = new ImpactRequest(100L, 1L, 2L, FoodCategory.BAKED_GOODS, 9.0);
        mockMvc.perform(post("/api/impact/records")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(conflicting)))
                .andExpect(status().isConflict());

        // Records & summary
        mockMvc.perform(get("/api/impact/records"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/impact/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalClaims").value(1))
                .andExpect(jsonPath("$.totalWeightKg").value(5.0))
                .andExpect(jsonPath("$.totalEstimatedCo2eKg").value(7.0));
    }

    @Test
    void rejectsInvalidInputWith400() throws Exception {
        ImpactRequest invalid = new ImpactRequest(null, 1L, 2L, FoodCategory.MEAT, -1.0);
        mockMvc.perform(post("/api/impact/records")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void concurrentDuplicateInsertsProduceSingleRow() throws Exception {
        ImpactRequest req = new ImpactRequest(200L, 1L, 2L, FoodCategory.PRODUCE, 10.0);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        Callable<ImpactService.RecordResult> task = () -> {
            ready.countDown();
            start.await();
            return impactService.recordImpact(req);
        };

        Future<ImpactService.RecordResult> f1 = executor.submit(task);
        Future<ImpactService.RecordResult> f2 = executor.submit(task);
        ready.await();
        start.countDown();

        List<ImpactService.RecordResult> results = List.of(f1.get(5, TimeUnit.SECONDS), f2.get(5, TimeUnit.SECONDS));
        executor.shutdown();

        long createdCount = results.stream().filter(ImpactService.RecordResult::created).count();
        long replayedCount = results.stream().filter(r -> !r.created()).count();

        assertEquals(1, createdCount);
        assertEquals(1, replayedCount);
        assertEquals(1, repository.count());
    }
}
