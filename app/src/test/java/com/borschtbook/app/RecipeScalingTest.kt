package com.borschtbook.app

import org.junit.Assert.assertEquals
import org.junit.Test

class RecipeScalingTest {
    @Test
    fun scalesIngredientAmountsForDoubledServings() {
        assertEquals(600.0, scaledAmount(300.0, baseServings = 4, targetServings = 8), 0.001)
    }

    @Test
    fun preservesAmountsForBaseServings() {
        assertEquals(180.0, scaledAmount(180.0, baseServings = 4, targetServings = 4), 0.001)
    }

    @Test
    fun formatsWholeAndFractionalAmounts() {
        assertEquals("2", formatAmount(2.0))
        assertEquals("1.5", formatAmount(1.5))
    }

    @Test
    fun roundsQuantitiesToNearestTenthInsteadOfTruncating() {
        assertEquals("2", formatAmount(1.99))
        assertEquals("1.9", formatAmount(1.94))
        assertEquals("2", formatAmount(1.99, ','))
    }

    @Test
    fun formatsDecimalsForRussianAndEnglish() {
        assertEquals("1,5", formatAmount(1.5, ','))
        assertEquals("1.5", formatAmount(1.5, '.'))
    }

    @Test
    fun localizesIngredientUnits() {
        assertEquals("г", displayUnit("г", english = false))
        assertEquals("g", displayUnit("г", english = true))
        assertEquals("tbsp", displayUnit("ст. л.", english = true))
    }

    @Test
    fun searchesEnglishIngredientNames() {
        assertEquals(listOf("borscht"), searchRecipes(RecipeCatalog.all, "beetroot", english = true).map { it.id })
    }

    @Test
    fun searchesRussianRecipeTitles() {
        assertEquals(listOf("pelmeni"), searchRecipes(RecipeCatalog.all, "пельмени", english = false).map { it.id })
    }

    @Test
    fun blankSearchReturnsEntireCatalogue() {
        assertEquals(RecipeCatalog.all, searchRecipes(RecipeCatalog.all, "  ", english = true))
    }

    @Test
    fun searchIsCaseInsensitiveAndTrimsWhitespace() {
        assertEquals(listOf("borscht"), searchRecipes(RecipeCatalog.all, "  BEETROOT ", english = true).map { it.id })
    }

    @Test
    fun catalogueContainsNineRecipesWithUniqueIds() {
        assertEquals(9, RecipeCatalog.all.size)
        assertEquals(9, RecipeCatalog.all.map { it.id }.toSet().size)
    }

    @Test
    fun everyRecipeHasIngredientsAndCookingSteps() {
        assertEquals(true, RecipeCatalog.all.all { it.ingredients.isNotEmpty() && it.steps.isNotEmpty() })
    }

    @Test
    fun classifiesAllNineRecipesIntoExpectedCategories() {
        assertEquals(4, RecipeCatalog.all.count { recipeCategory(it) == RecipeCategory.SOUP })
        assertEquals(2, RecipeCatalog.all.count { recipeCategory(it) == RecipeCategory.MAIN })
        assertEquals(2, RecipeCatalog.all.count { recipeCategory(it) == RecipeCategory.BAKED })
        assertEquals(1, RecipeCatalog.all.count { recipeCategory(it) == RecipeCategory.BREAKFAST })
    }

    @Test
    fun categoryLabelsAreLocalized() {
        assertEquals("Soups", RecipeCategory.SOUP.label(english = true))
        assertEquals("Супы", RecipeCategory.SOUP.label(english = false))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsZeroServings() {
        scaledAmount(100.0, baseServings = 4, targetServings = 0)
    }
}
