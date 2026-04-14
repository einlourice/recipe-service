package com.einlourice.recipe.model;

import lombok.Data;
import java.util.List;

@Data
public class RecipeSearchRequest {
    private Boolean vegetarian;
    private Integer servings;
    private List<String> includeIngredients;
    private List<String> excludeIngredients;
    private String instructionSearch;
}
