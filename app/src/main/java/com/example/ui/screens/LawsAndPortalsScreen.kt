package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LawArticle
import com.example.data.model.LegalField
import com.example.data.model.PortalResource
import com.example.ui.components.LexiaCalloutBanner
import com.example.ui.components.LexiaPageVisualBanner
import com.example.ui.components.LexiaSectionHeader
import com.example.ui.components.LexiaSurfaceCard
import com.example.ui.components.LexiaTagPill
import com.example.ui.components.LexiaTagTone
import com.example.ui.theme.LexiaTheme
import com.example.ui.theme.PlayfairDisplayFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LawsAndPortalsScreen(
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    laws: List<LawArticle>,
    searchQuery: String,
    selectedField: LegalField?,
    selectedArticle: LawArticle?,
    favoriteUrls: Set<String> = emptySet(),
    onToggleFavorite: (title: String, url: String, code: String, category: String) -> Unit = { _, _, _, _ -> },
    onOpenUrl: (url: String, title: String) -> Unit = { _, _ -> },
    onSearchQueryChanged: (String) -> Unit,
    onFieldSelected: (LegalField?) -> Unit,
    onSelectArticle: (LawArticle?) -> Unit,
    onAskAiAboutArticle: (prompt: String, topicTag: String) -> Unit,
    onOpenPortal: (PortalResource) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LexiaTheme.colors
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
    ) {
        PrimaryTabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = colors.topbar,
            contentColor = colors.heading,
            indicator = {
                TabRowDefaults.PrimaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedSubTab),
                    color = colors.gold
                )
            },
            divider = { HorizontalDivider(color = colors.line) }
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { onSelectSubTab(0) },
                selectedContentColor = colors.heading,
                unselectedContentColor = colors.muted,
                text = { Text("Códigos y CSJ", maxLines = 1, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("laws_subtab_codes")
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { onSelectSubTab(1) },
                selectedContentColor = colors.heading,
                unselectedContentColor = colors.muted,
                text = { Text("Portales BACN", maxLines = 1, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("laws_subtab_bacn")
            )
        }

        if (selectedSubTab == 0) {
            LawSearchBody(
                laws = laws,
                searchQuery = searchQuery,
                selectedField = selectedField,
                selectedArticle = selectedArticle,
                onSearchQueryChanged = onSearchQueryChanged,
                onFieldSelected = onFieldSelected,
                onSelectArticle = onSelectArticle,
                onAskAiAboutArticle = onAskAiAboutArticle
            )
        } else {
            NormativaScreen(
                favoriteUrls = favoriteUrls,
                onToggleFavorite = onToggleFavorite,
                onOpenUrl = onOpenUrl,
                onOpenPortal = onOpenPortal,
                onAskInChat = onAskAiAboutArticle
            )
        }
    }
}

