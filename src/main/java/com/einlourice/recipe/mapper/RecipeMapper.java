package com.einlourice.recipe.mapper;

import com.einlourice.recipe.entity.Recipe;
import com.einlourice.recipe.model.RecipeUpsertRequest;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RecipeMapper {

    Recipe toEntity(RecipeUpsertRequest request);

    void updateEntityFromRequest(RecipeUpsertRequest request, @MappingTarget Recipe entity);
}