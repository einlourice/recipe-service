package com.einlourice.recipe.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class RecipeUpsertRequest {

    @NotBlank(message = "Recipe title is mandatory")
    private String title;

    @NotNull(message = "Vegetarian status must be specified")
    private Boolean vegetarian;

    @Min(value = 1, message = "Servings must be at least 1")
    private int servings;

    @NotEmpty(message = "At least one ingredient is required")
    private List<String> ingredients;

    @NotBlank(message = "Instructions cannot be empty")
    private String instructions;
}
