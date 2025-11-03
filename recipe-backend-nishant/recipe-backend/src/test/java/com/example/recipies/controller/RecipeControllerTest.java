package com.example.recipies.controller;

import com.example.recipies.configuration.GlobalExceptionHandler;
import com.example.recipies.model.Recipe;
import com.example.recipies.service.RecipeService;
import com.example.recipies.filter.JwtAuthenticationFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = RecipeController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class RecipeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RecipeService recipeService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void allRecipes_returnsList() throws Exception {
        Recipe r = new Recipe();
        r.setId(1L);
        r.setName("Pasta");
        List<Recipe> list = Arrays.asList(r);
        when(recipeService.allRecipes()).thenReturn(list);

        mockMvc.perform(get("/recipe/all").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Pasta")));
    }

    @Test
    void getRecipeById_notFound_returns404() throws Exception {
        when(recipeService.getRecipeById(anyLong())).thenReturn(Optional.empty());

        mockMvc.perform(get("/recipe/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("Recipe not found")));
    }

    @Test
    void searchRecipes_returnsOk() throws Exception {
        when(recipeService.searchRecipes("x")).thenReturn(Arrays.asList());
        mockMvc.perform(get("/recipe/search").param("query", "x"))
                .andExpect(status().isOk());
    }

    @Test
    void loadData_returnsOkWithMessage() throws Exception {
        when(recipeService.loadRecipesToDB()).thenReturn("Successfully loaded 10 recipes into the DB.");

        mockMvc.perform(post("/recipe/load"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Successfully loaded")));
    }
}


