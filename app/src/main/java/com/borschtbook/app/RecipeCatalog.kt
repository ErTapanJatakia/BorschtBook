package com.borschtbook.app

import kotlin.math.round

data class Ingredient(
    val nameRu: String,
    val nameEn: String,
    val amount: Double,
    val unit: String
)

data class CookingStep(
    val textRu: String,
    val textEn: String,
    val timerMinutes: Int? = null
)

data class Recipe(
    val id: String,
    val titleRu: String,
    val titleEn: String,
    val descriptionRu: String,
    val descriptionEn: String,
    val baseServings: Int,
    val totalMinutes: Int,
    val ingredients: List<Ingredient>,
    val steps: List<CookingStep>
)

enum class RecipeCategory {
    ALL, SOUP, MAIN, BAKED, BREAKFAST;

    fun label(english: Boolean): String = when (this) {
        ALL -> if (english) "All" else "Все"
        SOUP -> if (english) "Soups" else "Супы"
        MAIN -> if (english) "Main dishes" else "Основные блюда"
        BAKED -> if (english) "Baked & pancakes" else "Выпечка и блины"
        BREAKFAST -> if (english) "Breakfast" else "Завтраки"
    }
}

fun recipeCategory(recipe: Recipe): RecipeCategory = when (recipe.id) {
    "borscht", "shchi", "okroshka", "rassolnik" -> RecipeCategory.SOUP
    "pelmeni", "beef-stroganoff" -> RecipeCategory.MAIN
    "blini", "pirozhki" -> RecipeCategory.BAKED
    "syrniki" -> RecipeCategory.BREAKFAST
    else -> RecipeCategory.MAIN
}

fun scaledAmount(amount: Double, baseServings: Int, targetServings: Int): Double {
    require(baseServings > 0) { "baseServings must be positive" }
    require(targetServings > 0) { "targetServings must be positive" }
    return amount * targetServings / baseServings
}

fun formatAmount(amount: Double, decimalSeparator: Char = '.'): String {
    val rounded = round(amount * 10.0) / 10.0
    val formatted = if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString()
    return if (decimalSeparator == ',') formatted.replace('.', ',') else formatted
}

fun displayUnit(unit: String, english: Boolean): String {
    if (!english) return unit
    return when (unit) {
        "г" -> "g"
        "мл" -> "ml"
        "шт." -> "pcs"
        "ст. л." -> "tbsp"
        "л" -> "L"
        else -> unit
    }
}

