package com.einlourice.recipe.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    public void setup(){
        exceptionHandler = new GlobalExceptionHandler();
    }



    @Test
    void shouldHandleValidationExceptionsAndReturnErrorMap() {
        MethodArgumentNotValidException mockedException = mock(MethodArgumentNotValidException.class);
        BindingResult mockedBindingResult = mock(BindingResult.class);

        FieldError titleError = new FieldError(
                "recipeCreateRequest",
                "title",
                "Recipe title is mandatory"
        );
        FieldError servingsError = new FieldError(
                "recipeCreateRequest",
                "servings",
                "Servings must be at least 1"
        );

        when(mockedBindingResult.getAllErrors()).thenReturn(List.of(titleError, servingsError));
        when(mockedException.getBindingResult()).thenReturn(mockedBindingResult);

        Map<String, String> response = exceptionHandler.handleValidationExceptions(mockedException);

        assertThat(response)
                .isNotNull()
                .hasSize(2)
                .containsEntry("title", "Recipe title is mandatory")
                .containsEntry("servings", "Servings must be at least 1");
    }
}
