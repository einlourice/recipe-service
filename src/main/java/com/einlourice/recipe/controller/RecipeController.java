package com.einlourice.recipe.controller;

import com.einlourice.recipe.entity.Recipe;
import com.einlourice.recipe.model.RecipeUpsertRequest;
import com.einlourice.recipe.model.RecipeSearchRequest;
import com.einlourice.recipe.repository.RecipeRepository;
import com.einlourice.recipe.service.RecipeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/api/recipes/v1")
@Tag(name = "Recipe Management", description = "APIs for managing recipes")
public class RecipeController {

    private final RecipeRepository recipeRepository;
    private final RecipeService recipeService;

    @Autowired
    RecipeController(RecipeRepository recipeRepository,
                     RecipeService recipeService){
        this.recipeRepository = recipeRepository;
        this.recipeService = recipeService;
    }

    @Operation(summary = "Get all recipes with optional filters")
    @GetMapping
    public ResponseEntity<List<Recipe>> getRecipes(@ModelAttribute RecipeSearchRequest request) {
        log.info("Fetching all the recipe: {}", request);

        Specification<Recipe> spec = recipeService.filterRecipes(request);

        return ResponseEntity.ok(recipeRepository.findAll(spec));
    }

    @Operation(summary = "Get a single recipe by ID")
    @GetMapping("/{id}")
    public ResponseEntity<Recipe> getRecipeById(@PathVariable Long id) {
        log.info("Fetching the recipe: {}", id);

        Optional<Recipe> recipe = recipeRepository.findById(id);
        return recipe.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Add a new recipe")
    @PostMapping
    public ResponseEntity<Recipe> createRecipe(@Valid @RequestBody RecipeUpsertRequest request) {
        Recipe createdRecipe = recipeService.createRecipe(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRecipe);
    }

    @Operation(summary = "Update an existing recipe")
    @PutMapping("/{id}")
    public ResponseEntity<Recipe> updateRecipe(
            @PathVariable Long id,
            @Valid @RequestBody RecipeUpsertRequest request) {
        log.info("Updating the recipe: {}", id);

        return recipeService.updateRecipe(id, request)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Remove a recipe")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecipe(@PathVariable Long id) {
        log.info("Deleting the recipe: {}", id);

        if (recipeRepository.existsById(id)) {
            recipeRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
