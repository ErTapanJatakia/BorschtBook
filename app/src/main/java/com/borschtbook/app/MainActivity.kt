package com.borschtbook.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BorschtBookApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BorschtBookApp() {
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("borschtbook_preferences", android.content.Context.MODE_PRIVATE) }
    var english by rememberSaveable { mutableStateOf(preferences.getBoolean("english", false)) }
    var selectedRecipeId by rememberSaveable { mutableStateOf<String?>(null) }
    var servings by rememberSaveable { mutableIntStateOf(4) }
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    var timerSeconds by rememberSaveable { mutableIntStateOf(0) }
    var timerRunning by rememberSaveable { mutableStateOf(false) }
    var checkedIngredients by remember { mutableStateOf(preferences.getStringSet("checked_ingredients", emptySet()).orEmpty().toSet()) }

    val recipe = RecipeCatalog.all.firstOrNull { it.id == selectedRecipeId }
    val title = if (english) "BorschtBook" else "БорщБук"

    LaunchedEffect(timerRunning) {
        while (timerRunning && timerSeconds > 0) {
            delay(1_000)
            timerSeconds -= 1
        }
        if (timerSeconds == 0) timerRunning = false
    }

    BackHandler(enabled = recipe != null) {
        selectedRecipeId = null
        timerRunning = false
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(title, fontWeight = FontWeight.SemiBold) },
                        actions = {
                            TextButton(onClick = {
                                english = !english
                                preferences.edit().putBoolean("english", english).apply()
                            }) {
                                Text(if (english) "РУС" else "ENG")
                            }
                        }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (recipe == null) {
                        RecipeList(
                            english = english,
                            onRecipeClick = { id ->
                                selectedRecipeId = id
                                val selected = RecipeCatalog.all.first { it.id == id }
                                servings = preferences.getInt("servings_$id", selected.baseServings).coerceIn(1, 20)
                                stepIndex = 0
                                checkedIngredients = preferences.getStringSet("checked_ingredients", emptySet()).orEmpty().filterTo(mutableSetOf()) { it.startsWith("$id-") }
                                timerSeconds = 0
                                timerRunning = false
                            }
                        )
                    } else {
                        RecipeDetails(
                            recipe = recipe,
                            english = english,
                            servings = servings,
                            stepIndex = stepIndex,
                            timerSeconds = timerSeconds,
                            timerRunning = timerRunning,
                            checkedIngredients = checkedIngredients,
                            onBack = {
                                selectedRecipeId = null
                                timerRunning = false
                            },
                            onServingsChange = {
                                servings = it
                                preferences.edit().putInt("servings_${recipe.id}", it).apply()
                            },
                            onIngredientToggle = { key ->
                                checkedIngredients = (if (key in checkedIngredients) {
                                    checkedIngredients - key
                                } else {
                                    checkedIngredients + key
                                }).also { updated ->
                                    val stored = preferences.getStringSet("checked_ingredients", emptySet()).orEmpty().toMutableSet()
                                    if (key in updated) stored.add(key) else stored.remove(key)
                                    preferences.edit().putStringSet("checked_ingredients", stored).apply()
                                }
                            },
                            onStepChange = { stepIndex = it },
                            onTimerStart = { minutes ->
                                timerSeconds = minutes * 60
                                timerRunning = true
                            },
                            onTimerToggle = { timerRunning = !timerRunning },
                            onTimerReset = {
                                timerRunning = false
                                timerSeconds = 0
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeList(
    english: Boolean,
    onRecipeClick: (String) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(RecipeCategory.ALL) }
    val filteredRecipes = remember(searchQuery, english, selectedCategory) {
        searchRecipes(RecipeCatalog.all, searchQuery, english)
            .filter { selectedCategory == RecipeCategory.ALL || recipeCategory(it) == selectedCategory }
    }
    Column(
        modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = if (english) "Traditional recipes, ready offline" else "Традиционные рецепты всегда под рукой",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = if (english) "Choose a dish to see ingredients and cooking steps." else "Выберите блюдо, чтобы посмотреть ингредиенты и этапы приготовления.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RecipeCategory.values().forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category.label(english)) }
                )
            }
        }
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            singleLine = true,
            label = { Text(if (english) "Search recipes or ingredients" else "Поиск рецептов и ингредиентов") }
        )
        if (filteredRecipes.isEmpty()) {
            Text(
                text = if (english) "No recipes found. Try another name or ingredient." else "Рецепты не найдены. Попробуйте другое название или ингредиент.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(filteredRecipes, key = { _, item -> item.id }) { _, item ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onRecipeClick(item.id) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (english) item.titleEn else item.titleRu,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (english) item.descriptionEn else item.descriptionRu,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Text(
                            text = if (english) "About ${item.totalMinutes} min · ${item.baseServings} servings" else "Около ${item.totalMinutes} мин · ${item.baseServings} порц.",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeDetails(
    recipe: Recipe,
    english: Boolean,
    servings: Int,
    stepIndex: Int,
    timerSeconds: Int,
    timerRunning: Boolean,
    checkedIngredients: Set<String>,
    onBack: () -> Unit,
    onServingsChange: (Int) -> Unit,
    onIngredientToggle: (String) -> Unit,
    onStepChange: (Int) -> Unit,
    onTimerStart: (Int) -> Unit,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit
) {
    val currentStep = recipe.steps[stepIndex.coerceIn(recipe.steps.indices)]
    val checkedCount = recipe.ingredients.indices.count { "${recipe.id}-$it" in checkedIngredients }
    val minutes = timerSeconds / 60
    val seconds = timerSeconds % 60

    LazyColumn(
        modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TextButton(onClick = onBack) {
                Text(if (english) "← All recipes" else "← Все рецепты")
            }
            Text(
                text = if (english) recipe.titleEn else recipe.titleRu,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (english) recipe.descriptionEn else recipe.descriptionRu,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = if (english) "Preparation: about ${recipe.totalMinutes} min" else "Время приготовления: около ${recipe.totalMinutes} мин",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(if (english) "Servings" else "Количество порций", style = MaterialTheme.typography.titleMedium)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        OutlinedButton(onClick = { onServingsChange((servings - 1).coerceAtLeast(1)) }, enabled = servings > 1) {
                            Text("−")
                        }
                        Text("$servings", style = MaterialTheme.typography.headlineSmall)
                        OutlinedButton(onClick = { onServingsChange((servings + 1).coerceAtMost(20)) }, enabled = servings < 20) {
                            Text("+")
                        }
                    }
                    Text(
                        text = if (english) "Ingredient quantities adjust automatically." else "Количество ингредиентов пересчитывается автоматически.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
        item {
            Text(
                text = if (english) "Ingredients · $checkedCount/${recipe.ingredients.size} checked" else "Ингредиенты · $checkedCount/${recipe.ingredients.size} отмечено",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
        itemsIndexed(recipe.ingredients) { index, ingredient ->
            val key = "${recipe.id}-$index"
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onIngredientToggle(key) }.padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = key in checkedIngredients, onCheckedChange = { onIngredientToggle(key) })
                Column(modifier = Modifier.weight(1f)) {
                    Text(if (english) ingredient.nameEn else ingredient.nameRu)
                    Text(
                        "${formatAmount(scaledAmount(ingredient.amount, recipe.baseServings, servings), if (english) '.' else ',')} ${displayUnit(ingredient.unit, english)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        item {
            Text(
                text = if (english) "Cooking steps" else "Приготовление",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (english) "Step ${stepIndex + 1} of ${recipe.steps.size}" else "Шаг ${stepIndex + 1} из ${recipe.steps.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (english) currentStep.textEn else currentStep.textRu,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onStepChange((stepIndex - 1).coerceAtLeast(0)) }, enabled = stepIndex > 0) {
                            Text(if (english) "Previous" else "Назад")
                        }
                        Button(onClick = { onStepChange((stepIndex + 1).coerceAtMost(recipe.steps.lastIndex)) }, enabled = stepIndex < recipe.steps.lastIndex) {
                            Text(if (english) "Next step" else "Далее")
                        }
                    }
                    currentStep.timerMinutes?.let { duration ->
                        Text(if (english) "Suggested timer: $duration min" else "Рекомендуемый таймер: $duration мин")
                        if (timerSeconds > 0) {
                            Text(
                                text = "%02d:%02d".format(minutes, seconds),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = onTimerToggle) {
                                    Text(if (timerRunning) (if (english) "Pause" else "Пауза") else (if (english) "Resume" else "Продолжить"))
                                }
                                OutlinedButton(onClick = onTimerReset) {
                                    Text(if (english) "Reset" else "Сброс")
                                }
                            }
                        } else {
                            Button(onClick = { onTimerStart(duration) }) {
                                Text(if (english) "Start timer" else "Запустить таймер")
                            }
                        }
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (english) "Cooking times are estimates. Check that food is fully cooked before serving." else "Время приготовления указано ориентировочно. Перед подачей убедитесь, что блюдо полностью готово.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
