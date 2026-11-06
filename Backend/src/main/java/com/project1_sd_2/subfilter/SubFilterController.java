
package com.project1_sd_2.subfilter;

import com.project1_sd_2.pin.PinRepository;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * Handles requests involving subfilters.
 */
@RestController
@RequestMapping("/subFilter")
public class SubFilterController {

    @Autowired
    private SubFilterRepository subFilterRepository;

    @Autowired
    private PinRepository pinRepository;

    /**
     * Get ALL subfilters.
     */
    @GetMapping("/all")
    public List<SubFilter> getAllSubFilters() {
        return subFilterRepository.findAll();
    }

    /**
     * Get a specific subfilter by its ID.
     */
    @GetMapping("/id/{id}")
    public SubFilter getSubFilterById(@PathVariable int id) {
        return requireSubFilter(id);
    }

    /**
     * Get all subfilters belonging to one main filter.
     * This endpoint is used by the frontend.
     */
    @GetMapping("/{baseId}")
    public List<SubFilter> getSubFiltersByBaseId(
            @PathVariable int baseId) {

        validateBaseId(baseId);

        return subFilterRepository
                .findByBaseIdOrderByIdAsc(baseId);
    }

    /**
     * Create a new subfilter.
     *
     * Example:
     * {
     *   "name": "Basketball",
     *   "baseId": 0
     * }
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubFilter createSubFilter(
            @RequestBody SubFilter request) {

        validate(request);

        SubFilter subFilter = new SubFilter();

        subFilter.setName(request.getName().trim());
        subFilter.setBaseId(request.getBaseId());

        return subFilterRepository.save(subFilter);
    }

    /**
     * Update an existing subfilter.
     * Updates both the name and baseId.
     */
    @PutMapping("/{id}")
    @Transactional
    public SubFilter updateSubFilter(
            @PathVariable int id,
            @RequestBody SubFilter request) {

        validate(request);

        SubFilter existing = requireSubFilter(id);

        // Prevent breaking existing pin relationships
        if (existing.getBaseId() != request.getBaseId()
                && pinRepository.existsBySubFilter_Id(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot change main filter while pins use this subfilter"
            );
        }

        existing.setName(request.getName().trim());
        existing.setBaseId(request.getBaseId());

        return subFilterRepository.save(existing);
    }

    /**
     * Partially update a subfilter.
     * Only changes the fields provided.
     */
    @PatchMapping("/{id}")
    @Transactional
    public SubFilter patchSubFilter(
            @PathVariable int id,
            @RequestBody Map<String, Object> changes) {

        SubFilter existing = requireSubFilter(id);

        // Update name if provided
        if (changes.containsKey("name")) {

            Object value = changes.get("name");

            if (!(value instanceof String)
                    || ((String) value).trim().isEmpty()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Name must not be empty"
                );
            }

            existing.setName(((String) value).trim());
        }

        // Update baseId if provided
        if (changes.containsKey("baseId")) {

            Object value = changes.get("baseId");

            if (!(value instanceof Integer)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "baseId must be an integer"
                );
            }

            int baseId = (Integer) value;

            validateBaseId(baseId);

            if (existing.getBaseId() != baseId
                    && pinRepository.existsBySubFilter_Id(id)) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Cannot change main filter while pins use this subfilter"
                );
            }

            existing.setBaseId(baseId);
        }

        return subFilterRepository.save(existing);
    }

    /**
     * Delete a subfilter.
     * Does not delete pins associated with it.
     */
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> deleteSubFilter(
            @PathVariable int id) {

        requireSubFilter(id);

        // Do not delete subfilters currently used by pins
        if (pinRepository.existsBySubFilter_Id(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Subfilter is assigned to one or more pins"
            );
        }

        subFilterRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    /**
     * Helper method to find a subfilter or return 404.
     */
    private SubFilter requireSubFilter(int id) {

        return subFilterRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Subfilter not found: " + id
                        )
                );
    }

    /**
     * Validate the request body.
     */
    private void validate(SubFilter request) {

        if (request == null
                || request.getName() == null
                || request.getName().trim().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Subfilter name is required"
            );
        }

        validateBaseId(request.getBaseId());
    }

    /**
     * Main filters are currently indexed from 0 to 3.
     */
    private void validateBaseId(int baseId) {

        if (baseId < 0 || baseId > 3) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "baseId must be 0, 1, 2, or 3"
            );
        }
    }
}
