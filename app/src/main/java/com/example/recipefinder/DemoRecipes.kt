package com.example.recipefinder

/** Локальный набор блюд: приложение остаётся полностью рабочим без сети. */
object DemoRecipes {
    val all: List<Recipe> = listOf(
        Recipe(
            id = 1, title = "Паста с томатами и базиликом",
            localImage = R.drawable.dish_pasta, calories = 540,
            readyInMinutes = 25, servings = 2,
            summary = "Спагетти в густом томатном соусе с чесноком, оливковым маслом и свежим базиликом."
        ),
        Recipe(
            id = 2, title = "Крем-суп из тыквы",
            localImage = R.drawable.dish_soup, calories = 260,
            readyInMinutes = 35, servings = 4,
            summary = "Бархатистый тыквенный суп со сливками, мускатным орехом и тыквенными семечками."
        ),
        Recipe(
            id = 3, title = "Салат с авокадо и киноа",
            localImage = R.drawable.dish_salad, calories = 340,
            readyInMinutes = 15, servings = 2,
            summary = "Киноа, авокадо, черри, шпинат и лёгкая заправка из лайма и оливкового масла."
        ),
        Recipe(
            id = 4, title = "Сырники с ягодным соусом",
            localImage = R.drawable.dish_pancakes, calories = 420,
            readyInMinutes = 20, servings = 3,
            summary = "Нежные творожные сырники с ванилью, подаются с тёплым ягодным соусом."
        ),
        Recipe(
            id = 5, title = "Карри из нута и шпината",
            localImage = R.drawable.dish_curry, calories = 480,
            readyInMinutes = 30, servings = 4,
            summary = "Пряное кокосовое карри с нутом, шпинатом и ароматным рисом басмати."
        ),
        Recipe(
            id = 6, title = "Смузи-боул с гранатом",
            localImage = R.drawable.dish_berry, calories = 310,
            readyInMinutes = 10, servings = 1,
            summary = "Густой смузи из ягод и банана с гранолой, кокосовой стружкой и гранатом."
        )
    )
}