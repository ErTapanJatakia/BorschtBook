package com.borschtbook.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private data class Recipe(val title: String, val subtitle: String, val minutes: Int, val servings: Int)

private val starterRecipes = listOf(
    Recipe("Борщ", "Свекольный суп с капустой", 90, 4),
    Recipe("Пельмени", "Домашние пельмени с мясной начинкой", 75, 4),
    Recipe("Блины", "Тонкие румяные блины", 35, 4),
    Recipe("Щи", "Традиционный капустный суп", 80, 4),
    Recipe("Сырники", "Творожные оладьи", 25, 2)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BorschtBookApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BorschtBookApp() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = { TopAppBar(title = { Text("БорщБук") }) }
            ) { padding ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Домашняя кухня — всегда под рукой",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(starterRecipes) { recipe ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(recipe.title, style = MaterialTheme.typography.titleLarge)
                                    Text(recipe.subtitle, style = MaterialTheme.typography.bodyMedium)
                                    Text("⏱ ${recipe.minutes} мин  ·  ${recipe.servings} порции")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
