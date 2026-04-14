package com.einlourice.recipe.controller;

import com.einlourice.recipe.entity.Recipe;
import com.einlourice.recipe.model.RecipeUpsertRequest;
import com.einlourice.recipe.repository.RecipeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RecipeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private JsonMapper jsonMapper;

    private Recipe savedRecipe1;
    private Recipe savedRecipe2;

    @BeforeEach
    void setup() {
        recipeRepository.deleteAll();

        Recipe recipe1 = new Recipe();
        recipe1.setTitle("Bland Pasta");
        recipe1.setVegetarian(true);
        recipe1.setServings(2);
        recipe1.setIngredients(List.of("Pasta", "Tomato Sauce", "Cheese"));
        recipe1.setInstructions("Boil pasta, add sauce and cheese.");

        Recipe recipe2 = new Recipe();
        recipe2.setTitle("Grilled Chicken");
        recipe2.setVegetarian(false);
        recipe2.setServings(4);
        recipe2.setIngredients(List.of("Chicken", "Salt", "Pepper", "Oil"));
        recipe2.setInstructions("Marinate and grill for 20 minutes.");

        savedRecipe1 = recipeRepository.save(recipe1);
        savedRecipe2 = recipeRepository.save(recipe2);
    }

    @Test
    void shouldCreateNewRecipe() throws Exception {
        RecipeUpsertRequest request = new RecipeUpsertRequest();
        request.setTitle("Pancakes");
        request.setVegetarian(true);
        request.setServings(4);
        request.setIngredients(List.of("Flour", "Milk", "Eggs"));
        request.setInstructions("Mix and fry in a pan.");

        mockMvc.perform(post("/api/recipes/v1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value("Pancakes"))
                .andExpect(jsonPath("$.vegetarian").value(true));
    }

    @Test
    void shouldGetAllRecipesWithoutFilters() throws Exception {
        mockMvc.perform(get("/api/recipes/v1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void shouldGetRecipesWithFilters() throws Exception {
        mockMvc.perform(get("/api/recipes/v1?vegetarian=true&servings=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Bland Pasta"));
    }

    @Test
    void shouldGetRecipesWithIncludeIngredientsFilters() throws Exception {
        mockMvc.perform(get("/api/recipes/v1?includeIngredients=Pasta&includeIngredients=Cheese"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Bland Pasta"));
    }

    @Test
    void shouldGetRecipesWithIncorrectIncludeIngredientsFilters() throws Exception {
        mockMvc.perform(get("/api/recipes/v1?includeIngredients=Pasta&includeIngredients=Pesto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void shouldGetRecipesWithExcludeIngredientsFilters() throws Exception {
        mockMvc.perform(get("/api/recipes/v1?excludeIngredients=Pasta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Grilled Chicken"));
    }

    @Test
    void shouldGetRecipesWithMixedFilters() throws Exception {
        mockMvc.perform(get("/api/recipes/v1?excludeIngredients=Pasta&includeIngredients=Pesto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void shouldGetRecipesWithInstructionFilters() throws Exception {
        mockMvc.perform(get("/api/recipes/v1?instructionSearch=mArinate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Grilled Chicken"));
    }

    @Test
    void shouldGetRecipeById() throws Exception {
        mockMvc.perform(get("/api/recipes/v1/" + savedRecipe1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Bland Pasta"));
    }

    @Test
    void shouldReturn404WhenRecipeNotFound() throws Exception {
        mockMvc.perform(get("/api/recipes/v1/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateExistingRecipe() throws Exception {
        RecipeUpsertRequest updateRequest = new RecipeUpsertRequest();
        updateRequest.setTitle("Updated Chicken");
        updateRequest.setVegetarian(false);
        updateRequest.setServings(5);
        updateRequest.setIngredients(List.of("Chicken", "BBQ Sauce"));
        updateRequest.setInstructions("Grill with BBQ sauce.");

        mockMvc.perform(put("/api/recipes/v1/" + savedRecipe2.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Chicken"))
                .andExpect(jsonPath("$.servings").value(5));

        Recipe updatedInDb = recipeRepository.findById(savedRecipe2.getId()).orElseThrow();
        assertThat(updatedInDb.getTitle()).isEqualTo("Updated Chicken");
        assertThat(updatedInDb.getServings()).isEqualTo(5);
    }

    @Test
    void shouldDeleteRecipe() throws Exception {
        mockMvc.perform(delete("/api/recipes/v1/" + savedRecipe1.getId()))
                .andExpect(status().isNoContent());

        assertThat(recipeRepository.existsById(savedRecipe1.getId())).isFalse();
    }

    @Test
    void shouldReturn404WhenDeletingNonExistentRecipe() throws Exception {
        mockMvc.perform(delete("/api/recipes/v1/999"))
                .andExpect(status().isNotFound());
    }
}