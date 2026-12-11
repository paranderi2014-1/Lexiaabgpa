package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppGlobalConfig
import com.example.data.model.BacnFavorite
import com.example.data.model.LegalConversation
import com.example.data.model.LegalNote
import com.example.data.model.OfficialNotice
import com.example.data.model.ParaguayanLegalCatalog
import com.example.data.model.PortalResource
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.ParaguayanLawData
import com.example.ui.components.LexiaCalloutBanner
import com.example.ui.components.LexiaFeaturePhotoCard
import com.example.ui.components.LexiaMetricTile
import com.example.ui.components.LexiaPhotoGallerySection
import com.example.ui.components.LexiaSectionHeader
import com.example.ui.components.LexiaSilverGradientButton
import com.example.ui.components.LexiaSurfaceCard
import com.example.ui.components.LexiaTagPill
import com.example.ui.components.LexiaTagTone
import com.example.ui.theme.LexiaEyebrowStyle
import com.example.ui.theme.LexiaTheme
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverLineEnd
import com.example.ui.theme.SilverLineStart
import com.example.ui.theme.StatusResolved
import com.example.ui.theme.StatusUrgent
import com.example.ui.viewmodel.AppTab

@Composable
fun InicioScreen(
    userDisplayName: String,
    userEmail: String,
    userProfile: UserProfile,
    isAdmin: Boolean,
    casesCount: Int,
    urgentDeadlinesCount: Int,
    officialNoticesState: UiState<List<OfficialNotice>>,
    bacnFavoritesState: UiState<List<BacnFavorite>>,
    conversationsState: UiState<List<LegalConversation>>,
    notesState: UiState<List<LegalNote>>,
    appGlobalConfig: AppGlobalConfig,
    onStartNewChat: () -> Unit,
    onRunPromptTemplate: (String, String) -> Unit,
    onOpenConversation: (String) -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onOpenLawsTab: (Int) -> Unit,
    onOpenDespachoTab: (Int) -> Unit,
    onOpenPortal: (PortalResource) -> Unit,
    onOpenUrl: (url: String, title: String) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onSaveNote: (noteId: String?, title: String, content: String, category: String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onSignOutClick: () -> Unit
) {
    val colors = LexiaTheme.colors
    var editingNote by remember { mutableStateOf<LegalNote?>(null) }
    var showNewNoteDialog by remember { mutableStateOf(false) }

    val conversationsList = (conversationsState as? UiState.Success)?.data.orEmpty()
    val notesList = (notesState as? UiState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Greeting & Role Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Bienvenido, ${userDisplayName.ifBlank { "Colega" }}",
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 22.sp,
                            color = colors.heading,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isAdmin) {
                            Surface(
                                color = colors.tagGoldBg,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .clickable { onNavigateTab(AppTab.ADMIN) }
                                    .testTag("admin_role_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = colors.tagGoldInk,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Administrador",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.tagGoldInk
                                    )
                                }
                            }
                        }
                    }
                    if (userEmail.isNotBlank()) {
                        val roleTag = if (isAdmin) "Administrador" else "Abogado"
                        Text(
                            text = "$userEmail • $roleTag (${userProfile.shortLabel})",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onSignOutClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = stringResource(R.string.sign_out),
                        tint = colors.muted
                    )
                }
            }
        }

        // Editorial Hero Banner matching HTML .hero (visual_principal_hero)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (colors.isDark) colors.bg else Color(0xFF1C1B19),
                border = BorderStroke(1.dp, colors.line.copy(alpha = 0.5f)),
                shadowElevation = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.visual_principal_hero),
                        contentDescription = "LexIAParaguay Estudio Jurídico",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(18.dp))
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colorStops = arrayOf(
                                        0.0f to colors.visualScrimStart,
                                        0.58f to colors.visualScrimMid,
                                        1.0f to colors.visualScrimEnd
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "ESTUDIO JURÍDICO CORPORATIVO · ${userProfile.shortLabel.uppercase()}",
                            style = LexiaEyebrowStyle,
                            color = colors.visualEyebrow
                        )
                        Text(
                            text = appGlobalConfig.welcomeHeadline.ifBlank {
                                "Inteligencia jurídica. Visión estratégica."
                            },
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 25.sp,
                            lineHeight = 30.sp,
                            color = PureWhite
                        )
                        Text(
                            text = "Consultas multi-turno fundamentadas en el BACN, Códigos vigentes y Acordadas de la CSJ.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE2E9F0)
                        )
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(2.dp)
                                .background(
                                    Brush.horizontalGradient(listOf(SilverLineStart, SilverLineEnd))
                                )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LexiaSilverGradientButton(
                                text = "Iniciar nueva consulta",
                                icon = Icons.Filled.ChatBubbleOutline,
                                onClick = onStartNewChat,
                                modifier = Modifier.testTag("hero_start_chat_button")
                            )
                        }
                    }
                }
            }
        }

        // 4-Metric Editorial Grid matching HTML .g4
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LexiaMetricTile(
                        title = "Expedientes",
                        value = "$casesCount",
                        subtitle = "Gestión del despacho",
                        icon = Icons.Filled.Folder,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenDespachoTab(0) }
                    )
                    LexiaMetricTile(
                        title = "Plazos urgentes",
                        value = "$urgentDeadlinesCount",
                        subtitle = if (urgentDeadlinesCount > 0) "Vencen <= 3 días" else "Términos al día",
                        icon = Icons.Filled.CalendarMonth,
                        iconTint = if (urgentDeadlinesCount > 0) colors.tagRedInk else colors.tagGreenInk,
                        iconContainerColor = if (urgentDeadlinesCount > 0) colors.tagRedBg else colors.tagGreenBg,
                        valueColor = if (urgentDeadlinesCount > 0) colors.tagRedInk else colors.heading,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenDespachoTab(1) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LexiaMetricTile(
                        title = "Consultas IA",
                        value = "${conversationsList.size}",
                        subtitle = "${notesList.size} notas guardadas",
                        icon = Icons.Filled.AutoAwesome,
                        iconTint = colors.tagGoldInk,
                        iconContainerColor = colors.tagGoldBg,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(AppTab.CHAT) }
                    )
                    LexiaMetricTile(
                        title = "Normas PY",
                        value = "${ParaguayanLawData.paraguayanLaws.size}",
                        subtitle = "Catálogo paraguayo",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenLawsTab(0) }
                    )
                }
            }
        }

        // Accesos de Trabajo (Despacho Shortcuts)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LexiaSectionHeader(
                    title = "Accesos de trabajo",
                    subtitleRight = "Herramientas principales"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DespachoShortcutCard(
                        title = "Expedientes",
                        badge = "$casesCount causas",
                        icon = Icons.Filled.Folder,
                        tone = LexiaTagTone.NEUTRAL,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_shortcut_cases"),
                        onClick = { onOpenDespachoTab(0) }
                    )
                    DespachoShortcutCard(
                        title = "Plazos Art. 145",
                        badge = if (urgentDeadlinesCount > 0) {
                            "$urgentDeadlinesCount urgentes"
                        } else {
                            "Al día"
                        },
                        icon = Icons.Filled.CalendarMonth,
                        tone = if (urgentDeadlinesCount > 0) LexiaTagTone.RED else LexiaTagTone.GREEN,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_shortcut_deadlines"),
                        onClick = { onOpenDespachoTab(1) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DespachoShortcutCard(
                        title = "Leyes y CSJ",
                        badge = "${ParaguayanLawData.paraguayanLaws.size} artículos",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        tone = LexiaTagTone.GOLD,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_shortcut_laws"),
                        onClick = { onOpenLawsTab(0) }
                    )
                    DespachoShortcutCard(
                        title = "Reportes",
                        badge = "CSV / Informe",
                        icon = Icons.Filled.Analytics,
                        tone = LexiaTagTone.NEUTRAL,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_shortcut_reports"),
                        onClick = { onNavigateTab(AppTab.REPORTES) }
                    )
                }
            }
        }

        // Quick Prompt Templates
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LexiaSectionHeader(
                    title = "Consultas frecuentes",
                    subtitleRight = "Plantillas IA"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(ParaguayanLegalCatalog.promptTemplates) { template ->
                        LexiaSurfaceCard(
                            onClick = {
                                onRunPromptTemplate(template.prompt, template.topicTag)
                            },
                            modifier = Modifier
                                .width(244.dp)
                                .testTag("prompt_template_${template.topicTag.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LexiaTagPill(
                                    text = template.topicTag,
                                    tone = LexiaTagTone.GOLD
                                )
                                Text(
                                    text = template.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.heading,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = template.prompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.muted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Official Portals Quick Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LexiaSectionHeader(
                    title = "Portales Oficiales",
                    actionLabel = "Ver todos",
                    onAction = { onOpenDespachoTab(2) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickPortalCard(
                        title = "Legislación BACN",
                        subtitle = "Leyes y Códigos",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_portal_bacn"),
                        onClick = { onOpenPortal(ParaguayanLegalCatalog.bacnPortals.first()) }
                    )
                    QuickPortalCard(
                        title = "Gestión CSJ / PJ",
                        subtitle = "Ingresos y Fallos",
                        icon = Icons.Filled.Gavel,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_portal_csj"),
                        onClick = { onOpenPortal(ParaguayanLegalCatalog.csjPortals[1]) }
                    )
                }
            }
        }

        // Entorno Institucional (3 feature photo cards matching HTML)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LexiaSectionHeader(title = "Entorno institucional")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        LexiaFeaturePhotoCard(
                            imageRes = R.drawable.visual_despacho_ejecutivo,
                            title = "Espacios ejecutivos",
                            subtitle = "Una experiencia de trabajo profesional y organizada.",
                            modifier = Modifier.width(248.dp),
                            onClick = { onOpenDespachoTab(0) }
                        )
                    }
                    item {
                        LexiaFeaturePhotoCard(
                            imageRes = R.drawable.visual_estrategia_legal,
                            title = "Estrategia legal",
                            subtitle = "Herramientas para decisiones jurídicas informadas.",
                            modifier = Modifier.width(248.dp),
                            onClick = { onOpenLawsTab(0) }
                        )
                    }
                    item {
                        LexiaFeaturePhotoCard(
                            imageRes = R.drawable.visual_reportes_empresas,
                            title = "Empresas y clientes",
                            subtitle = "Soluciones jurídicas para organizaciones.",
                            modifier = Modifier.width(248.dp),
                            onClick = { onNavigateTab(AppTab.REPORTES) }
                        )
                    }
                }
            }
        }

        // Galería de Identidad Corporativa (3 verified photos from HTML)
        item {
            LexiaPhotoGallerySection()
        }

        if (appGlobalConfig.maintenanceNotice.isNotBlank()) {
            item {
                LexiaCalloutBanner(text = appGlobalConfig.maintenanceNotice)
            }
        }

        // BACN Favorites Section
        item {
            LexiaSectionHeader(
                title = "Leyes Favoritas de la BACN",
                actionLabel = "Explorar BACN",
                onAction = { onOpenLawsTab(1) }
            )
        }

        when (bacnFavoritesState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                }
            }
            is UiState.Error -> {
                item { ErrorNoticeCard(message = bacnFavoritesState.message) }
            }
            is UiState.Success -> {
                val favs = bacnFavoritesState.data
                if (favs.isEmpty()) {
                    item {
                        EmptySectionCard(
                            title = "Aún no tienes leyes BACN guardadas",
                            subtitle = "En Leyes -> Portales BACN o desde el navegador integrado toca la estrella para guardar tus leyes de consulta frecuente."
                        )
                    }
                } else {
                    items(favs, key = { "fav_${it.id}" }) { fav ->
                        LexiaSurfaceCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bacn_favorite_card_${fav.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = colors.gold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = fav.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = colors.heading,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${fav.lawCodeOrArticle.ifBlank { fav.category }} • ${fav.url}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.muted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { onRemoveFavorite(fav.id) },
                                        modifier = Modifier
                                            .size(44.dp)
                                            .testTag("remove_fav_${fav.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Quitar favorito",
                                            tint = colors.tagRedInk
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onOpenUrl(fav.url, fav.title) },
                                        border = BorderStroke(1.dp, colors.line),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = colors.softSurface,
                                            contentColor = colors.softBtnInk
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Abrir ley", fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = {
                                            onRunPromptTemplate(
                                                "Resume los alcances y artículos clave de '${fav.title}' (${fav.lawCodeOrArticle}).",
                                                "BACN"
                                            )
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Resumen IA", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Official Admin Notices
        when (officialNoticesState) {
            is UiState.Success -> {
                val publishedNotices = officialNoticesState.data.filter { it.published }
                if (publishedNotices.isNotEmpty() || isAdmin) {
                    item {
                        LexiaSectionHeader(
                            title = "Comunicados oficiales",
                            actionLabel = if (isAdmin) "Gestionar" else null,
                            onAction = if (isAdmin) { { onNavigateTab(AppTab.ADMIN) } } else null
                        )
                    }
                }
                if (publishedNotices.isEmpty() && isAdmin) {
                    item {
                        EmptySectionCard(
                            title = "Sin comunicados publicados",
                            subtitle = "Como administrador, puedes publicar avisos legales o enlaces a nuevas leyes desde el Panel Admin."
                        )
                    }
                } else if (publishedNotices.isNotEmpty()) {
                    items(publishedNotices, key = { "home_notice_${it.id}" }) { notice ->
                        LexiaSurfaceCard(
                            borderColor = colors.gold.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("official_notice_card_${notice.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Campaign,
                                        contentDescription = null,
                                        tint = colors.gold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    LexiaTagPill(
                                        text = notice.sourceLabel,
                                        tone = LexiaTagTone.GOLD
                                    )
                                }
                                Text(
                                    text = notice.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.heading
                                )
                                Text(
                                    text = notice.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.muted
                                )
                                val url = notice.targetUrl?.trim()
                                if (!url.isNullOrBlank()) {
                                    TextButton(
                                        onClick = { onOpenUrl(url, notice.title) },
                                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.OpenInBrowser,
                                            contentDescription = null,
                                            tint = colors.eyebrowGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Abrir enlace oficial", color = colors.eyebrowGold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            is UiState.Error -> {
                item { ErrorNoticeCard(message = officialNoticesState.message) }
            }
            is UiState.Loading -> Unit
        }

        // Recent Conversations
        item {
            LexiaSectionHeader(
                title = "Consultas recientes",
                actionLabel = "Abrir chat",
                onAction = { onNavigateTab(AppTab.CHAT) }
            )
        }

        when (conversationsState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }
            }
            is UiState.Error -> {
                item { ErrorNoticeCard(message = conversationsState.message) }
            }
            is UiState.Success -> {
                val recent = conversationsState.data.take(3)
                if (recent.isEmpty()) {
                    item {
                        EmptySectionCard(
                            title = "Sin consultas guardadas aún",
                            subtitle = "Inicia una conversación con LexIA Paraguay para sincronizar tu historial."
                        )
                    }
                } else {
                    items(recent, key = { "conv_${it.id}" }) { conv ->
                        LexiaSurfaceCard(
                            onClick = { onOpenConversation(conv.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("recent_conv_${conv.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.metricIconBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ChatBubbleOutline,
                                        contentDescription = null,
                                        tint = colors.metricIconInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = conv.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.heading,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (conv.lastMessagePreview.isNotBlank()) {
                                        Text(
                                            text = conv.lastMessagePreview,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.muted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Abrir conversación",
                                    tint = colors.muted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Legal Notes
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Notas jurídicas guardadas",
                    fontFamily = PlayfairDisplayFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 19.sp,
                    color = colors.heading
                )
                OutlinedButton(
                    onClick = { showNewNoteDialog = true },
                    border = BorderStroke(1.dp, colors.line),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.card,
                        contentColor = colors.ink
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("add_manual_note_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Nueva nota")
                }
            }
        }

        when (notesState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(26.dp))
                    }
                }
            }
            is UiState.Error -> {
                item { ErrorNoticeCard(message = notesState.message) }
            }
            is UiState.Success -> {
                if (notesState.data.isEmpty()) {
                    item {
                        EmptySectionCard(
                            title = "Aún no tienes notas jurídicas",
                            subtitle = "Desde el Chat Legal toca \"Guardar nota\" en cualquier respuesta de IA o crea una nota propia."
                        )
                    }
                } else {
                    items(notesState.data, key = { "note_${it.id}" }) { note ->
                        LexiaSurfaceCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("legal_note_card_${note.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.Bookmark,
                                            contentDescription = null,
                                            tint = colors.eyebrowGold,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        LexiaTagPill(
                                            text = note.category,
                                            tone = LexiaTagTone.GOLD
                                        )
                                    }
                                    Row {
                                        IconButton(
                                            onClick = { editingNote = note },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("edit_note_${note.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Edit,
                                                contentDescription = "Editar nota",
                                                tint = colors.ink
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteNote(note.id) },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("delete_note_${note.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Eliminar nota",
                                                tint = colors.tagRedInk
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.heading
                                )
                                Text(
                                    text = note.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.muted,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Official Footer matching HTML .footer
        item {
            Surface(
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.line)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${stringResource(R.string.official_reference)} · Estudio Jurídico Corporativo",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
        }
    }

    if (showNewNoteDialog || editingNote != null) {
        LegalNoteEditorDialog(
            initialNote = editingNote,
            onDismiss = {
                showNewNoteDialog = false
                editingNote = null
            },
            onConfirm = { title, content, category ->
                onSaveNote(editingNote?.id, title, content, category)
                showNewNoteDialog = false
                editingNote = null
            }
        )
    }
}

@Composable
private fun DespachoShortcutCard(
    title: String,
    badge: String,
    icon: ImageVector,
    tone: LexiaTagTone,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LexiaTheme.colors
    val (badgeBg, badgeInk) = when (tone) {
        LexiaTagTone.RED -> colors.tagRedBg to colors.tagRedInk
        LexiaTagTone.GREEN -> colors.tagGreenBg to colors.tagGreenInk
        LexiaTagTone.GOLD -> colors.tagGoldBg to colors.tagGoldInk
        LexiaTagTone.NEUTRAL -> colors.metricIconBg to colors.metricIconInk
    }

    LexiaSurfaceCard(
        onClick = onClick,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeInk,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = colors.heading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = badge,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (tone == LexiaTagTone.NEUTRAL) colors.muted else badgeInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuickPortalCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LexiaTheme.colors
    LexiaSurfaceCard(
        onClick = onClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.metricIconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.metricIconInk,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.heading
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }
    }
}

@Composable
private fun EmptySectionCard(title: String, subtitle: String) {
    val colors = LexiaTheme.colors
    Surface(
        color = colors.card,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, colors.line),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.heading
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }
    }
}

@Composable
internal fun ErrorNoticeCard(message: String) {
    val colors = LexiaTheme.colors
    Surface(
        color = colors.tagRedBg,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, colors.tagRedInk.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = colors.tagRedInk,
            modifier = Modifier.padding(14.dp)
        )
    }
}

@Composable
private fun LegalNoteEditorDialog(
    initialNote: LegalNote?,
    onDismiss: () -> Unit,
    onConfirm: (title: String, content: String, category: String) -> Unit
) {
    val colors = LexiaTheme.colors
    var title by remember { mutableStateOf(initialNote?.title ?: "") }
    var category by remember { mutableStateOf(initialNote?.category ?: "Consulta IA") }
    var content by remember { mutableStateOf(initialNote?.content ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        title = {
            Text(
                text = if (initialNote == null) "Nueva nota jurídica" else "Editar nota jurídica",
                fontFamily = PlayfairDisplayFamily,
                color = colors.heading
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(160) },
                    label = { Text("Título") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_title_input")
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it.take(60) },
                    label = { Text("Materia (ej. Civil, Laboral, BACN)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_category_input")
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Contenido jurídico") },
                    minLines = 4,
                    maxLines = 8,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_content_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, content, category) },
                enabled = title.isNotBlank() && content.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("save_note_dialog_button")
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
