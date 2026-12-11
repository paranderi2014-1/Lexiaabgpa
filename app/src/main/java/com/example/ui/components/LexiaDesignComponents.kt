package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LexiaEyebrowStyle
import com.example.ui.theme.LexiaMetricNumberStyle
import com.example.ui.theme.LexiaTheme
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverLineEnd
import com.example.ui.theme.SilverLineStart

enum class LexiaTagTone {
    NEUTRAL,
    GREEN,
    RED,
    GOLD
}

@Composable
fun LexiaPageVisualBanner(
    @DrawableRes imageRes: Int,
    eyebrow: String,
    headline: String,
    subtitle: String = "LexIAParaguay · Asunción",
    modifier: Modifier = Modifier,
    height: Dp = 162.dp
) {
    val colors = LexiaTheme.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (colors.isDark) colors.bg else Color(0xFF1C1B19),
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, colors.line.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = headline,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colorStops = arrayOf(
                                0.0f to colors.visualScrimStart,
                                0.52f to colors.visualScrimMid,
                                1.0f to colors.visualScrimEnd
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = eyebrow.uppercase(),
                    style = LexiaEyebrowStyle,
                    color = colors.visualEyebrow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = headline,
                    fontFamily = PlayfairDisplayFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 20.sp,
                    lineHeight = 25.sp,
                    color = PureWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE2E9F0),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(56.dp)
                        .height(2.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(SilverLineStart, SilverLineEnd)
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun LexiaEyebrowHeader(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = LexiaTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = eyebrow.uppercase(),
            style = LexiaEyebrowStyle,
            color = colors.eyebrowGold
        )
        Text(
            text = title,
            fontFamily = PlayfairDisplayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 30.sp,
            color = colors.heading
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.muted
            )
        }
    }
}

@Composable
fun LexiaSectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    subtitleRight: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = LexiaTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = PlayfairDisplayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 19.sp,
            color = colors.heading,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.eyebrowGold
                )
            }
        } else if (!subtitleRight.isNullOrBlank()) {
            Text(
                text = subtitleRight,
                style = MaterialTheme.typography.labelSmall,
                color = colors.muted
            )
        }
    }
}

@Composable
fun LexiaSurfaceCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderColor: Color? = null,
    containerColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LexiaTheme.colors
    val cardColors = CardDefaults.cardColors(containerColor = containerColor ?: colors.card)
    val border = BorderStroke(1.dp, borderColor ?: colors.line)
    val shape = RoundedCornerShape(14.dp)
    val elevation = CardDefaults.cardElevation(defaultElevation = if (colors.isDark) 2.dp else 1.dp)

    if (onClick != null) {
        Card(
            onClick = onClick,
            shape = shape,
            colors = cardColors,
            border = border,
            elevation = elevation,
            modifier = modifier,
            content = content
        )
    } else {
        Card(
            shape = shape,
            colors = cardColors,
            border = border,
            elevation = elevation,
            modifier = modifier,
            content = content
        )
    }
}

@Composable
fun LexiaMetricTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    iconTint: Color? = null,
    iconContainerColor: Color? = null,
    valueColor: Color? = null,
    onClick: (() -> Unit)? = null
) {
    val colors = LexiaTheme.colors
    LexiaSurfaceCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    style = LexiaMetricNumberStyle,
                    color = valueColor ?: colors.heading,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconContainerColor ?: colors.metricIconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint ?: colors.metricIconInk,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
fun LexiaTagPill(
    text: String,
    tone: LexiaTagTone = LexiaTagTone.NEUTRAL,
    modifier: Modifier = Modifier
) {
    val colors = LexiaTheme.colors
    val (bg, fg) = when (tone) {
        LexiaTagTone.NEUTRAL -> colors.tagNeutralBg to colors.tagNeutralInk
        LexiaTagTone.GREEN -> colors.tagGreenBg to colors.tagGreenInk
        LexiaTagTone.RED -> colors.tagRedBg to colors.tagRedInk
        LexiaTagTone.GOLD -> colors.tagGoldBg to colors.tagGoldInk
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bg,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun LexiaCalloutBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    val colors = LexiaTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp))
            .background(colors.calloutBg)
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .heightIn(min = 42.dp)
                .background(colors.gold)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = colors.calloutInk,
            lineHeight = 17.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
fun LexiaSilverGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val colors = LexiaTheme.colors
    val shape = RoundedCornerShape(10.dp)
    Surface(
        shape = shape,
        color = Color.Transparent,
        shadowElevation = if (colors.isDark) 4.dp else 1.dp,
        modifier = modifier
            .heightIn(min = 46.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(colors.silverGradStart, colors.silverGradEnd)
                )
            )
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.silverBtnText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = colors.silverBtnText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LexiaFeaturePhotoCard(
    @DrawableRes imageRes: Int,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val colors = LexiaTheme.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, colors.line.copy(alpha = 0.5f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .height(148.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(colors.featureScrimTop, colors.featureScrimBottom)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    fontFamily = PlayfairDisplayFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE0E8EF),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private data class CorporatePhotoItem(
    @DrawableRes val imageRes: Int,
    val label: String,
    val title: String
)

private val CORPORATE_GALLERY_ITEMS = listOf(
    CorporatePhotoItem(
        imageRes = R.drawable.gallery_fachada_lexia,
        label = "LEXIAPARAGUAY",
        title = "Fachada corporativa de LexIAParaguay"
    ),
    CorporatePhotoItem(
        imageRes = R.drawable.gallery_biblioteca_lexia,
        label = "LEXIAPARAGUAY",
        title = "Biblioteca jurídica y espacio de consulta"
    ),
    CorporatePhotoItem(
        imageRes = R.drawable.gallery_sala_juntas,
        label = "LEXIAPARAGUAY",
        title = "Sala de juntas ejecutiva con vista urbana"
    )
)

@Composable
fun LexiaPhotoGallerySection(modifier: Modifier = Modifier) {
    val colors = LexiaTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "IDENTIDAD CORPORATIVA",
                style = LexiaEyebrowStyle,
                color = colors.eyebrowGold
            )
            Text(
                text = "Un entorno jurídico a la altura de tus desafíos",
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 25.sp,
                color = colors.heading
            )
            Text(
                text = "Espacios · Tecnología · Visión estratégica",
                style = MaterialTheme.typography.labelSmall,
                color = colors.muted
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= 660.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CORPORATE_GALLERY_ITEMS.forEachIndexed { idx, item ->
                        CorporatePhotoCard(
                            item = item,
                            modifier = Modifier
                                .weight(if (idx == 0) 1.15f else 1f)
                                .height(195.dp)
                        )
                    }
                }
            } else {
                LazyRow(
                    contentPadding = PaddingValues(end = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(CORPORATE_GALLERY_ITEMS) { item ->
                        CorporatePhotoCard(
                            item = item,
                            modifier = Modifier
                                .width(276.dp)
                                .height(186.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CorporatePhotoCard(
    item: CorporatePhotoItem,
    modifier: Modifier = Modifier
) {
    val colors = LexiaTheme.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, colors.line.copy(alpha = 0.5f)),
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = item.imageRes),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.32f to Color.Transparent,
                            1.0f to if (colors.isDark) Color(0xE606182F) else Color(0xD8141311)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = item.label,
                    style = LexiaEyebrowStyle,
                    fontSize = 8.5.sp,
                    color = colors.visualEyebrow
                )
                Text(
                    text = item.title,
                    fontFamily = PlayfairDisplayFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    color = PureWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
