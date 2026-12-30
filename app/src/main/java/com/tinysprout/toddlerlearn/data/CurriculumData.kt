package com.tinysprout.toddlerlearn.data

import androidx.compose.ui.graphics.Color
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.model.ColorShapeItem
import com.tinysprout.toddlerlearn.model.ColorShapeKind
import com.tinysprout.toddlerlearn.model.CoverType
import com.tinysprout.toddlerlearn.model.LocalizedLabel
import com.tinysprout.toddlerlearn.model.PeekabooSpot
import com.tinysprout.toddlerlearn.model.ShapeKind
import com.tinysprout.toddlerlearn.model.SupportedLanguage
import com.tinysprout.toddlerlearn.model.WordCard
import com.tinysprout.toddlerlearn.model.WordCategory
import com.tinysprout.toddlerlearn.model.WorldId
import com.tinysprout.toddlerlearn.model.WorldMeta

val WORLD_LIST: List<WorldMeta> = listOf(
    WorldMeta(
        id = WorldId.ALPHABET,
        titleRes = R.string.world_alphabet_title,
        subtitleRes = R.string.world_alphabet_subtitle,
        bgTint = Color(0xFFF4EDE4),
        imageRes = R.drawable.world_alphabet,
    ),
    WorldMeta(
        id = WorldId.COUNTING,
        titleRes = R.string.world_counting_title,
        subtitleRes = R.string.world_counting_subtitle,
        bgTint = Color(0xFFFBF3E4),
        imageRes = R.drawable.world_counting,
    ),
    WorldMeta(
        id = WorldId.WORDS,
        titleRes = R.string.world_words_title,
        subtitleRes = R.string.world_words_subtitle,
        bgTint = Color(0xFFEEF2EA),
        imageRes = R.drawable.world_animals,
    ),
    WorldMeta(
        id = WorldId.COLORS,
        titleRes = R.string.world_colors_title,
        subtitleRes = R.string.world_colors_subtitle,
        bgTint = Color(0xFFF2ECE1),
        imageRes = R.drawable.world_colors,
    ),
    WorldMeta(
        id = WorldId.MATCH,
        titleRes = R.string.world_match_title,
        subtitleRes = R.string.world_match_subtitle,
        bgTint = Color(0xFFF4EFE6),
        imageRes = null,
    ),
    WorldMeta(
        id = WorldId.PEEKABOO,
        titleRes = R.string.world_peekaboo_title,
        subtitleRes = R.string.world_peekaboo_subtitle,
        bgTint = Color(0xFFEDF2F4),
        imageRes = R.drawable.world_peekaboo,
    ),
)

