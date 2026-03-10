package com.covid.api.service;


import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;

import com.covid.api.model.CovidEntry;
import com.covid.api.repository.CovidRepository;

@Service
public class CovidService {

    private static final Set<String> VALID_FIELDS = Set.of("active", "death", "recovered");

    private final CovidRepository repository;

    public CovidService(CovidRepository repository) {
        this.repository = repository;
    }

    /** Return all entries. */
    public List<CovidEntry> getAll() {
        return repository.findAll();
    }

    /** Return a single entry by ID. */
    public Optional<CovidEntry> getById(Long id) {
        return repository.findById(id);
    }

    /** Save (create or update) an entry. */
    public CovidEntry save(CovidEntry entry) {
        return repository.save(entry);
    }

    /** Delete an entry by ID. */
    public void delete(Long id) {
        repository.deleteById(id);
    }

    /** Return top 5 entries sorted by the given field descending. */
    public List<CovidEntry> getTop5(String by) {
        validateField(by);
        return switch (by.toLowerCase()) {
            case "active"    -> repository.findTop5ByOrderByActiveDesc();
            case "death"     -> repository.findTop5ByOrderByDeathDesc();
            case "recovered" -> repository.findTop5ByOrderByRecoveredDesc();
            default          -> throw new IllegalArgumentException("Invalid field: " + by);
        };
    }

    /** Return the total sum of the given field across all entries. */
    public long getTotal(String by) {
        validateField(by);
        Long result = switch (by.toLowerCase()) {
            case "active"    -> repository.sumActive();
            case "death"     -> repository.sumDeath();
            case "recovered" -> repository.sumRecovered();
            default          -> throw new IllegalArgumentException("Invalid field: " + by);
        };
        return result != null ? result : 0L;
    }

    /** Returns true if the field name is valid. */
    public boolean isValidField(String by) {
        return by != null && VALID_FIELDS.contains(by.toLowerCase());
    }

    private void validateField(String by) {
        if (!isValidField(by)) {
            throw new IllegalArgumentException("Invalid field: " + by);
        }
    }

}
