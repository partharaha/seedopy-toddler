package com.tinysprout.toddlerlearn.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.data.WORLD_LIST
import com.tinysprout.toddlerlearn.model.AgeMode
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.WorldId
import com.tinysprout.toddlerlearn.model.WorldMeta
import com.tinysprout.toddlerlearn.ui.artwork.MatchWorldGraphic
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.FooterGrayInk
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderSubtle
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk

@Composable
fun HomeWorldsScreen(
    settings: AppSettings,
    onSelectWorld: (WorldId) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 900.dp -> 3
            maxWidth >= 560.dp -> 2
            else -> 1
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(span = { GridItemSpan(columns) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = if (settings.childName.isNotBlank()) {
                            stringResource(R.string.hello_child, settings.childName)
                        } else {
                            stringResource(R.string.hello_explorer)
                        },
                        style = MaterialTheme.typography.displayLarge,
                        color = CharcoalInk,
                    )
                    Text(
                        text = stringResource(R.string.home_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmGrayInk,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (settings.ageMode == AgeMode.MONTHS_18_24) {
                            stringResource(R.string.mode_18_24)
                        } else {
                            stringResource(R.string.mode_24_36)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedGrayInk,
                    )
                }
            }

            items(WORLD_LIST, key = { it.id.name }) { world ->
                WorldCardItem(
                    world = world,
                    onClick = { onSelectWorld(world.id) },
                )
            }

            item(span = { GridItemSpan(columns) }) {
                Text(
                    text = stringResource(R.string.footer_tagline),
                    style = MaterialTheme.typography.labelMedium,
                    color = FooterGrayInk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 8.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun WorldCardItem(
    world: WorldMeta,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = world.bgTint,
        border = BorderStroke(1.dp, LinenBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("world_card_${world.id.name.lowercase()}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(Color(0xFFF3EDE2)),
            ) {
                if (world.imageRes != null) {
                    Image(
                        painter = painterResource(id = world.imageRes),
                        contentDescription = stringResource(world.titleRes),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    MatchWorldGraphic(modifier = Modifier.fillMaxSize())
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(world.titleRes),
                    style = MaterialTheme.typography.headlineMedium,
                    color = CharcoalInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(world.subtitleRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmGrayInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
