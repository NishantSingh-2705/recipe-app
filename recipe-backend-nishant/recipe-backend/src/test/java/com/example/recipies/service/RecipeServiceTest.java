package com.example.recipies.service;

import com.example.recipies.model.*;
import com.example.recipies.repository.RecipeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private RecipeService recipeService;

    private RecipeService.ApiResponse apiResponse;

    @BeforeEach
    void setup() {
        Recipe recipe = new Recipe();
        recipe.setId(1L);
        recipe.setName("Test Recipe");

        Ingredient ing = new Ingredient();
        Instruction ins = new Instruction();
        Tag tag = new Tag();
        MealType mealType = new MealType();

        List<Ingredient> ingredients = new ArrayList<>();
        ingredients.add(ing);
        recipe.setIngredients(ingredients);

        List<Instruction> instructions = new ArrayList<>();
        instructions.add(ins);
        recipe.setInstructions(instructions);

        List<Tag> tags = new ArrayList<>();
        tags.add(tag);
        recipe.setTags(tags);

        List<MealType> mealTypes = new ArrayList<>();
        mealTypes.add(mealType);
        recipe.setMealType(mealTypes);

        apiResponse = new RecipeService.ApiResponse();
        List<Recipe> list = new ArrayList<>();
        list.add(recipe);
        apiResponse.setRecipes(list);
    }

    @Test
    void saveRecipesFromApi_setsBackReferences_andSaves() {
        recipeService.saveRecipesFromApi(apiResponse);

        ArgumentCaptor<Recipe> captor = ArgumentCaptor.forClass(Recipe.class);
        verify(recipeRepository, times(1)).save(captor.capture());
        Recipe saved = captor.getValue();

        assertThat(saved.getIngredients().get(0).getRecipe()).isEqualTo(saved);
        assertThat(saved.getInstructions().get(0).getRecipe()).isEqualTo(saved);
        assertThat(saved.getTags().get(0).getRecipe()).isEqualTo(saved);
        assertThat(saved.getMealType().get(0).getRecipe()).isEqualTo(saved);
    }

    @Test
    void loadRecipesToDB_success_returnsSuccessMessage() {
        ResponseEntity<RecipeService.ApiResponse> response = new ResponseEntity<>(apiResponse, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(RecipeService.ApiResponse.class))).thenReturn(response);

        String result = recipeService.loadRecipesToDB();

        verify(recipeRepository, times(1)).save(any(Recipe.class));
        assertThat(result).contains("Successfully loaded 1 recipes");
    }

    @Test
    void loadRecipesToDB_apiReturnsNull_returnsNoDataMessage() {
        ResponseEntity<RecipeService.ApiResponse> response = new ResponseEntity<>(null, HttpStatus.OK);
        when(restTemplate.getForEntity(anyString(), eq(RecipeService.ApiResponse.class))).thenReturn(response);

        String result = recipeService.loadRecipesToDB();

        verify(recipeRepository, never()).save(any());
        assertThat(result).isEqualTo("No data found from API.");
    }

    @Test
    void loadRecipesToDB_exception_returnsErrorMessage() {
        when(restTemplate.getForEntity(anyString(), eq(RecipeService.ApiResponse.class)))
                .thenThrow(new RuntimeException("boom"));

        String result = recipeService.loadRecipesToDB();
        assertThat(result).contains("Error loading data: boom");
    }
}


