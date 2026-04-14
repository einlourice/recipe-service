package com.einlourice.recipe.service;

import com.einlourice.recipe.entity.Recipe;
import com.einlourice.recipe.mapper.RecipeMapper;
import com.einlourice.recipe.model.RecipeUpsertRequest;
import com.einlourice.recipe.repository.RecipeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RecipeServiceTest {

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private RecipeMapper recipeMapper;

    @InjectMocks
    private RecipeService recipeService;

    private RecipeUpsertRequest request;
    private Recipe recipe;

    @BeforeEach
    void setup() {
        request = new RecipeUpsertRequest();
        request.setTitle("Pasta");
        request.setVegetarian(true);
        request.setServings(2);
        request.setIngredients(List.of("Pasta", "Tomato"));
        request.setInstructions("Boil and mix.");

        recipe = new Recipe();
        recipe.setId(1L);
        recipe.setTitle(request.getTitle());
    }

    @Test
    void shouldReturnSavedRecipe() {
        when(recipeMapper.toEntity(any(RecipeUpsertRequest.class))).thenReturn(recipe);
        when(recipeRepository.save(any(Recipe.class))).thenReturn(recipe);

        Recipe result = recipeService.createRecipe(request);

        assertNotNull(result);
        assertEquals("Pasta", result.getTitle());
        verify(recipeMapper, times(1)).toEntity(request);
        verify(recipeRepository, times(1)).save(recipe);
    }

    @Test
    void shouldReturnUpdatedRecipe() {
        Long id = 1L;
        when(recipeRepository.findById(id)).thenReturn(Optional.of(recipe));
        when(recipeRepository.save(any(Recipe.class))).thenReturn(recipe);

        Optional<Recipe> result = recipeService.updateRecipe(id, request);

        assertTrue(result.isPresent());
        verify(recipeMapper, times(1)).updateEntityFromRequest(request, recipe);
        verify(recipeRepository, times(1)).save(recipe);
    }

    @Test
    void shouldReturnEmpty() {
        Long id = 1L;
        when(recipeRepository.findById(id)).thenReturn(Optional.empty());

        Optional<Recipe> result = recipeService.updateRecipe(id, request);

        assertFalse(result.isPresent());
        verify(recipeRepository, never()).save(any());
        verify(recipeMapper, never()).updateEntityFromRequest(any(), any());
    }
}
