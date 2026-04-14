package com.einlourice.recipe.service;

import com.einlourice.recipe.entity.Recipe;
import com.einlourice.recipe.mapper.RecipeMapperImpl;
import com.einlourice.recipe.model.RecipeSearchRequest;
import com.einlourice.recipe.repository.RecipeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.domain.Specification;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({RecipeService.class, RecipeMapperImpl.class})
class RecipeServiceIntegrationTest {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private RecipeService recipeService;

    @BeforeEach
    void setup() {
        recipeRepository.deleteAll();

        Recipe recipe1 = new Recipe();
        recipe1.setTitle("Salad");
        recipe1.setVegetarian(true);
        recipe1.setServings(2);
        recipe1.setIngredients(List.of("Tomato", "Lettuce"));
        recipe1.setInstructions("Chop and mix in a bowl.");

        Recipe recipe2 = new Recipe();
        recipe2.setTitle("Adobo");
        recipe2.setVegetarian(false);
        recipe2.setServings(4);
        recipe2.setIngredients(List.of("Chicken", "Potato", "Garlic", "Soy Sauce"));
        recipe2.setInstructions("Boil all ingredients in a large pot for 30 mins.");

        Recipe recipe3 = new Recipe();
        recipe3.setTitle("Potato Soup");
        recipe3.setVegetarian(true);
        recipe3.setServings(4);
        recipe3.setIngredients(List.of("Potato", "Carrot", "Onion"));
        recipe3.setInstructions("Boil all ingredients in a large pot.");

        recipeRepository.saveAll(List.of(recipe1, recipe2, recipe3));
    }

    @Test
    void shouldReturnAllRecipesWhenRequestIsNull() {
        Specification<Recipe> spec = recipeService.filterRecipes(null);
        List<Recipe> results = recipeRepository.findAll(spec);

        assertThat(results).hasSize(3);
    }

    @Test
    void shouldFilterByVegetarian() {
        RecipeSearchRequest request = new RecipeSearchRequest();
        request.setVegetarian(true);

        Specification<Recipe> spec = recipeService.filterRecipes(request);
        List<Recipe> results = recipeRepository.findAll(spec);

        assertThat(results).hasSize(2)
                .extracting(Recipe::getTitle)
                .containsExactlyInAnyOrder("Salad", "Potato Soup");
    }

    @Test
    void shouldFilterByServings() {
        RecipeSearchRequest request = new RecipeSearchRequest();
        request.setServings(4);

        Specification<Recipe> spec = recipeService.filterRecipes(request);
        List<Recipe> results = recipeRepository.findAll(spec);

        assertThat(results).hasSize(2)
                .extracting(Recipe::getTitle)
                .containsExactlyInAnyOrder("Adobo", "Potato Soup");
    }

    @Test
    void shouldFilterByInstructionKeyword() {
        RecipeSearchRequest request = new RecipeSearchRequest();
        request.setInstructionSearch("pot");

        Specification<Recipe> spec = recipeService.filterRecipes(request);
        List<Recipe> results = recipeRepository.findAll(spec);

        assertThat(results).hasSize(2)
                .extracting(Recipe::getTitle)
                .containsExactly("Adobo", "Potato Soup");
    }

    @Test
    void shouldFilterByIncludedIngredients() {
        RecipeSearchRequest request = new RecipeSearchRequest();
        request.setIncludeIngredients(List.of("Potato"));

        Specification<Recipe> spec = recipeService.filterRecipes(request);
        List<Recipe> results = recipeRepository.findAll(spec);

        assertThat(results).hasSize(2)
                .extracting(Recipe::getTitle)
                .containsExactlyInAnyOrder("Adobo", "Potato Soup");
    }

    @Test
    void shouldFilterByExcludedIngredients() {
        RecipeSearchRequest request = new RecipeSearchRequest();
        request.setExcludeIngredients(List.of("Garlic"));

        Specification<Recipe> spec = recipeService.filterRecipes(request);
        List<Recipe> results = recipeRepository.findAll(spec);

        assertThat(results).hasSize(2)
                .extracting(Recipe::getTitle)
                .containsExactlyInAnyOrder("Salad", "Potato Soup");
    }

    @Test
    void shouldApplyMultipleFiltersSimultaneously() {
        RecipeSearchRequest request = new RecipeSearchRequest();
        request.setVegetarian(true);
        request.setServings(4);

        Specification<Recipe> spec = recipeService.filterRecipes(request);
        List<Recipe> results = recipeRepository.findAll(spec);

        assertThat(results).hasSize(1)
                .extracting(Recipe::getTitle)
                .containsExactly("Potato Soup");
    }
}