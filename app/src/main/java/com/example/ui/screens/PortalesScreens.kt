package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ParaguayanLegalCatalog
import com.example.data.model.PortalResource
import com.example.ui.components.LexiaEyebrowHeader
import com.example.ui.components.LexiaPageVisualBanner
import com.example.ui.components.LexiaSectionHeader
import com.example.ui.components.LexiaSurfaceCard
import com.example.ui.components.LexiaTagPill
import com.example.ui.components.LexiaTagTone
import com.example.ui.theme.LexiaTheme
import com.example.ui.theme.PlayfairDisplayFamily

@Composable
fun NormativaScreen(
    favoriteUrls: Set<String> = emptySet(),
    onToggleFavorite: (title: String, url: String, code: String, category: String) -> Unit = { _, _, _, _ -> },
    onOpenUrl: (url: String, title: String) -> Unit = { _, _ -> },
    onOpenPortal: (PortalResource) -> Unit,
    onAskInChat: (String, String) -> Unit
) {
    val colors = LexiaTheme.colors

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LexiaPageVisualBanner(
                imageRes = R.drawable.visual_estrategia_legal,
                eyebrow = "CONGRESO NACIONAL · BACN",
                headline = "Legislación Paraguaya (BACN)",
                subtitle = "Biblioteca y Archivo Central con consulta asistida por IA",
                height = 144.dp
            )
        }

        items(ParaguayanLegalCatalog.bacnPortals, key = { it.id }) { portal ->
            val isFav = favoriteUrls.any { it.equals(portal.url, ignoreCase = true) }
            PortalCard(
                portal = portal,
                icon = Icons.AutoMirrored.Filled.MenuBook,
                isFavorite = isFav,
                onToggleFavorite = {
                    onToggleFavorite(portal.title, portal.url, portal.badge, "BACN")
                },
                onClick = { onOpenPortal(portal) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            LexiaEyebrowHeader(
                eyebrow = "MARCADORES NORMATIVOS",
                title = "Leyes BACN para guardar como favorito",
                subtitle = "Toca la estrella para fijar una ley específica de la BACN en tu perfil y en Inicio."
            )
        }

        items(ParaguayanLegalCatalog.bacnDirectLinks, key = { it.id }) { link ->
            val isFav = favoriteUrls.any { it.equals(link.url, ignoreCase = true) }
            LexiaSurfaceCard(
                onClick = { onOpenUrl(link.url, link.title) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bacn_direct_${link.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        LexiaTagPill(
                            text = link.lawCodeOrArticle,
                            tone = LexiaTagTone.GOLD
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = link.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.heading
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = link.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted
                        )
                    }
                    IconButton(
                        onClick = {
                            onToggleFavorite(link.title, link.url, link.lawCodeOrArticle, link.category)
                        },
                        modifier = Modifier.testTag("fav_toggle_${link.id}")
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = if (isFav) "Quitar de favoritos" else "Guardar como favorito",
                            tint = if (isFav) colors.gold else colors.muted
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            LexiaSectionHeader(title = "Consultas rápidas por código paraguayo")
        }

        item {
            val codes = listOf(
                "Código Civil Paraguayo (Ley N° 1183/85)" to "Resume la estructura principal y los libros del Código Civil Paraguayo (Ley N° 1183/85) y sus reformas más relevantes.",
                "Código Procesal Civil (Ley N° 1337/88)" to "Resume los tipos de procesos, plazos ordinarios y recursos previstos en el Código Procesal Civil paraguayo (Ley N° 1337/88).",
                "Código Penal Paraguayo (Ley N° 1160/97)" to "Explica la clasificación de hechos punibles (crímenes y delitos) y la prescripción en el Código Penal Paraguayo (Ley N° 1160/97).",
                "Código del Trabajo (Ley N° 213/93)" to "Explica los derechos fundamentales del trabajador, jornada laboral, aguinaldo y causales de terminación en el Código del Trabajo paraguayo."
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                codes.forEachIndexed { idx, (label, prompt) ->
                    LexiaSurfaceCard(
                        onClick = { onAskInChat(prompt, "BACN") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bacn_code_prompt_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.metricIconBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = colors.eyebrowGold,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.heading
                                )
                                Text(
                                    text = "Consultar síntesis jurídica con IA",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.muted
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Consultar",
                                tint = colors.muted
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
fun GestionJudicialScreen(
    onOpenPortal: (PortalResource) -> Unit
) {
    val colors = LexiaTheme.colors
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LexiaPageVisualBanner(
                imageRes = R.drawable.visual_portales_oficiales,
                eyebrow = "PODER JUDICIAL & CORTE SUPREMA",
                headline = "Gestión Judicial (PJ / CSJ)",
                subtitle = "Ingresos judiciales, jurisprudencia y Consulta Rápida IA",
                height = 148.dp
            )
        }

        items(ParaguayanLegalCatalog.csjPortals, key = { it.id }) { portal ->
            PortalCard(
                portal = portal,
                icon = if (portal.id == "pj_portal") Icons.Filled.AccountBalance else Icons.Filled.Gavel,
                onClick = { onOpenPortal(portal) }
            )
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun PortalCard(
    portal: PortalResource,
    icon: ImageVector,
    isFavorite: Boolean? = null,
    onToggleFavorite: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val colors = LexiaTheme.colors
    LexiaSurfaceCard(
        onClick = onClick,
        containerColor = if (portal.isHighlighted) colors.softSurface else colors.card,
        borderColor = if (portal.isHighlighted) colors.gold.copy(alpha = 0.72f) else colors.line,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("portal_card_${portal.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (portal.isHighlighted) colors.tagGoldBg else colors.metricIconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (portal.isHighlighted) colors.eyebrowGold else colors.metricIconInk,
                    modifier = Modifier.size(23.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                LexiaTagPill(
                    text = portal.badge,
                    tone = if (portal.isHighlighted) LexiaTagTone.GOLD else LexiaTagTone.NEUTRAL
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = portal.title,
                    fontFamily = PlayfairDisplayFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = colors.heading
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = portal.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (isFavorite != null && onToggleFavorite != null) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = if (isFavorite) "Quitar de favoritos" else "Guardar como favorito",
                        tint = if (isFavorite) colors.gold else colors.muted
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Abrir ${portal.title}",
                tint = colors.eyebrowGold
            )
        }
    }
}
