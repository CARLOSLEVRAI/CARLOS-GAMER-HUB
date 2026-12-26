package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.DarkPurple
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.DeepViolet
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.SunsetPink

/**
 * Official CARLOS 4 QUALITY Vice City brand emblem with neon magenta / electric purple / sunset ring.
 * Uses the exact user-provided artwork without distortion or replacement.
 */
@Composable
fun CarlosBrandLogo(
    size: Dp = 46.dp,
    ringWidth: Dp = 2.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (size >= 100.dp) 18.dp else 8.dp,
                shape = CircleShape,
                ambientColor = NeonMagenta,
                spotColor = ElectricPurple
            )
            .clip(CircleShape)
            .background(MidnightBlack)
            .border(
                width = ringWidth,
                brush = Brush.sweepGradient(
                    listOf(NeonMagenta, SunsetPink, SunsetOrange, ElectricPurple, NeonMagenta)
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_cg_foreground),
            contentDescription = stringResource(R.string.brand_wordmark),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size - ringWidth * 2)
                .clip(CircleShape)
        )
    }
}

/**
 * Subtle Vice City carbon-fiber weave & ambient purple/magenta horizon glow behind screens.
 */
@Composable
fun PrecisionCircuitBackdrop(
    accent: Color = NeonMagenta,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        // Subtle diagonal carbon-fiber sheen lines
        val step = 22.dp.toPx()
        var x = -size.height
        while (x < size.width + size.height) {
            drawLine(
                color = DeepViolet.copy(alpha = 0.08f),
                start = Offset(x, 0f),
                end = Offset(x + size.height, size.height),
                strokeWidth = 1f
            )
            x += step
        }

        // Top ambient neon magenta / electric purple radial lighting wash
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    accent.copy(alpha = 0.16f),
                    ElectricPurple.copy(alpha = 0.09f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.85f, size.height * 0.04f),
                radius = size.width * 0.9f
            ),
            radius = size.width * 0.9f,
            center = Offset(size.width * 0.85f, size.height * 0.04f)
        )

        // Subtle left-side sunset pink horizon accent glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    SunsetPink.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.08f, size.height * 0.28f),
                radius = size.width * 0.65f
            ),
            radius = size.width * 0.65f,
            center = Offset(size.width * 0.08f, size.height * 0.28f)
        )

        // Fine metallic trace line near top
        drawLine(
            brush = Brush.horizontalGradient(listOf(Color.Transparent, accent.copy(alpha = 0.35f), SunsetOrange.copy(alpha = 0.2f), Color.Transparent)),
            start = Offset(0f, size.height * 0.14f),
            end = Offset(size.width, size.height * 0.14f),
            strokeWidth = 1.25f
        )
    }
}

/**
 * Editorial photographic category card used on the Home dashboard for all 8 core modules.
 */
@Composable
fun ArtworkCategoryCard(
    title: String,
    description: String,
    imageRes: Int,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    testTag: String = ""
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(imageRes) else null
    Surface(
        modifier = modifier
            .then(if (testTag.isNotBlank()) Modifier.testTag(testTag) else Modifier)
            .height(148.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = accent.copy(alpha = 0.45f),
                spotColor = ElectricPurple.copy(alpha = 0.35f)
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = DarkPurple,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(
                    accent.copy(alpha = 0.72f),
                    DeepViolet.copy(alpha = 0.65f),
                    SunsetOrange.copy(alpha = 0.22f)
                )
            )
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = imageRes,
                contentDescription = title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MidnightBlack.copy(alpha = 0.28f),
                                DeepBlack.copy(alpha = 0.66f),
                                MidnightBlack.copy(alpha = 0.94f)
                            )
                        )
                    )
            )
            // Top glossy neon accent line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(accent, SunsetPink.copy(alpha = 0.55f), Color.Transparent)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MidnightBlack.copy(alpha = 0.62f))
                            .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (!badgeText.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MidnightBlack.copy(alpha = 0.78f),
                            border = BorderStroke(0.75.dp, accent.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftWhite.copy(alpha = 0.80f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * High-impact Vice City photographic banner header for Hardware News, Deals, Crack Watch, and Game Library.
 */
@Composable
fun EditorialBannerHeader(
    title: String,
    subtitle: String,
    imageRes: Int,
    accent: Color = NeonMagenta,
    badgeLabel: String? = null,
    aspectRatioValue: Float = 16f / 6.6f,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(imageRes) else null
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatioValue)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = accent.copy(alpha = 0.45f),
                spotColor = ElectricPurple.copy(alpha = 0.3f)
            ),
        shape = RoundedCornerShape(18.dp),
        color = DarkPurple,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                listOf(accent.copy(alpha = 0.72f), DeepViolet.copy(alpha = 0.6f), SunsetOrange.copy(alpha = 0.38f))
            )
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model = imageRes,
                contentDescription = title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MidnightBlack.copy(alpha = 0.94f),
                                DeepBlack.copy(alpha = 0.66f),
                                DarkPurple.copy(alpha = 0.16f)
                            )
                        )
                    )
            )
            // Sunset pink-to-orange / neon magenta top highlight rail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(NeonMagenta, SunsetPink, SunsetOrange, Color.Transparent)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(16.dp)
                    .fillMaxWidth(0.84f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (!badgeLabel.isNullOrBlank()) {
                    StatusPill(
                        text = badgeLabel,
                        textColor = accent,
                        backgroundColor = MidnightBlack.copy(alpha = 0.78f)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = SoftWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftWhite.copy(alpha = 0.84f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Vice City neon magenta -> sunset pink -> sunset orange metallic divider sheen.
 */
@Composable
fun MetallicAccentDivider(
    accent: Color = NeonMagenta,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        ElectricPurple.copy(alpha = 0.65f),
                        accent.copy(alpha = 0.8f),
                        SunsetOrange.copy(alpha = 0.55f),
                        Color.Transparent
                    )
                )
            )
    )
}
