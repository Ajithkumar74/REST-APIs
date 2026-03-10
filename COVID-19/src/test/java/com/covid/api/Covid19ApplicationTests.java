package com.covid.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import com.covid.api.model.CovidEntry;
import com.covid.api.repository.CovidRepository;
import com.covid.api.service.CovidService;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit + Integration tests for the COVID API.
 *
 * Tests cover:
 *  - Service layer logic (field validation, top5, total)
 *  - REST controller responses (200, 404, 400)
 */
@SpringBootTest
@AutoConfigureMockMvc
class Covid19ApplicationTests {

@Autowired
private MockMvc mockMvc;

@Autowired
private CovidRepository repository;

@Autowired
private CovidService covidService;

@Autowired
private ObjectMapper objectMapper;

// IDs of seeded entries captured after setup
private Long existingId;

@BeforeEach
void setUp() {
    repository.deleteAll();

    CovidEntry e1 = repository.save(new CovidEntry("CountryA", 500,  20, 3000));
    CovidEntry e2 = repository.save(new CovidEntry("CountryB", 300,  50, 2000));
    CovidEntry e3 = repository.save(new CovidEntry("CountryC", 800,  10, 5000));
    CovidEntry e4 = repository.save(new CovidEntry("CountryD", 150,  90, 1000));
    CovidEntry e5 = repository.save(new CovidEntry("CountryE", 620,  35, 4000));
    CovidEntry e6 = repository.save(new CovidEntry("CountryF", 420, 120, 6000));

    existingId = e1.getId();
}

// =========================================================
// GET /covid/{id}
// =========================================================

/** Test 1: GET /covid/{id} returns 200 and correct data for a valid ID. */
@Test
void getById_existingId_returns200AndCorrectEntry() throws Exception {
    mockMvc.perform(get("/covid/{id}", existingId))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(existingId))
            .andExpect(jsonPath("$.country").value("CountryA"))
            .andExpect(jsonPath("$.active").value(500))
            .andExpect(jsonPath("$.death").value(20))
            .andExpect(jsonPath("$.recovered").value(3000));
}

/** Test 2: GET /covid/{id} returns 404 when the ID does not exist. */
@Test
void getById_nonExistingId_returns404() throws Exception {
    mockMvc.perform(get("/covid/{id}", 999999L))
            .andExpect(status().isNotFound());
}

// =========================================================
// GET /covid/top5?by={field}
// =========================================================

/** Test 3: GET /covid/top5?by=death returns 200 and exactly 5 results sorted descending. */
@Test
void getTop5ByDeath_returns200AndTop5SortedDesc() throws Exception {
    mockMvc.perform(get("/covid/top5").param("by", "death"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(5))
            // First entry must have the highest death count (120 -> CountryF)
            .andExpect(jsonPath("$[0].death").value(120));
}

/** Test 4: GET /covid/top5?by=active returns 200 and top 5 sorted by active cases. */
@Test
void getTop5ByActive_returns200AndTop5SortedDesc() throws Exception {
    mockMvc.perform(get("/covid/top5").param("by", "active"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(5))
            // Highest active = 800 (CountryC)
            .andExpect(jsonPath("$[0].active").value(800));
}

/** Test 5: GET /covid/top5?by=recovered returns 200 and top entry has highest recovered. */
@Test
void getTop5ByRecovered_returns200AndTop5SortedDesc() throws Exception {
    mockMvc.perform(get("/covid/top5").param("by", "recovered"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(5))
            // Highest recovered = 6000 (CountryF)
            .andExpect(jsonPath("$[0].recovered").value(6000));
}

/** Test 6: GET /covid/top5?by=invalidField returns 400. */
@Test
void getTop5_invalidField_returns400() throws Exception {
    mockMvc.perform(get("/covid/top5").param("by", "population"))
            .andExpect(status().isBadRequest());
}

// =========================================================
// GET /covid/total?by={field}
// =========================================================

/** Test 7: GET /covid/total?by=active returns 200 and the correct summed total. */
@Test
void getTotalByActive_returns200AndCorrectSum() throws Exception {
    // Sum: 500 + 300 + 800 + 150 + 620 + 420 = 2790
    long expectedTotal = 500 + 300 + 800 + 150 + 620 + 420;

    mockMvc.perform(get("/covid/total").param("by", "active"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.field").value("active"))
            .andExpect(jsonPath("$.total").value(expectedTotal));
}

/** Test 8: GET /covid/total?by=death returns 200 and the correct summed deaths. */
@Test
void getTotalByDeath_returns200AndCorrectSum() throws Exception {
    // Sum: 20 + 50 + 10 + 90 + 35 + 120 = 325
    long expectedTotal = 20 + 50 + 10 + 90 + 35 + 120;

    mockMvc.perform(get("/covid/total").param("by", "death"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.total").value(expectedTotal));
}

/** Test 9: GET /covid/total?by=invalidField returns 400. */
@Test
void getTotal_invalidField_returns400() throws Exception {
    mockMvc.perform(get("/covid/total").param("by", "xyz"))
            .andExpect(status().isBadRequest());
}

// =========================================================
// Service Layer Unit Tests
// =========================================================

/** Test 10: CovidService.isValidField correctly identifies valid and invalid fields. */
@Test
void covidService_isValidField_recognizesValidAndInvalidFields() {
    assertThat(covidService.isValidField("active")).isTrue();
    assertThat(covidService.isValidField("death")).isTrue();
    assertThat(covidService.isValidField("recovered")).isTrue();
    assertThat(covidService.isValidField("ACTIVE")).isTrue();   // case-insensitive
    assertThat(covidService.isValidField("population")).isFalse();
    assertThat(covidService.isValidField("")).isFalse();
    assertThat(covidService.isValidField(null)).isFalse();
}

/** Test 11: CovidService.getTop5 throws IllegalArgumentException for invalid field. */
@Test
void covidService_getTop5_throwsForInvalidField() {
    assertThatThrownBy(() -> covidService.getTop5("invalid"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid field");
}

/** Test 12: CovidService.getTotal throws IllegalArgumentException for invalid field. */
@Test
void covidService_getTotal_throwsForInvalidField() {
    assertThatThrownBy(() -> covidService.getTotal("badfield"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Invalid field");
}

/** Test 13: CovidService.getById returns empty Optional for non-existing ID. */
@Test
void covidService_getById_returnsEmptyForMissingId() {
    Optional<CovidEntry> result = covidService.getById(999999L);
    assertThat(result).isEmpty();
}

/** Test 14: CovidService.getTop5 returns at most 5 results even when more data exists. */
@Test
void covidService_getTop5_returnsAtMostFiveResults() {
    List<CovidEntry> top5 = covidService.getTop5("active");
    assertThat(top5).hasSizeLessThanOrEqualTo(5);
}

/** Test 15: CovidService.getTotal returns 0 when database is empty. */
@Test
void covidService_getTotal_returnsZeroWhenEmpty() {
    repository.deleteAll();
    long total = covidService.getTotal("active");
    assertThat(total).isEqualTo(0L);
}
}