@Composable
private fun LawSearchBody(
    laws: List<LawArticle>,
    searchQuery: String,
    selectedField: LegalField?,
    selectedArticle: LawArticle?,
    onSearchQueryChanged: (String) -> Unit,
    onFieldSelected: (LegalField?) -> Unit,
    onSelectArticle: (LawArticle?) -> Unit,
    onAskAiAboutArticle: (prompt: String, topicTag: String) -> Unit
) {
    val colors = LexiaTheme.colors
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
    ) {
        Surface(
            color = colors.card,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChanged,
                    placeholder = {
                        Text(
                            "Buscar artículo, ley, código o palabra clave...",
                            color = colors.muted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = colors.eyebrowGold
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchQueryChanged("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Limpiar", tint = colors.muted)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.inputBg,
                        unfocusedContainerColor = colors.inputBg,
                        focusedBorderColor = colors.gold,
                        unfocusedBorderColor = colors.inputBorder,
                        focusedTextColor = colors.ink,
                        unfocusedTextColor = colors.ink
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("law_search_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedField == null,
                        onClick = { onFieldSelected(null) },
                        label = { Text("Todos", fontWeight = FontWeight.SemiBold) },
                        shape = RoundedCornerShape(8.dp),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedField == null,
                            borderColor = colors.line,
                            selectedBorderColor = colors.tabActiveBg
                        ),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = colors.softSurface,
                            labelColor = colors.tabInactiveInk,
                            selectedContainerColor = colors.tabActiveBg,
                            selectedLabelColor = colors.tabActiveInk
                        )
                    )
                    LegalField.entries.forEach { field ->
                        val isSelected = selectedField == field
                        FilterChip(
                            selected = isSelected,
                            onClick = { onFieldSelected(if (isSelected) null else field) },
                            label = { Text(field.displayName, fontWeight = FontWeight.SemiBold) },
                            shape = RoundedCornerShape(8.dp),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = colors.line,
                                selectedBorderColor = colors.tabActiveBg
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = colors.softSurface,
                                labelColor = colors.tabInactiveInk,
                                selectedContainerColor = colors.tabActiveBg,
                                selectedLabelColor = colors.tabActiveInk
                            )
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = colors.line)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                LexiaPageVisualBanner(
                    imageRes = R.drawable.visual_estrategia_legal,
                    eyebrow = "COMPENDIO NORMATIVO VIGENTE",
                    headline = "Códigos y Legislación Paraguaya",
                    subtitle = "Artículos clave, doctrina y criterios de la CSJ",
                    height = 134.dp
                )
            }

            item {
                LexiaSectionHeader(
                    title = "${laws.size} normas encontradas",
                    subtitleRight = "República del Paraguay"
                )
            }

            items(laws, key = { it.id }) { law ->
                LawArticleCard(
                    law = law,
                    onClick = { onSelectArticle(law) },
                    onAskAi = {
                        onAskAiAboutArticle(
                            "¿Cómo se aplica e interpreta el ${law.articleNumber} de la ${law.codeName} ('${law.title}')?",
                            law.field.displayName
                        )
                    }
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (selectedArticle != null) {
        LawArticleDetailDialog(
            article = selectedArticle,
            onDismiss = { onSelectArticle(null) },
            onCopy = {
                val fullText = "${selectedArticle.codeName} - ${selectedArticle.articleNumber}\n" +
                    "${selectedArticle.title}\n\n${selectedArticle.content}\n\n" +
                    (selectedArticle.jurisprudenceQuote ?: "")
                clipboardManager.setText(AnnotatedString(fullText))
                Toast.makeText(context, "Artículo copiado", Toast.LENGTH_SHORT).show()
            },
            onAskAi = {
                val art = selectedArticle
                onSelectArticle(null)
                onAskAiAboutArticle(
                    "Explícame detalladamente con jurisprudencia cómo opera el ${art.articleNumber} de la ${art.codeName}.",
                    art.field.displayName
                )
            }
        )
    }
}

@Composable
fun LawArticleCard(
    law: LawArticle,
    onClick: () -> Unit,
    onAskAi: () -> Unit
) {
    val colors = LexiaTheme.colors
    LexiaSurfaceCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("law_card_${law.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LexiaTagPill(
                    text = law.articleNumber,
                    tone = LexiaTagTone.GOLD
                )
                LexiaTagPill(
                    text = law.field.displayName,
                    tone = LexiaTagTone.NEUTRAL
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = law.title,
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 21.sp,
                color = colors.heading
            )

            Text(
                text = law.codeName,
                style = MaterialTheme.typography.labelMedium,
                color = colors.eyebrowGold,
                modifier = Modifier.padding(top = 3.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = law.content,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 3,
                color = colors.muted,
                lineHeight = 18.sp
            )

            if (!law.jurisprudenceQuote.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.calloutBg)
                        .padding(9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Gavel,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = colors.eyebrowGold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = law.jurisprudenceQuote,
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic,
                        maxLines = 2,
                        color = colors.calloutInk
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onAskAi,
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.eyebrowGold)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Consultar con IA", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun LawArticleDetailDialog(
    article: LawArticle,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onAskAi: () -> Unit
) {
    val colors = LexiaTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        title = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LexiaTagPill(text = article.articleNumber, tone = LexiaTagTone.GOLD)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = colors.muted)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = article.title,
                    fontFamily = PlayfairDisplayFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = colors.heading
                )
                Text(
                    text = article.codeName,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.eyebrowGold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = "TEXTO LEGAL",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.eyebrowGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = article.content,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 21.sp,
                    color = colors.ink
                )

                if (!article.jurisprudenceQuote.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "JURISPRUDENCIA DE LA CORTE SUPREMA DE JUSTICIA",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.eyebrowGold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LexiaCalloutBanner(text = article.jurisprudenceQuote)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAskAi,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryBtnBg,
                    contentColor = colors.primaryBtnText
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Preguntar a IA")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onCopy,
                border = BorderStroke(1.dp, colors.line),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.ink),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copiar")
            }
        }
    )
}
