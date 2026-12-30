package com.tinysprout.toddlerlearn.ui.screens.worlds

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.audio.ToddlerSoundEngine
import com.tinysprout.toddlerlearn.data.WORD_CARDS
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.SupportedLanguage
import com.tinysprout.toddlerlearn.model.WordCard
import com.tinysprout.toddlerlearn.model.WordCategory
import com.tinysprout.toddlerlearn.ui.artwork.WordIllustration
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.CreamBackground
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderControl
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderGrid
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderSubtle
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.StoneInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FirstWordsWorldScreen(
    settings: AppSettings,
    soundEngine: ToddlerSoundEngine,
    onWordTapped: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var category by remember { mutableStateOf(WordCategory.ALL) }
    var activeCard by remember { mutableStateOf(WORD_CARDS.first()) }
    var bouncingId by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val visibleCards = remember(category) {
        if (category == WordCategory.ALL) WORD_CARDS
        else WORD_CARDS.filter { it.category == category }
    }

    fun handleTap(card: WordCard) {
        activeCard = card
        bouncingId = card.id
        scope.launch {
            delay(430)
            if (bouncingId == card.id) bouncingId = null
        }
        val word = card.label.pick(settings.language)
        val sound = card.soundCue.pick(settings.language)
        soundEngine.playChime(card.noteFreq, settings.soundEnabled)
        soundEngine.speakWord("$word. $sound", settings)
        onWordTapped(card.id)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 820.dp -> 5
            maxWidth >= 560.dp -> 3
            else -> 2
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Category filter pills
            item(span = { GridItemSpan(columns) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    WordCategory.entries.forEach { cat ->
                        val isActive = category == cat
                        Surface(
                            onClick = { category = cat },
                            shape = CircleShape,
                            color = if (isActive) SagePrimary else SoftStonePill,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("words_cat_${cat.name.lowercase()}"),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isActive) CreamBackground else StoneInk,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // Spotlight Banner
            item(span = { GridItemSpan(columns) }) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = activeCard.bgTint,
                    border = BorderStroke(1.dp, LinenBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = WarmWhiteCard,
                            border = BorderStroke(1.dp, LinenBorderSubtle),
                            modifier = Modifier.size(96.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                                WordIllustration(id = activeCard.id, modifier = Modifier.fillMaxSize())
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = activeCard.label.pick(settings.language),
                                style = MaterialTheme.typography.headlineLarge,
                                color = CharcoalInk,
                            )
                            Text(
                                text = activeCard.soundCue.pick(settings.language),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                                color = activeCard.accentColor,
                            )
                            if (settings.language != SupportedLanguage.EN) {
                                Text(
                                    text = "English: ${activeCard.label.en}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedGrayInk,
                                )
                            }
                        }

                        Surface(
                            onClick = { handleTap(activeCard) },
                            shape = CircleShape,
                            color = WarmWhiteCard,
                            border = BorderStroke(1.dp, LinenBorderControl),
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .testTag("words_say_it_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = stringResource(R.string.say_it),
                                    tint = CharcoalInk,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = stringResource(R.string.say_it),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CharcoalInk,
                                )
                            }
                        }
                    }
                }
            }

            // Forgiving Word Grid
            items(visibleCards, key = { it.id }) { card ->
                val isSelected = activeCard.id == card.id
                val cardScale by animateFloatAsState(
                    targetValue = if (bouncingId == card.id) 1.07f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                    label = "wordBounce_${card.id}",
                )

                Surface(
                    onClick = { handleTap(card) },
                    shape = RoundedCornerShape(24.dp),
                    color = card.bgTint,
                    border = BorderStroke(
                        width = 2.dp,
                        color = if (isSelected) SagePrimary else LinenBorderGrid,
                    ),
                    modifier = Modifier
                        .heightIn(min = 158.dp)
                        .graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                        }
                        .testTag("word_card_${card.id}"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        WordIllustration(
                            id = card.id,
                            modifier = Modifier.size(84.dp),
                        )
                        if (settings.showWordLabels) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = card.label.pick(settings.language),
                                style = MaterialTheme.typography.titleLarge,
                                color = CharcoalInk,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}
