package com.example.recipies.service;

import com.example.recipies.model.*;
import com.example.recipies.repository.RecipeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service for managing recipes with separation of concerns.
 * Follows Single Responsibility Principle - handles recipe business logic.
 * Uses Dependency Inversion Principle - depends on abstractions (ExternalRecipeApiService).
 */
@Service
public class RecipeService {

    private static final Logger logger = LoggerFactory.getLogger(RecipeService.class);

    private final RecipeRepository recipeRepository;
    private final ExternalRecipeApiService externalRecipeApiService;

    public RecipeService(RecipeRepository recipeRepository, 
                        ExternalRecipeApiService externalRecipeApiService) {
        this.recipeRepository = recipeRepository;
        this.externalRecipeApiService = externalRecipeApiService;
    }

    public void saveRecipesFromApi(ApiResponse apiResponse) {
        List<Recipe> recipes = apiResponse.getRecipes();

        for (Recipe recipe : recipes) {
            if (recipe.getIngredients() != null) {
                for (Ingredient ingredient : recipe.getIngredients()) {
                    ingredient.setRecipe(recipe); // 🔗 set back reference
                }
            }
            if (recipe.getInstructions() != null) {
                for (Instruction instruction : recipe.getInstructions()) {
                    instruction.setRecipe(recipe);
                }
            }
            if (recipe.getTags() != null) {
                for (Tag tag : recipe.getTags()) {
                    tag.setRecipe(recipe);
                }
            }
            if (recipe.getMealType() != null) {
                for (MealType mealType : recipe.getMealType()) {
                    mealType.setRecipe(recipe);
                }
            }

            recipeRepository.save(recipe); // 🧾 Save full tree
        }
    }

    /**
     * Loads recipes from external API into database with resilience patterns.
     * Uses Circuit Breaker and Retry via ExternalRecipeApiService.
     * 
     * @return Success message with count of loaded recipes
     */
    public String loadRecipesToDB() {
        try {
            ApiResponse apiResponse = externalRecipeApiService.fetchRecipesFromApi();

            if (apiResponse != null && apiResponse.getRecipes() != null && !apiResponse.getRecipes().isEmpty()) {
                saveRecipesFromApi(apiResponse);
                int count = apiResponse.getRecipes().size();
                logger.info("Successfully loaded {} recipes into the database", count);
                return "Successfully loaded " + count + " recipes into the DB.";
            } else {
                logger.warn("No recipes found in API response");
                return "No data found from API.";
            }

        } catch (Exception e) {
            logger.error("Error loading recipes from external API", e);
            return "Error loading data: " + e.getMessage();
        }
    }

    public List<Recipe> searchRecipes(String query) {
        return recipeRepository.searchByNameOrCuisine(query);
    }

    public List<Recipe> allRecipes() {
        return recipeRepository.findAll();
    }

    public Optional<Recipe> getRecipeById(Long id){
        return recipeRepository.findById(id);
    }

    /**
     * Response DTO for external API.
     * Follows Open/Closed Principle - can be extended without modifying existing code.
     */
    public static class ApiResponse {
        private List<Recipe> recipes;

        public List<Recipe> getRecipes() {
            return recipes;
        }

        public void setRecipes(List<Recipe> recipes) {
            this.recipes = recipes;
        }
    }
}
