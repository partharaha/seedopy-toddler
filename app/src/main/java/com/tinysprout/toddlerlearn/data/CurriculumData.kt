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
        LocalizedLabel(
            "Dog..... Dog says woof! woof!",
            "Perro..... ¡El perro dice guau! ¡guau!",
            "कुत्ता..... कुत्ता बोला भौं! भौं!",
            "Chien..... Le chien fait ouaf ! ouaf !"
        ),
        LocalizedLabel(
            "Dog! Woof, woof! Oh, he wants to wiggle his tail and give you a big sloppy kiss!",
            "¡Perro! ¡Guau, guau! ¡Quiere mover la colita y darte un beso gigante!",
            "कुत्ता! भौं भौं! अरे, वह पूँछ हिलाकर तुम्हें मीठी पप्पी देना चाहता है!",
            "Chien ! Ouaf, ouaf ! Il remue la queue pour te faire un gros bisou !"
        ),
        Color(0xFFF4EAE0), Color(0xFF9C6644), 293.66),
    WordCard("cat", WordCategory.ANIMALS,
        LocalizedLabel("Cat", "Gato", "बिल्ली", "Chat"),
        LocalizedLabel("Meow!", "¡Miau!", "म्याऊँ!", "Miaou !"),
        LocalizedLabel(
            "Cat..... Cat says meow!",
            "Gato..... ¡El gato dice miau!",
            "बिल्ली..... बिल्ली बोली म्याऊँ!",
            "Chat..... Le chat fait miaou !"
        ),
        LocalizedLabel(
            "Cat! Meow, meow! Shh, little kitty is stretching her paws for a cozy cuddle!",
            "¡Gato! ¡Miau, miau! ¡La gatita estira sus patitas para un abrazo suave!",
            "बिल्ली! म्याऊँ म्याऊँ! अरे, प्यारी बिल्ली गले लगने को तैयार है!",
            "Chat ! Miaou, miaou ! Le petit chat s'étire pour un gros câlin !"
        ),
        Color(0xFFEFEAE4), Color(0xFF6D6875), 329.63),
    WordCard("cow", WordCategory.ANIMALS,
        LocalizedLabel("Cow", "Vaca", "गाय", "Vache"),
        LocalizedLabel("Moo!", "¡Muu!", "बाँ!", "Meuh !"),
        LocalizedLabel(
            "Cow..... Cow says moo!",
            "Vaca..... ¡La vaca dice muu!",
            "गाय..... गाय बोली बाँ!",
            "Vache..... La vache fait meuh !"
        ),
        LocalizedLabel(
            "Cow! Mooooo! Silly cow says moo, moo! Can you moo like a cow?",
            "¡Vaca! ¡Muuuuu! ¡Vaca graciosa! ¿Puedes hacer muu tú también?",
            "गाय! बाँ, बाँ! शरारती गाय बोली बाँ! क्या तुम भी बोल सकते हो?",
            "Vache ! Meuuuuuh ! Quelle drôle de vache ! Tu fais meuh toi aussi ?"
        ),
        Color(0xFFE9EFEA), Color(0xFF4A5D4E), 261.63),
    WordCard("duck", WordCategory.ANIMALS,
        LocalizedLabel("Duck", "Pato", "बत्तख", "Canard"),
        LocalizedLabel("Quack quack!", "¡Cuac cuac!", "क्वैक क्वैक!", "Coin coin !"),
        LocalizedLabel(
            "Duck..... Duck says quack! quack!",
            "Pato..... ¡El pato dice cuac! ¡cuac!",
            "बत्तख..... बत्तख बोली क्वैक! क्वैक!",
            "Canard..... Le canard fait coin ! coin !"
        ),
        LocalizedLabel(
            "Duck! Quack, quack, quack! Waddle, waddle, splash! What a goofy little ducky!",
            "¡Pato! ¡Cuac, cuac, cuac! ¡Pasito, pasito, plaf! ¡Qué patito tan divertido!",
            "बत्तख! क्वैक, क्वैक, क्वैक! ठुमक ठुमक छपाक! कितनी प्यारी बत्तख है!",
            "Canard ! Coin, coin, coin ! Dandine, dandine, plouf ! Quel drôle de caneton !"
        ),
        Color(0xFFF9F1DC), Color(0xFFB5842A), 392.0),
    WordCard("elephant", WordCategory.ANIMALS,
        LocalizedLabel("Elephant", "Elefante", "हाथी", "Éléphant"),
        LocalizedLabel("Toot!", "¡Barrito!", "तूतू!", "Barrit !"),
        LocalizedLabel(
            "Elephant..... Elephant goes toot!",
            "Elefante..... ¡El elefante hace tuuu!",
            "हाथी..... हाथी करता है तूतू!",
            "Éléphant..... L'éléphant fait tût !"
        ),
        LocalizedLabel(
            "Elephant! Toot, toot! Stomp, stomp, stomp go his big wiggly feet!",
            "¡Elefante! ¡Tuuu, tuuu! ¡Pum, pum, pum hacen sus patotas!",
            "हाथी! तूतू! धम्म, धम्म, धम्म चलते हैं उसके बड़े-बड़े पैर!",
            "Éléphant ! Tût, tût ! Poum, poum, poum font ses gros pieds rigolos !"
        ),
        Color(0xFFE6ECEF), Color(0xFF567282), 220.0),
    WordCard("frog", WordCategory.ANIMALS,
        LocalizedLabel("Frog", "Rana", "मेंढक", "Grenouille"),
        LocalizedLabel("Ribbit!", "¡Croac!", "टर्र टर्र!", "Croâ !"),
        LocalizedLabel(
            "Frog..... Frog says ribbit!",
            "Rana..... ¡La rana dice croac!",
            "मेंढक..... मेंढक बोला टर्र टर्र!",
            "Grenouille..... La grenouille fait croâ !"
        ),
        LocalizedLabel(
            "Frog! Ribbit, ribbit! Boing! Look at the happy green frog go hop, hop, hop!",
            "¡Rana! ¡Croac, croac! ¡Boing! ¡Mira cómo salta la ranita verde!",
            "मेंढक! टर्र, टर्र! उछल कूद! देखो हरा मेंढक फुदक फुदक कर कूदता है!",
            "Grenouille ! Croâ, croâ ! Boing ! Regarde la petite grenouille sauter !"
        ),
        Color(0xFFE7EFE6), Color(0xFF3F6E5B), 349.23),
    WordCard("apple", WordCategory.FRUITS,
        LocalizedLabel("Apple", "Manzana", "सेब", "Pomme"),
        LocalizedLabel("Crunch!", "¡Crac!", "कुरकुर!", "Croque !"),
        LocalizedLabel(
            "Apple..... Apple goes crunch!",
            "Manzana..... ¡La manzana hace crac!",
            "सेब..... सेब करता है कुरकुर!",
            "Pomme..... La pomme fait croc !"
        ),
        LocalizedLabel(
            "Apple! Crunch, crunch, crunch! Oh, yum! What a sweet, crisp little bite!",
            "¡Manzana! ¡Crac, crac, crac! ¡Qué rica, dulce y crujiente!",
            "सेब! कुरकुर, कुरकुर! वाह, कितना मीठा और मज़ेदार सेब है!",
            "Pomme ! Croc, croc, croc ! Miam, quelle bonne bouchée toute sucrée !"
        ),
        Color(0xFFF7E7E2), Color(0xFFB64F3E), 440.0),
    WordCard("banana", WordCategory.FRUITS,
        LocalizedLabel("Banana", "Plátano", "केला", "Banane"),
        LocalizedLabel("Yum yum!", "¡Qué rico!", "यम्मी!", "Miam !"),
        LocalizedLabel(
            "Banana..... Yum! yum!",
            "Plátano..... ¡Ñam! ¡ñam!",
            "केला..... यम्मी! यम्मी!",
            "Banane..... Miam ! miam !"
        ),
        LocalizedLabel(
            "Banana! Peel, peel, peel! Yum, yum, yum! Don't slip on the silly banana peel!",
            "¡Plátano! ¡A pelar! ¡Ñam, ñam! ¡Cuidado con resbalarte con la cáscara!",
            "केला! छीलो, छीलो! यम्मी यम्मी! अरे, छिलके पर फिसलना मत!",
            "Banane ! Épluche, épluche ! Miam, miam ! Attention à ne pas glisser !"
        ),
        Color(0xFFFAF3DC), Color(0xFFBA8F2D), 493.88),
    WordCard("orange", WordCategory.FRUITS,
        LocalizedLabel("Orange", "Naranja", "संतरा", "Orange"),
        LocalizedLabel("Juicy!", "¡Jugosa!", "रसीला!", "Juteuse !"),
        LocalizedLabel(
            "Orange..... Juicy orange!",
            "Naranja..... ¡Naranja jugosa!",
            "संतरा..... रसीला संतरा!",
            "Orange..... Orange juteuse !"
        ),
        LocalizedLabel(
            "Orange! Squish, splash, juicy! Roll, roll, roll goes the bouncy round orange!",
            "¡Naranja! ¡Jugosa y rica! ¡Rueda, rueda la naranja redondita!",
            "संतरा! अहा, रसीला! गोल गोल लुढ़कता प्यारा संतरा!",
            "Orange ! Juteuse ! Roule, roule, roule la jolie orange toute ronde !"
        ),
        Color(0xFFF9ECDE), Color(0xFFC57034), 392.0),
    WordCard("bus", WordCategory.VEHICLES,
        LocalizedLabel("Bus", "Autobús", "बस", "Bus"),
        LocalizedLabel("Beep beep!", "¡Pi pi!", "पीं पीं!", "Tut tut !"),
        LocalizedLabel(
            "Bus..... Bus goes beep! beep!",
            "Autobús..... ¡El autobús hace pi! ¡pi!",
            "बस..... बस बोली पीं! पीं!",
            "Bus..... Le bus fait tut ! tut !"
        ),
        LocalizedLabel(
            "Bus! Beep, beep, beep! All aboard! The wheels on the bus go round and round!",
            "¡Autobús! ¡Pi, pi, pi! ¡Todos arriba! ¡Las ruedas giran sin parar!",
            "बस! पीं, पीं, पीं! सब चढ़ जाओ! बस के पहिए घूमें गोल गोल!",
            "Bus ! Tut, tut, tut ! En voiture ! Les roues du bus tournent en rond !"
        ),
        Color(0xFFF9F2DD), Color(0xFFB78A2C), 329.63),
    WordCard("train", WordCategory.VEHICLES,
        LocalizedLabel("Train", "Tren", "रेलगाड़ी", "Train"),
        LocalizedLabel("Choo choo!", "¡Chucu chucu!", "छुक छुक!", "Tchou tchou !"),
        LocalizedLabel(
            "Train..... Train goes choo! choo!",
            "Tren..... ¡El tren hace chucu! ¡chucu!",
            "रेलगाड़ी..... रेलगाड़ी बोली छुक! छुक!",
            "Train..... Le train fait tchou ! tchou !"
        ),
        LocalizedLabel(
            "Train! Choo, choo! Chugga, chugga, chugga! Here comes the speedy little train!",
            "¡Tren! ¡Chú, chú! ¡Chucu, chucu! ¡Aquí viene el trencito veloz!",
            "रेलगाड़ी! छुक, छुक, छुक! लो आ गई तेज़ चलती प्यारी रेलगाड़ी!",
            "Train ! Tchou, tchou ! Voici le petit train qui file à toute allure !"
        ),
        Color(0xFFE6ECEF), Color(0xFF4A7C9B), 293.66),
    WordCard("boat", WordCategory.VEHICLES,
        LocalizedLabel("Boat", "Barco", "नाव", "Bateau"),
        LocalizedLabel("Splash!", "¡Plaf!", "छप छप!", "Plouf !"),
        LocalizedLabel(
            "Boat..... Boat goes splash!",
            "Barco..... ¡El barco hace plaf!",
            "नाव..... नाव बोली छप! छप!",
            "Bateau..... Le bateau fait plouf !"
        ),
        LocalizedLabel(
            "Boat! Splish, splash! Whoosh! Gently bobbing, up and down, across the water!",
            "¡Barco! ¡Plis, plas! ¡Baila suave arriba y abajo sobre el agua!",
            "नाव! छप, छप! लहरों पर ऊपर नीचे झूमती प्यारी नाव!",
            "Bateau ! Plouf, plouf ! Elle se balance doucement sur l'eau !"
        ),
        Color(0xFFE6EEF2), Color(0xFF46748B), 349.23),
    WordCard("sun", WordCategory.EVERYDAY,
        LocalizedLabel("Sun", "Sol", "सूरज", "Soleil"),
        LocalizedLabel("Warm light!", "¡Calorcito!", "गर्म धूप!", "Chaud !"),
        LocalizedLabel(
            "Sun..... Bright warm sun!",
            "Sol..... ¡Sol calientito!",
            "सूरज..... चमकीला सूरज!",
            "Soleil..... Beau soleil chaud !"
        ),
        LocalizedLabel(
            "Sun! Peekaboo, sunshine! Yay! Wake up, sleepyhead, it's a bright happy day!",
            "¡Sol! ¡Cucú, solecito! ¡Arriba dormilón, qué día tan alegre!",
            "सूरज! झाँकूँ! उठ जाओ प्यारे, चमकीला खुशियों भरा दिन आया!",
            "Soleil ! Coucou ! Réveille-toi petit bout, voilà une belle journée !"
        ),
        Color(0xFFFAF1D9), Color(0xFFC48A3A), 523.25),
    WordCard("moon", WordCategory.EVERYDAY,
        LocalizedLabel("Moon", "Luna", "चाँद", "Lune"),
        LocalizedLabel("Goodnight!", "¡Buenas noches!", "शुभ रात्रि!", "Bonne nuit !"),
        LocalizedLabel(
            "Moon..... Goodnight moon!",
            "Luna..... ¡Buenas noches luna!",
            "चाँद..... शुभ रात्रि चाँद!",
            "Lune..... Bonne nuit la lune !"
        ),
        LocalizedLabel(
            "Moon! Twinkle, twinkle! Shh, yawny moon says, goodnight, little star!",
            "¡Luna! ¡Brilla, brilla! ¡La luna dice buenas noches, estrellita!",
            "चाँद! टिमटिम टिमटिम! मीठी जम्हाई लेकर चाँद बोला, शुभ रात्रि तारे!",
            "Lune ! Brille, brille ! Chut, la lune bâille et dit bonne nuit !"
        ),
        Color(0xFFECEAF4), Color(0xFF69668A), 261.63),
    WordCard("flower", WordCategory.EVERYDAY,
        LocalizedLabel("Flower", "Flor", "फूल", "Fleur"),
        LocalizedLabel("Sniff sniff!", "¡Qué bien huele!", "महक!", "Mhm, ça sent bon !"),
        LocalizedLabel(
            "Flower..... Sniff! sniff!",
            "Flor..... ¡Qué bien huele!",
            "फूल..... सूँघो! सूँघो!",
            "Fleur..... Sniff ! sniff !"
        ),
        LocalizedLabel(
            "Flower! Sniff, sniff, sniff... ah, achoo! Haha, that flower tickled my nose!",
            "¡Flor! ¡Qué bien huele... achís! ¡Jaja, me hizo cosquillas en la nariz!",
            "फूल! सूँघो, सूँघो... आच्छीं! हाहा, फूल ने नाक में गुदगुदी कर दी!",
            "Fleur ! Sniff, sniff... atchoum ! Haha, elle m'a chatouillé le nez !"
        ),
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