object RecipeCatalog {
    val all = listOf(
        Recipe(
            id = "borscht",
            titleRu = "Борщ",
            titleEn = "Beetroot borscht",
            descriptionRu = "Насыщенный свекольный суп с капустой и овощами.",
            descriptionEn = "A hearty beetroot soup with cabbage and vegetables.",
            baseServings = 4,
            totalMinutes = 90,
            ingredients = listOf(
                Ingredient("Свёкла", "Beetroot", 300.0, "г"),
                Ingredient("Капуста", "Cabbage", 250.0, "г"),
                Ingredient("Картофель", "Potatoes", 300.0, "г"),
                Ingredient("Морковь", "Carrot", 100.0, "г"),
                Ingredient("Лук", "Onion", 100.0, "г"),
                Ingredient("Томатная паста", "Tomato paste", 2.0, "ст. л."),
                Ingredient("Вода или бульон", "Water or stock", 1.8, "л"),
                Ingredient("Растительное масло", "Vegetable oil", 2.0, "ст. л.")
            ),
            steps = listOf(
                CookingStep("Нарежьте свёклу соломкой, лук и морковь измельчите.", "Cut the beetroot into strips and finely chop the onion and carrot."),
                CookingStep("Обжарьте лук и морковь на масле. Добавьте свёклу и томатную пасту.", "Sauté onion and carrot in oil. Add beetroot and tomato paste.", 10),
                CookingStep("Вскипятите воду или бульон. Добавьте нарезанный картофель.", "Bring the water or stock to a boil. Add diced potatoes."),
                CookingStep("Добавьте нашинкованную капусту и овощную заправку.", "Add shredded cabbage and the sautéed vegetables."),
                CookingStep("Варите до мягкости овощей, затем дайте супу настояться.", "Simmer until the vegetables are tender, then let the soup rest.", 25)
            )
        ),
        Recipe(
            id = "pelmeni",
            titleRu = "Пельмени",
            titleEn = "Pelmeni",
            descriptionRu = "Небольшие домашние пельмени с мясной начинкой.",
            descriptionEn = "Traditional dumplings filled with seasoned meat.",
            baseServings = 4,
            totalMinutes = 75,
            ingredients = listOf(
                Ingredient("Пшеничная мука", "Wheat flour", 400.0, "г"),
                Ingredient("Вода", "Water", 180.0, "мл"),
                Ingredient("Яйцо", "Egg", 1.0, "шт."),
                Ingredient("Говяжий фарш", "Ground beef", 250.0, "г"),
                Ingredient("Свиной фарш", "Ground pork", 250.0, "г"),
                Ingredient("Лук", "Onion", 100.0, "г")
            ),
            steps = listOf(
                CookingStep("Смешайте муку, воду, яйцо и щепотку соли. Замесите тесто.", "Combine flour, water, egg and a pinch of salt. Knead into a dough."),
                CookingStep("Смешайте фарш с мелко нарезанным луком, солью и перцем.", "Mix the ground meat with finely chopped onion, salt and pepper."),
                CookingStep("Тонко раскатайте тесто и вырежьте небольшие кружки.", "Roll the dough thinly and cut out small circles."),
                CookingStep("Выложите начинку, сложите кружки и плотно защипните края.", "Add filling, fold each circle and seal the edges firmly."),
                CookingStep("Варите в подсоленной кипящей воде до готовности.", "Boil in salted water until cooked through.", 7)
            )
        ),
        Recipe(
            id = "blini",
            titleRu = "Блины",
            titleEn = "Blini pancakes",
            descriptionRu = "Тонкие золотистые блины для сладких и солёных начинок.",
            descriptionEn = "Thin golden pancakes for sweet or savoury fillings.",
            baseServings = 4,
            totalMinutes = 35,
            ingredients = listOf(
                Ingredient("Молоко", "Milk", 500.0, "мл"),
                Ingredient("Пшеничная мука", "Wheat flour", 200.0, "г"),
                Ingredient("Яйца", "Eggs", 2.0, "шт."),
                Ingredient("Сахар", "Sugar", 1.0, "ст. л."),
                Ingredient("Растительное масло", "Vegetable oil", 2.0, "ст. л.")
            ),
            steps = listOf(
                CookingStep("Взбейте яйца с сахаром и щепоткой соли.", "Whisk the eggs with sugar and a pinch of salt."),
                CookingStep("Влейте молоко, постепенно добавьте муку и размешайте до однородности.", "Add the milk, then gradually whisk in the flour until smooth."),
                CookingStep("Добавьте растительное масло и оставьте тесто на 10 минут.", "Stir in the oil and rest the batter for 10 minutes.", 10),
                CookingStep("Выпекайте тонкие блины на хорошо разогретой сковороде.", "Cook thin pancakes in a well-heated frying pan.")
            )
        ),
        Recipe(
            id = "shchi",
            titleRu = "Щи",
            titleEn = "Shchi cabbage soup",
            descriptionRu = "Домашний капустный суп с картофелем и овощами.",
            descriptionEn = "A comforting cabbage soup with potatoes and vegetables.",
            baseServings = 4,
            totalMinutes = 80,
            ingredients = listOf(
                Ingredient("Капуста", "Cabbage", 400.0, "г"),
                Ingredient("Картофель", "Potatoes", 300.0, "г"),
                Ingredient("Морковь", "Carrot", 100.0, "г"),
                Ingredient("Лук", "Onion", 100.0, "г"),
                Ingredient("Овощной или мясной бульон", "Vegetable or meat stock", 1.8, "л"),
                Ingredient("Лавровый лист", "Bay leaf", 2.0, "шт.")
            ),
            steps = listOf(
                CookingStep("Доведите бульон до кипения и добавьте нарезанный картофель.", "Bring the stock to a boil and add diced potatoes."),
                CookingStep("Нашинкуйте капусту, нарежьте лук и натрите морковь.", "Shred the cabbage, chop the onion and grate the carrot."),
                CookingStep("Добавьте капусту в кастрюлю. Лук и морковь слегка обжарьте.", "Add cabbage to the pot. Lightly sauté the onion and carrot."),
                CookingStep("Переложите овощи в суп, добавьте лавровый лист и варите до готовности.", "Add the sautéed vegetables and bay leaf; simmer until tender.", 30)
            )
        ),
        Recipe(
            id = "syrniki",
            titleRu = "Сырники",
            titleEn = "Syrniki cottage-cheese cakes",
            descriptionRu = "Нежные творожные оладьи с золотистой корочкой.",
            descriptionEn = "Tender cottage-cheese cakes with a golden crust.",
            baseServings = 2,
            totalMinutes = 25,
            ingredients = listOf(
                Ingredient("Творог", "Cottage cheese", 300.0, "г"),
                Ingredient("Яйцо", "Egg", 1.0, "шт."),
                Ingredient("Пшеничная мука", "Wheat flour", 40.0, "г"),
                Ingredient("Сахар", "Sugar", 1.0, "ст. л."),
                Ingredient("Растительное масло", "Vegetable oil", 1.0, "ст. л.")
            ),
            steps = listOf(
                CookingStep("Разомните творог и смешайте с яйцом и сахаром.", "Mash the cottage cheese and mix with the egg and sugar."),
                CookingStep("Добавьте муку и перемешайте до мягкого теста.", "Add flour and mix into a soft dough."),
                CookingStep("Сформируйте небольшие сырники и слегка обваляйте в муке.", "Shape small cakes and dust lightly with flour."),
                CookingStep("Обжарьте на среднем огне с двух сторон до золотистой корочки.", "Pan-fry over medium heat until golden on both sides.", 4)
            )
        ),
        Recipe(
            id = "okroshka", titleRu = "Окрошка", titleEn = "Okroshka chilled soup",
            descriptionRu = "Освежающий холодный суп с овощами, яйцом и кефиром.",
            descriptionEn = "A refreshing chilled soup with vegetables, egg and kefir.",
            baseServings = 4, totalMinutes = 30,
            ingredients = listOf(
                Ingredient("Картофель", "Potatoes", 300.0, "г"), Ingredient("Огурцы", "Cucumbers", 250.0, "г"),
                Ingredient("Редис", "Radishes", 150.0, "г"), Ingredient("Яйца", "Eggs", 3.0, "шт."),
                Ingredient("Кефир", "Kefir", 800.0, "мл"), Ingredient("Зелёный лук", "Spring onion", 40.0, "г"),
                Ingredient("Укроп", "Dill", 20.0, "г")
            ),
            steps = listOf(
                CookingStep("Отварите картофель и яйца, затем полностью остудите.", "Boil the potatoes and eggs, then cool completely."),
                CookingStep("Нарежьте картофель, яйца, огурцы и редис небольшими кубиками.", "Dice the potatoes, eggs, cucumbers and radishes."),
                CookingStep("Измельчите зелёный лук и укроп, смешайте с овощами.", "Chop the spring onion and dill and mix with the vegetables."),
                CookingStep("Залейте кефиром, перемешайте и охладите перед подачей.", "Pour in the kefir, stir and chill before serving.", 15)
            )
        ),
        Recipe(
            id = "beef-stroganoff", titleRu = "Бефстроганов", titleEn = "Beef stroganoff",
            descriptionRu = "Нежная говядина в сливочном соусе с луком.",
            descriptionEn = "Tender strips of beef in a creamy onion sauce.",
            baseServings = 4, totalMinutes = 45,
            ingredients = listOf(
                Ingredient("Говядина", "Beef", 600.0, "г"), Ingredient("Лук", "Onion", 150.0, "г"),
                Ingredient("Сметана", "Sour cream", 200.0, "г"), Ingredient("Горчица", "Mustard", 1.0, "ст. л."),
                Ingredient("Мука", "Flour", 1.0, "ст. л."), Ingredient("Растительное масло", "Vegetable oil", 2.0, "ст. л.")
            ),
            steps = listOf(
                CookingStep("Нарежьте говядину тонкими полосками поперёк волокон.", "Slice the beef into thin strips across the grain."),
                CookingStep("Быстро обжарьте мясо порциями на горячей сковороде.", "Brown the beef quickly in batches in a hot pan."),
                CookingStep("Добавьте нарезанный лук и готовьте до мягкости.", "Add sliced onion and cook until softened.", 6),
                CookingStep("Вмешайте муку, сметану и горчицу; тушите до полной готовности мяса.", "Stir in flour, sour cream and mustard; simmer until the beef is fully cooked.", 15)
            )
        ),
        Recipe(
            id = "rassolnik", titleRu = "Рассольник", titleEn = "Rassolnik pickle soup",
            descriptionRu = "Сытный суп с солёными огурцами, перловкой и овощами.",
            descriptionEn = "A hearty soup with pickled cucumbers, pearl barley and vegetables.",
            baseServings = 4, totalMinutes = 90,
            ingredients = listOf(
                Ingredient("Перловая крупа", "Pearl barley", 100.0, "г"), Ingredient("Картофель", "Potatoes", 300.0, "г"),
                Ingredient("Солёные огурцы", "Pickled cucumbers", 200.0, "г"), Ingredient("Морковь", "Carrot", 100.0, "г"),
                Ingredient("Лук", "Onion", 100.0, "г"), Ingredient("Бульон", "Stock", 1.8, "л")
            ),
            steps = listOf(
                CookingStep("Промойте перловку и отварите почти до мягкости.", "Rinse pearl barley and simmer until nearly tender.", 35),
                CookingStep("Доведите бульон до кипения и добавьте нарезанный картофель.", "Bring stock to a boil and add diced potatoes."),
                CookingStep("Обжарьте лук и морковь, добавьте нарезанные солёные огурцы.", "Sauté onion and carrot, then add diced pickled cucumbers.", 8),
                CookingStep("Добавьте перловку и овощи в суп, варите до мягкости картофеля.", "Add barley and vegetables; simmer until potatoes are tender.", 15)
            )
        ),
        Recipe(
            id = "pirozhki", titleRu = "Пирожки с капустой", titleEn = "Cabbage pirozhki",
            descriptionRu = "Мягкие печёные пирожки с тушёной капустной начинкой.",
            descriptionEn = "Soft baked pastries filled with gently cooked cabbage.",
            baseServings = 8, totalMinutes = 100,
            ingredients = listOf(
                Ingredient("Пшеничная мука", "Wheat flour", 500.0, "г"), Ingredient("Молоко", "Milk", 250.0, "мл"),
                Ingredient("Сухие дрожжи", "Dried yeast", 7.0, "г"), Ingredient("Капуста", "Cabbage", 500.0, "г"),
                Ingredient("Лук", "Onion", 100.0, "г"), Ingredient("Яйцо", "Egg", 1.0, "шт."),
                Ingredient("Растительное масло", "Vegetable oil", 2.0, "ст. л.")
            ),
            steps = listOf(
                CookingStep("Смешайте тёплое молоко, дрожжи и немного муки; оставьте до появления пены.", "Mix warm milk, yeast and a little flour; leave until foamy.", 10),
                CookingStep("Добавьте оставшуюся муку и масло, замесите тесто и дайте ему подняться.", "Add remaining flour and oil, knead and let the dough rise.", 45),
                CookingStep("Потушите капусту с луком до мягкости и остудите начинку.", "Cook cabbage with onion until soft, then cool the filling.", 15),
                CookingStep("Разделите тесто, добавьте начинку, защипните края и смажьте яйцом.", "Divide the dough, add filling, seal the edges and brush with egg."),
                CookingStep("Выпекайте в разогретой духовке до золотистого цвета.", "Bake in a preheated oven until golden brown.", 20)
            )
        )
    )
}

/**
 * Searches the bundled catalogue using the active display language.
 * Matching is local and case-insensitive; no network access is required.
 */
fun searchRecipes(recipes: List<Recipe>, query: String, english: Boolean): List<Recipe> {
    val normalizedQuery = query.trim().lowercase()
    if (normalizedQuery.isEmpty()) return recipes
    return recipes.filter { recipe ->
        val searchableText = buildString {
            append(if (english) recipe.titleEn else recipe.titleRu)
            append(' ')
            append(if (english) recipe.descriptionEn else recipe.descriptionRu)
            recipe.ingredients.forEach { ingredient ->
                append(' ')
                append(if (english) ingredient.nameEn else ingredient.nameRu)
            }
        }.lowercase()
        normalizedQuery in searchableText
    }
}
