package com.covid.api.controller;

import com.covid.api.model.CovidEntry;
import com.covid.api.service.CovidService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;


@RestController
@RequestMapping("/covid")
public class CovidController {

    private final CovidService covidService;

    public CovidController(CovidService covidService) {
        this.covidService = covidService;
    }

    // =========================================================
    // CREATE - POST /covid
    // =========================================================

    /**
     * POST /covid
     * Creates a new COVID entry.
     * Returns 201 Created with the saved entry.
     *
     * Request body example:
     * {
     *   "country": "Australia",
     *   "active": 1200,
     *   "death": 300,
     *   "recovered": 85000
     * }
     */
    @PostMapping
    public ResponseEntity<CovidEntry> create(@RequestBody CovidEntry entry) {
        CovidEntry saved = covidService.save(entry);
        return ResponseEntity.status(201).body(saved);
    }

    // =========================================================
    // READ - GET /covid  &  GET /covid/{id}
    // =========================================================

    /**
     * GET /covid
     * Returns all COVID entries.
     * 200 OK with list of all entries.
     */
    @GetMapping
    public ResponseEntity<List<CovidEntry>> getAll() {
        return ResponseEntity.ok(covidService.getAll());
    }

    /**
     * GET /covid/{id}
     * Returns the COVID entry with the given ID.
     * 200 OK if found, 404 Not Found if not.
     */
    @GetMapping("/{id}")
    public ResponseEntity<CovidEntry> getById(@PathVariable Long id) {
        Optional<CovidEntry> entry = covidService.getById(id);
        return entry
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // =========================================================
    // UPDATE (Full) - PUT /covid/{id}
    // =========================================================

    /**
     * PUT /covid/{id}
     * Fully replaces an existing COVID entry with new data.
     * 200 OK if updated, 404 Not Found if ID does not exist.
     *
     * Request body example:
     * {
     *   "country": "Australia",
     *   "active": 1500,
     *   "death": 350,
     *   "recovered": 90000
     * }
     */
    @PutMapping("/{id}")
    public ResponseEntity<CovidEntry> update(@PathVariable Long id,
                                             @RequestBody CovidEntry updatedEntry) {
        Optional<CovidEntry> existing = covidService.getById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        CovidEntry entry = existing.get();
        entry.setCountry(updatedEntry.getCountry());
        entry.setActive(updatedEntry.getActive());
        entry.setDeath(updatedEntry.getDeath());
        entry.setRecovered(updatedEntry.getRecovered());

        return ResponseEntity.ok(covidService.save(entry));
    }

    // =========================================================
    // PATCH (Partial) - PATCH /covid/{id}
    // =========================================================

    /**
     * PATCH /covid/{id}
     * Partially updates an existing COVID entry.
     * Only the fields provided in the request body are updated.
     * 200 OK if updated, 404 Not Found if ID does not exist.
     *
     * Request body example (only update active and death):
     * {
     *   "active": 999,
     *   "death": 50
     * }
     */
    @PatchMapping("/{id}")
    public ResponseEntity<CovidEntry> patch(@PathVariable Long id,
                                            @RequestBody Map<String, Object> fields) {
        Optional<CovidEntry> existing = covidService.getById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        CovidEntry entry = existing.get();

        // Only update fields that are present in the request body
        if (fields.containsKey("country")) {
            entry.setCountry((String) fields.get("country"));
        }
        if (fields.containsKey("active")) {
            entry.setActive(((Number) fields.get("active")).longValue());
        }
        if (fields.containsKey("death")) {
            entry.setDeath(((Number) fields.get("death")).longValue());
        }
        if (fields.containsKey("recovered")) {
            entry.setRecovered(((Number) fields.get("recovered")).longValue());
        }

        return ResponseEntity.ok(covidService.save(entry));
    }

    // =========================================================
    // DELETE - DELETE /covid/{id}
    // =========================================================

    /**
     * DELETE /covid/{id}
     * Deletes the COVID entry with the given ID.
     * 200 OK with confirmation message if deleted.
     * 404 Not Found if ID does not exist.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        if (covidService.getById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        covidService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Entry with id " + id + " deleted successfully."));
    }

    // =========================================================
    // QUERY ENDPOINTS
    // =========================================================

    /**
     * GET /covid/top5?by={field}
     * Returns the top 5 COVID entries sorted by the given field (descending).
     * 200 OK on success, 400 Bad Request if field is invalid.
     */
    @GetMapping("/top5")
    public ResponseEntity<?> getTop5(@RequestParam String by) {
        if (!covidService.isValidField(by)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid field: '" + by + "'. Valid fields: active, death, recovered."));
        }
        return ResponseEntity.ok(covidService.getTop5(by));
    }

    /**
     * GET /covid/total?by={field}
     * Returns the total sum for the given field across all entries.
     * 200 OK on success, 400 Bad Request if field is invalid.
     */
    @GetMapping("/total")
    public ResponseEntity<?> getTotal(@RequestParam String by) {
        if (!covidService.isValidField(by)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid field: '" + by + "'. Valid fields: active, death, recovered."));
        }
        return ResponseEntity.ok(Map.of("field", by, "total", covidService.getTotal(by)));
    }
}
