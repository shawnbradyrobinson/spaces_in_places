package com.project1_sd_2.subfilter;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Gives the SubFilter table access to the database.
 */
public interface SubFilterRepository
        extends JpaRepository<SubFilter, Integer> {

    // Find all subfilters belonging to a main filter
    List<SubFilter> findByBaseIdOrderByIdAsc(int baseId);
}
