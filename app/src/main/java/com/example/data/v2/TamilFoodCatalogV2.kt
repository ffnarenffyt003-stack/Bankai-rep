package com.example.data.v2

/** Approximate values for the stated serving. Recipes, oil and portion size change nutrition materially. */
object TamilFoodCatalogV2 {
    val foods = listOf(
        FoodNutrition("idli", "Idli", "இட்லி", "2 medium", 116, 4.0, 24.0, 0.6, 1.0),
        FoodNutrition("dosa", "Plain dosa", "தோசை", "1 medium", 168, 4.0, 29.0, 4.0, 1.2),
        FoodNutrition("masala_dosa", "Masala dosa", "மசாலா தோசை", "1 medium", 280, 6.0, 42.0, 9.0, 3.0),
        FoodNutrition("pongal", "Ven pongal", "வெண் பொங்கல்", "1 cup", 260, 7.0, 38.0, 9.0, 2.0),
        FoodNutrition("rava_upma", "Rava upma", "ரவை உப்புமா", "1 cup", 220, 5.5, 36.0, 6.0, 3.0),
        FoodNutrition("puttu", "Rice puttu", "அரிசி புட்டு", "1 medium cylinder", 220, 4.0, 46.0, 2.0, 2.0),
        FoodNutrition("appam", "Appam", "ஆப்பம்", "2 medium", 190, 4.0, 38.0, 2.0, 1.0),
        FoodNutrition("adai", "Adai", "அடை", "1 medium", 210, 10.0, 28.0, 7.0, 5.0),
        FoodNutrition("idiyappam", "Idiyappam", "இடியாப்பம்", "2 nests", 180, 3.0, 40.0, 0.5, 1.0),
        FoodNutrition("curd_rice", "Curd rice", "தயிர் சாதம்", "1 cup", 240, 7.0, 42.0, 5.0, 1.0),
        FoodNutrition("lemon_rice", "Lemon rice", "எலுமிச்சை சாதம்", "1 cup", 290, 5.0, 48.0, 9.0, 2.0),
        FoodNutrition("tomato_rice", "Tomato rice", "தக்காளி சாதம்", "1 cup", 270, 5.0, 46.0, 7.0, 3.0),
        FoodNutrition("sambar_rice", "Sambar rice", "சாம்பார் சாதம்", "1 cup", 260, 8.0, 46.0, 4.0, 6.0),
        FoodNutrition("rasam_rice", "Rasam rice", "ரசம் சாதம்", "1 cup", 210, 5.0, 42.0, 2.0, 2.0),
        FoodNutrition("plain_rice", "Cooked white rice", "சாதம்", "1 cup", 205, 4.3, 45.0, 0.4, 0.6),
        FoodNutrition("keerai_kootu", "Keerai kootu", "கீரை கூட்டு", "1/2 cup", 110, 5.0, 12.0, 4.0, 4.0),
        FoodNutrition("poriyal", "Vegetable poriyal", "காய்கறி பொரியல்", "1/2 cup", 100, 2.5, 10.0, 5.0, 4.0),
        FoodNutrition("sundal", "Chickpea sundal", "கொண்டைக்கடலை சுண்டல்", "1/2 cup", 150, 7.0, 23.0, 3.0, 6.0),
        FoodNutrition("vada", "Medu vada", "மெது வடை", "1 medium", 135, 4.0, 14.0, 7.0, 2.0),
        FoodNutrition("bajji", "Vegetable bajji", "பஜ்ஜி", "2 pieces", 220, 4.0, 27.0, 11.0, 2.0),
        FoodNutrition("chicken_chettinad", "Chicken Chettinad", "செட்டிநாடு கோழி", "1 cup", 300, 28.0, 8.0, 17.0, 2.0),
        FoodNutrition("fish_curry", "Fish curry", "மீன் குழம்பு", "1 piece with gravy", 190, 22.0, 5.0, 9.0, 1.0),
        FoodNutrition("egg_omelette", "Egg omelette", "முட்டை ஆம்லெட்", "2 eggs", 190, 13.0, 2.0, 14.0, 0.0),
        FoodNutrition("boiled_egg", "Boiled egg", "வேகவைத்த முட்டை", "1 large", 78, 6.3, 0.6, 5.3, 0.0),
        FoodNutrition("kambu_koozh", "Pearl millet koozh", "கம்பங்கூழ்", "1 glass", 150, 5.0, 29.0, 2.0, 4.0),
        FoodNutrition("ragi_dosa", "Ragi dosa", "ராகி தோசை", "2 small", 220, 6.0, 40.0, 4.0, 5.0),
        FoodNutrition("banana", "Banana", "வாழைப்பழம்", "1 medium", 105, 1.3, 27.0, 0.4, 3.1),
        FoodNutrition("peanuts", "Roasted peanuts", "வறுத்த நிலக்கடலை", "30 g", 170, 7.5, 5.0, 14.5, 2.5),
        FoodNutrition("buttermilk", "Spiced buttermilk", "மோர்", "1 glass (250 ml)", 60, 3.0, 6.0, 2.0, 0.0),
        FoodNutrition("filter_coffee", "Filter coffee with milk and sugar", "பால் சர்க்கரை காபி", "1 tumbler", 90, 3.0, 13.0, 3.0, 0.0)
    )

    fun search(query: String): List<FoodNutrition> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return emptyList()
        return foods.filter { q in it.nameEn.lowercase() || q in it.nameTa.lowercase() || q == it.id }
    }
}