val NUMBER_WORDS: Map<SupportedLanguage, List<String>> = mapOf(
    SupportedLanguage.EN to listOf("Zero", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten"),
    SupportedLanguage.ES to listOf("Cero", "Uno", "Dos", "Tres", "Cuatro", "Cinco", "Seis", "Siete", "Ocho", "Nueve", "Diez"),
    SupportedLanguage.HI to listOf("शून्य", "एक", "दो", "तीन", "चार", "पाँच", "छह", "सात", "आठ", "नौ", "दस"),
    SupportedLanguage.FR to listOf("Zéro", "Un", "Deux", "Trois", "Quatre", "Cinq", "Six", "Sept", "Huit", "Neuf", "Dix"),
)

val WORD_CARDS: List<WordCard> = listOf(
    WordCard("dog", WordCategory.ANIMALS,
        LocalizedLabel("Dog", "Perro", "कुत्ता", "Chien"),
        LocalizedLabel("Woof woof!", "¡Guau guau!", "भौं भौं!", "Ouaf ouaf !"),
        LocalizedLabel("Friendly dog", "Perro amigo", "प्यारा कुत्ता", "Gentil chien"),
        Color(0xFFF4EAE0), Color(0xFF9C6644), 293.66),
    WordCard("cat", WordCategory.ANIMALS,
        LocalizedLabel("Cat", "Gato", "बिल्ली", "Chat"),
        LocalizedLabel("Meow!", "¡Miau!", "म्याऊँ!", "Miaou !"),
        LocalizedLabel("Soft cat", "Gato suave", "प्यारी बिल्ली", "Petit chat"),
        Color(0xFFEFEAE4), Color(0xFF6D6875), 329.63),
    WordCard("cow", WordCategory.ANIMALS,
        LocalizedLabel("Cow", "Vaca", "गाय", "Vache"),
        LocalizedLabel("Moo!", "¡Muu!", "बाँ!", "Meuh !"),
        LocalizedLabel("Gentle cow", "Vaca tranquila", "भोली गाय", "Douce vache"),
        Color(0xFFE9EFEA), Color(0xFF4A5D4E), 261.63),
    WordCard("duck", WordCategory.ANIMALS,
        LocalizedLabel("Duck", "Pato", "बत्तख", "Canard"),
        LocalizedLabel("Quack quack!", "¡Cuac cuac!", "क्वैक क्वैक!", "Coin coin !"),
        LocalizedLabel("Little duck", "Pato pequeño", "छोटी बत्तख", "Petit canard"),
        Color(0xFFF9F1DC), Color(0xFFB5842A), 392.0),
    WordCard("elephant", WordCategory.ANIMALS,
        LocalizedLabel("Elephant", "Elefante", "हाथी", "Éléphant"),
        LocalizedLabel("Toot!", "¡Barrito!", "तूतू!", "Barrit !"),
        LocalizedLabel("Big elephant", "Elefante grande", "बड़ा हाथी", "Grand éléphant"),
        Color(0xFFE6ECEF), Color(0xFF567282), 220.0),
    WordCard("frog", WordCategory.ANIMALS,
        LocalizedLabel("Frog", "Rana", "मेंढक", "Grenouille"),
        LocalizedLabel("Ribbit!", "¡Croac!", "टर्र टर्र!", "Croâ !"),
        LocalizedLabel("Green frog", "Rana verde", "हरा मेंढक", "Grenouille verte"),
        Color(0xFFE7EFE6), Color(0xFF3F6E5B), 349.23),
    WordCard("apple", WordCategory.FRUITS,
        LocalizedLabel("Apple", "Manzana", "सेब", "Pomme"),
        LocalizedLabel("Crunch!", "¡Crac!", "कुरकुर!", "Croque !"),
        LocalizedLabel("Sweet apple", "Manzana dulce", "मीठा सेब", "Pomme sucrée"),
        Color(0xFFF7E7E2), Color(0xFFB64F3E), 440.0),
    WordCard("banana", WordCategory.FRUITS,
        LocalizedLabel("Banana", "Plátano", "केला", "Banane"),
        LocalizedLabel("Yum yum!", "¡Qué rico!", "यम्मी!", "Miam !"),
        LocalizedLabel("Yellow banana", "Plátano amarillo", "पीला केला", "Banane jaune"),
        Color(0xFFFAF3DC), Color(0xFFBA8F2D), 493.88),
    WordCard("orange", WordCategory.FRUITS,
        LocalizedLabel("Orange", "Naranja", "संतरा", "Orange"),
        LocalizedLabel("Juicy!", "¡Jugosa!", "रसीला!", "Juteuse !"),
        LocalizedLabel("Round orange", "Naranja redonda", "गोल संतरा", "Orange ronde"),
        Color(0xFFF9ECDE), Color(0xFFC57034), 392.0),
    WordCard("bus", WordCategory.VEHICLES,
        LocalizedLabel("Bus", "Autobús", "बस", "Bus"),
        LocalizedLabel("Beep beep!", "¡Pi pi!", "पीं पीं!", "Tut tut !"),
        LocalizedLabel("Sunny bus", "Autobús amarillo", "पीली बस", "Bus jaune"),
        Color(0xFFF9F2DD), Color(0xFFB78A2C), 329.63),
    WordCard("train", WordCategory.VEHICLES,
        LocalizedLabel("Train", "Tren", "रेलगाड़ी", "Train"),
        LocalizedLabel("Choo choo!", "¡Chucu chucu!", "छुक छुक!", "Tchou tchou !"),
        LocalizedLabel("Little train", "Tren pequeño", "छोटी ट्रेन", "Petit train"),
        Color(0xFFE6ECEF), Color(0xFF4A7C9B), 293.66),
    WordCard("boat", WordCategory.VEHICLES,
        LocalizedLabel("Boat", "Barco", "नाव", "Bateau"),
        LocalizedLabel("Splash!", "¡Plaf!", "छप छप!", "Plouf !"),
        LocalizedLabel("Sail boat", "Barco de vela", "छोटी नाव", "Petit bateau"),
        Color(0xFFE6EEF2), Color(0xFF46748B), 349.23),
    WordCard("sun", WordCategory.EVERYDAY,
        LocalizedLabel("Sun", "Sol", "सूरज", "Soleil"),
        LocalizedLabel("Warm light!", "¡Calorcito!", "गर्म धूप!", "Chaud !"),
        LocalizedLabel("Happy sun", "Sol alegre", "चमकता सूरज", "Soleil doux"),
        Color(0xFFFAF1D9), Color(0xFFC48A3A), 523.25),
    WordCard("moon", WordCategory.EVERYDAY,
        LocalizedLabel("Moon", "Luna", "चाँद", "Lune"),
        LocalizedLabel("Goodnight!", "¡Buenas noches!", "शुभ रात्रि!", "Bonne nuit !"),
        LocalizedLabel("Sleepy moon", "Luna dormida", "प्यारा चाँद", "Douce lune"),
        Color(0xFFECEAF4), Color(0xFF69668A), 261.63),
    WordCard("flower", WordCategory.EVERYDAY,
        LocalizedLabel("Flower", "Flor", "फूल", "Fleur"),
        LocalizedLabel("Sniff sniff!", "¡Qué bien huele!", "महक!", "Mhm, ça sent bon !"),
        LocalizedLabel("Bloom flower", "Flor bonita", "सुंदर फूल", "Jolie fleur"),
        Color(0xFFF6E8EB), Color(0xFFB36373), 440.0),
)

val COLOR_SHAPE_ITEMS: List<ColorShapeItem> = listOf(
    ColorShapeItem("red", ColorShapeKind.COLOR, LocalizedLabel("Red", "Rojo", "लाल", "Rouge"), Color(0xFFC45B4B), Color(0xFFF9EAE7), noteFreq = 261.63),
    ColorShapeItem("blue", ColorShapeKind.COLOR, LocalizedLabel("Blue", "Azul", "नीला", "Bleu"), Color(0xFF4A7C9B), Color(0xFFE6EFF4), noteFreq = 293.66),
    ColorShapeItem("yellow", ColorShapeKind.COLOR, LocalizedLabel("Yellow", "Amarillo", "पीला", "Jaune"), Color(0xFFD49A3A), Color(0xFFFBF3E1), noteFreq = 329.63),
    ColorShapeItem("green", ColorShapeKind.COLOR, LocalizedLabel("Green", "Verde", "हरा", "Vert"), Color(0xFF4B7F62), Color(0xFFE8F2EC), noteFreq = 349.23),
    ColorShapeItem("orange", ColorShapeKind.COLOR, LocalizedLabel("Orange", "Naranja", "नारंगी", "Orange"), Color(0xFFCF7A42), Color(0xFFFAEDE4), noteFreq = 392.0),
    ColorShapeItem("purple", ColorShapeKind.COLOR, LocalizedLabel("Purple", "Morado", "बैंगनी", "Violet"), Color(0xFF7D6A96), Color(0xFFEFEBF5), noteFreq = 440.0),
    ColorShapeItem("circle", ColorShapeKind.SHAPE, LocalizedLabel("Circle", "Círculo", "गोला", "Cercle"), Color(0xFFC45B4B), Color(0xFFF9EAE7), ShapeKind.CIRCLE, 293.66),
    ColorShapeItem("square", ColorShapeKind.SHAPE, LocalizedLabel("Square", "Cuadrado", "वर्ग", "Carré"), Color(0xFF4A7C9B), Color(0xFFE6EFF4), ShapeKind.SQUARE, 329.63),
    ColorShapeItem("triangle", ColorShapeKind.SHAPE, LocalizedLabel("Triangle", "Triángulo", "त्रिभुज", "Triangle"), Color(0xFF4B7F62), Color(0xFFE8F2EC), ShapeKind.TRIANGLE, 392.0),
    ColorShapeItem("star", ColorShapeKind.SHAPE, LocalizedLabel("Star", "Estrella", "तारा", "Étoile"), Color(0xFFD49A3A), Color(0xFFFBF3E1), ShapeKind.STAR, 440.0),
    ColorShapeItem("heart", ColorShapeKind.SHAPE, LocalizedLabel("Heart", "Corazón", "दिल", "Cœur"), Color(0xFFB96473), Color(0xFFF8E9EC), ShapeKind.HEART, 493.88),
    ColorShapeItem("oval", ColorShapeKind.SHAPE, LocalizedLabel("Oval", "Óvalo", "अंडाकार", "Ovale"), Color(0xFF7D6A96), Color(0xFFEFEBF5), ShapeKind.OVAL, 523.25),
)

val PEEKABOO_SPOTS: List<PeekabooSpot> = listOf(
    PeekabooSpot(
        "spot-barn",
        LocalizedLabel("Barn door", "Granero", "दरवाज़ा", "Grange"),
        CoverType.BARN, Color(0xFFC06C52), "cow",
        LocalizedLabel("Cow", "Vaca", "गाय", "Vache"),
        LocalizedLabel("Peekaboo! Cow says moo!", "¡Cucú! La vaca dice muu", "झाँकूँ! गाय बोली बाँ!", "Coucou ! La vache fait meuh !"),
        Color(0xFFE9EFEA), 261.63,
    ),
    PeekabooSpot(
        "spot-bush",
        LocalizedLabel("Garden bush", "Arbusto", "झाड़ी", "Buisson"),
        CoverType.BUSH, Color(0xFF4E7C61), "frog",
        LocalizedLabel("Frog", "Rana", "मेंढक", "Grenouille"),
        LocalizedLabel("Peekaboo! Little frog!", "¡Cucú! Rana verde", "झाँकूँ! छोटा मेंढक!", "Coucou ! Petite grenouille !"),
        Color(0xFFE7EFE6), 329.63,
    ),
    PeekabooSpot(
        "spot-cloud",
        LocalizedLabel("Cozy cloud", "Nube", "बादल", "Nuage"),
        CoverType.CLOUD, Color(0xFF6D95AE), "sun",
        LocalizedLabel("Sun", "Sol", "सूरज", "Soleil"),
        LocalizedLabel("Peekaboo! Hello sun!", "¡Cucú! Hola sol", "झाँकूँ! नमस्ते सूरज!", "Coucou ! Bonjour soleil !"),
        Color(0xFFFAF1D9), 392.0,
    ),
    PeekabooSpot(
        "spot-box",
        LocalizedLabel("Toy box", "Caja", "डिब्बा", "Coffre"),
        CoverType.BOX, Color(0xFFB8843B), "dog",
        LocalizedLabel("Puppy", "Perrito", "पिल्ला", "Chiot"),
        LocalizedLabel("Peekaboo! Woof woof!", "¡Cucú! Guau guau", "झाँकूँ! भौं भौं!", "Coucou ! Ouaf ouaf !"),
        Color(0xFFF4EAE0), 440.0,
    ),
    PeekabooSpot(
        "spot-leaf",
        LocalizedLabel("Big leaf", "Hoja", "पत्ता", "Feuille"),
        CoverType.LEAF, Color(0xFF5C8A6D), "duck",
        LocalizedLabel("Duck", "Pato", "बत्तख", "Canard"),
        LocalizedLabel("Peekaboo! Quack quack!", "¡Cucú! Cuac cuac", "झाँकूँ! क्वैक क्वैक!", "Coucou ! Coin coin !"),
        Color(0xFFF9F1DC), 493.88,
    ),
    PeekabooSpot(
        "spot-shell",
        LocalizedLabel("Sleepy pillow", "Almohada", "तकिया", "Coussin"),
        CoverType.SHELL, Color(0xFF8B799E), "cat",
        LocalizedLabel("Kitty", "Gatito", "बिल्ली", "Chaton"),
        LocalizedLabel("Peekaboo! Meow!", "¡Cucú! Miau", "झाँकूँ! म्याऊँ!", "Coucou ! Miaou !"),
        Color(0xFFEFEAE4), 523.25,
    ),
)
