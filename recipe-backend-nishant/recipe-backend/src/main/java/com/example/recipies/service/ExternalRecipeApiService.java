package com.example.recipies.service;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.retry.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.function.Supplier;

/**
 * Service for external API calls with Circuit Breaker and Retry patterns.
 * Follows Single Responsibility Principle - handles only external API interactions.
 */
@Service
public class ExternalRecipeApiService {

    private static final Logger logger = LoggerFactory.getLogger(ExternalRecipeApiService.class);
    private static final String EXTERNAL_API_URL = "https://dummyjson.com/recipes";

    private final RestTemplate restTemplate;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public ExternalRecipeApiService(RestTemplate restTemplate,
                                   CircuitBreaker recipeApiCircuitBreaker,
                                   Retry recipeApiRetry) {
        this.restTemplate = restTemplate;
        this.circuitBreaker = recipeApiCircuitBreaker;
        this.retry = recipeApiRetry;
    }

    /**
     * Fetches recipes from external API with Circuit Breaker and Retry protection.
     * 
     * @return ApiResponse containing list of recipes
     * @throws Exception if API call fails after all retries or circuit is open
     */
    public RecipeService.ApiResponse fetchRecipesFromApi() throws Exception {
        Supplier<ResponseEntity<RecipeService.ApiResponse>> decoratedSupplier = 
            CircuitBreaker.decorateSupplier(circuitBreaker,
                Retry.decorateSupplier(retry, () -> {
                    logger.info("Attempting to fetch recipes from external API: {}", EXTERNAL_API_URL);
                    ResponseEntity<RecipeService.ApiResponse> response = 
                        restTemplate.getForEntity(EXTERNAL_API_URL, RecipeService.ApiResponse.class);
                    logger.info("Successfully fetched recipes from external API");
                    return response;
                }));

        try {
            ResponseEntity<RecipeService.ApiResponse> response = decoratedSupplier.get();
            return response.getBody();
        } catch (CallNotPermittedException e) {
            logger.error("Circuit breaker is OPEN. External API calls are temporarily blocked.", e);
            throw new Exception("External API is currently unavailable. Please try again later.", e);
        } catch (Exception e) {
            logger.error("Failed to fetch recipes from external API after retries", e);
            throw new Exception("Error fetching recipes from external API: " + e.getMessage(), e);
        }
    }
}

