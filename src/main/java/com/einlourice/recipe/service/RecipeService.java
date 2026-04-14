package com.einlourice.recipe.service;

import com.einlourice.recipe.entity.Recipe;
import com.einlourice.recipe.mapper.RecipeMapper;
import com.einlourice.recipe.model.RecipeUpsertRequest;
import com.einlourice.recipe.model.RecipeSearchRequest;
import com.einlourice.recipe.repository.RecipeRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final RecipeMapper recipeMapper;

    @Autowired
    RecipeService(RecipeRepository recipeRepository,
                     RecipeMapper recipeMapper){
        this.recipeRepository = recipeRepository;
        this.recipeMapper = recipeMapper;
    }

    @Transactional
    public Recipe createRecipe(RecipeUpsertRequest request) {
        Recipe recipe = recipeMapper.toEntity(request);
        return recipeRepository.save(recipe);
    }

    @Transactional
    public Optional<Recipe> updateRecipe(Long id, RecipeUpsertRequest request) {
        return recipeRepository.findById(id)
                .map(existingRecipe -> {
                    recipeMapper.updateEntityFromRequest(request, existingRecipe);

                    return recipeRepository.save(existingRecipe);
                });
    }

    public Specification<Recipe> filterRecipes(RecipeSearchRequest request) {
        if (request == null) {
            return  (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();
        }

        return Specification.where(isVegetarian(request.getVegetarian()))
                .and(hasServings(request.getServings()))
                .and(instructionContains(request.getInstructionSearch()))
                .and(includesIngredients(request.getIncludeIngredients()))
                .and(excludesIngredients(request.getExcludeIngredients()));
    }

    private Specification<Recipe> isVegetarian(Boolean isVegetarian) {
        return (root, query, cb) -> isVegetarian == null ? null :
                cb.equal(root.get("vegetarian"), isVegetarian);
    }

    private Specification<Recipe> hasServings(Integer servings) {
        return (root, query, cb) -> servings == null ? null :
                cb.equal(root.get("servings"), servings);
    }

    private Specification<Recipe> instructionContains(String text) {
        return (root, query, cb) -> !StringUtils.hasText(text) ? null :
                cb.like(cb.lower(root.get("instructions")), "%" + text.toLowerCase() + "%");
    }

    private Specification<Recipe> includesIngredients(List<String> ingredients) {
        return (root, query, cb) -> {
            if (ingredients == null || ingredients.isEmpty()) return null;

            return cb.and(ingredients.stream()
                    .map(ingredient -> cb.isMember(ingredient, root.get("ingredients")))
                    .toArray(Predicate[]::new));
        };
    }

    private Specification<Recipe> excludesIngredients(List<String> ingredients) {
        return (root, query, cb) -> {
            if (ingredients == null || ingredients.isEmpty()) return null;

            return cb.and(ingredients.stream()
                    .map(ingredient -> cb.isNotMember(ingredient, root.get("ingredients")))
                    .toArray(Predicate[]::new));
        };
    }
}
