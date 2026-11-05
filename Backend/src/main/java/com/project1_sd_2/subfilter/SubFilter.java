package com.project1_sd_2.subfilter;

import jakarta.persistence.*;

/**
 * Represents a subfilter belonging to one of the
 * four main filter categories.
 */
@Entity
@Table(name = "sub_filters")
public class SubFilter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(name = "base_id", nullable = false)
    private int baseId;

    public SubFilter() {
    }

    // Getters and Setters

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getBaseId() {
        return baseId;
    }

    public void setBaseId(int baseId) {
        this.baseId = baseId;
    }
}
