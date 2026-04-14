package com.einlourice.recipe.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Data
@Entity
public class Recipe {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private boolean vegetarian;

    private int servings;

    @ElementCollection
    private List<String> ingredients;

    @Column(columnDefinition = "TEXT")
    private String instructions;
}