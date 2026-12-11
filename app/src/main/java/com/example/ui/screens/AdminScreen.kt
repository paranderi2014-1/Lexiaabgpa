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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AdminConfig
import com.example.data.model.AppGlobalConfig
import com.example.data.model.AppRole
import com.example.data.model.CaseRecord
import com.example.data.model.DeadlineRecord
import com.example.data.model.OfficialNotice
import com.example.data.model.UiState
import com.example.data.model.UserAccountProfile
import com.example.ui.components.LexiaSectionHeader
import com.example.ui.components.LexiaSurfaceCard
import com.example.ui.components.LexiaTagPill
import com.example.ui.components.LexiaTagTone
import com.example.ui.theme.LexiaEyebrowStyle
import com.example.ui.theme.LexiaMetricNumberStyle
import com.example.ui.theme.LexiaTheme
import com.example.ui.theme.PlayfairDisplayFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    noticesState: UiState<List<OfficialNotice>>,
    userAccountsState: UiState<List<UserAccountProfile>>,
    appGlobalConfig: AppGlobalConfig,
    casesState: UiState<List<CaseRecord>>,
    deadlinesState: UiState<List<DeadlineRecord>>,
    conversationsCount: Int,
    notesCount: Int,
    onSaveNotice: (
        noticeId: String?,
        title: String,
        body: String,
        sourceLabel: String,
        targetUrl: String?,
        published: Boolean
    ) -> Unit,
    onDeleteNotice: (String) -> Unit,
    onUpdateUserAccountRole: (account: UserAccountProfile, role: AppRole, active: Boolean) -> Unit,
    onSaveAppGlobalConfig: (
        welcomeHeadline: String,
        bacnBaseUrl: String,
        supportEmail: String,
        maintenanceNotice: String
    ) -> Unit,
    onOpenDespachoCases: () -> Unit
) {
    val colors = LexiaTheme.colors
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    var editingNotice by remember { mutableStateOf<OfficialNotice?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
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
                onClick = { selectedSubTab = 0 },
                selectedContentColor = colors.heading,
                unselectedContentColor = colors.muted,
                text = { Text("Contenido", maxLines = 1, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("admin_subtab_content")
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                selectedContentColor = colors.heading,
                unselectedContentColor = colors.muted,
                text = { Text("Usuarios", maxLines = 1, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("admin_subtab_users")
            )
            Tab(
                selected = selectedSubTab == 2,
                onClick = { selectedSubTab = 2 },
                selectedContentColor = colors.heading,
                unselectedContentColor = colors.muted,
                text = { Text("Casos y Config", maxLines = 1, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("admin_subtab_config")
            )
        }

        when (selectedSubTab) {
            0 -> AdminContentSubTab(
                noticesState = noticesState,
                conversationsCount = conversationsCount,
                notesCount = notesCount,
                onNewNotice = { showCreateDialog = true },
                onEditNotice = { editingNotice = it },
                onDeleteNotice = onDeleteNotice
            )
            1 -> AdminUsersSubTab(
                userAccountsState = userAccountsState,
                onUpdateUserAccountRole = onUpdateUserAccountRole
            )
            else -> AdminCasesAndConfigSubTab(
                appGlobalConfig = appGlobalConfig,
                casesState = casesState,
                deadlinesState = deadlinesState,
                onSaveAppGlobalConfig = onSaveAppGlobalConfig,
                onOpenDespachoCases = onOpenDespachoCases
            )
        }
    }

    if (showCreateDialog || editingNotice != null) {
        NoticeEditorDialog(
            initialNotice = editingNotice,
            onDismiss = {
                showCreateDialog = false
                editingNotice = null
            },
            onConfirm = { title, body, sourceLabel, targetUrl, published ->
                onSaveNotice(editingNotice?.id, title, body, sourceLabel, targetUrl, published)
                showCreateDialog = false
                editingNotice = null
            }
        )
    }
}

@Composable
private fun AdminContentSubTab(
    noticesState: UiState<List<OfficialNotice>>,
    conversationsCount: Int,
    notesCount: Int,
    onNewNotice: () -> Unit,
    onEditNotice: (OfficialNotice) -> Unit,
    onDeleteNotice: (String) -> Unit
) {
    val colors = LexiaTheme.colors
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LexiaSurfaceCard(
                containerColor = colors.softSurface,
                borderColor = colors.gold.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(colors.tagGoldBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = "Administrador",
                            tint = colors.eyebrowGold,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = colors.eyebrowGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ADMINISTRADOR PRINCIPAL",
                                style = LexiaEyebrowStyle,
                                color = colors.eyebrowGold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = AdminConfig.ADMIN_NAME,
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = colors.heading
                        )
                        Text(
                            text = AdminConfig.ADMIN_EMAIL,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted
                        )
                    }
                }
            }
        }

        item {
            val noticesCount = (noticesState as? UiState.Success)?.data?.size ?: 0
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    label = "Avisos",
                    value = noticesCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    label = "Consultas",
                    value = conversationsCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                AdminMetricCard(
                    label = "Notas",
                    value = notesCount.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Comunicados y Avisos Oficiales",
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = colors.heading
                    )
                    Text(
                        text = "Crea y modifica contenido visible en el Inicio de los usuarios.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onNewNotice,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryBtnBg,
                        contentColor = colors.primaryBtnText
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_new_notice_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Publicar", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        when (noticesState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = colors.gold)
                    }
                }
            }
            is UiState.Error -> {
                item { ErrorNoticeCard(message = noticesState.message) }
            }
            is UiState.Success -> {
                if (noticesState.data.isEmpty()) {
                    item {
                        LexiaSurfaceCard(
                            containerColor = colors.softSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Aún no hay comunicados publicados",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.heading
                                )
                                Text(
                                    text = "Toca \"Publicar\" para difundir acordadas de la CSJ, leyes nuevas del BACN o novedades institucionales.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.muted
                                )
                            }
                        }
                    }
                } else {
                    items(noticesState.data, key = { "admin_notice_${it.id}" }) { notice ->
                        LexiaSurfaceCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_notice_card_${notice.id}")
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
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Filled.Campaign,
                                                contentDescription = null,
                                                tint = colors.eyebrowGold,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            LexiaTagPill(
                                                text = notice.sourceLabel,
                                                tone = LexiaTagTone.GOLD
                                            )
                                        }
                                        LexiaTagPill(
                                            text = if (notice.published) "Publicado" else "Borrador",
                                            tone = if (notice.published) LexiaTagTone.GREEN else LexiaTagTone.NEUTRAL
                                        )
                                    }

                                    Row {
                                        IconButton(
                                            onClick = { onEditNotice(notice) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Edit,
                                                contentDescription = "Editar aviso",
                                                tint = colors.eyebrowGold
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteNotice(notice.id) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Eliminar aviso",
                                                tint = colors.tagRedInk
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = notice.title,
                                    fontFamily = PlayfairDisplayFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    color = colors.heading
                                )
                                Text(
                                    text = notice.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.muted,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersSubTab(
    userAccountsState: UiState<List<UserAccountProfile>>,
    onUpdateUserAccountRole: (account: UserAccountProfile, role: AppRole, active: Boolean) -> Unit
) {
    val colors = LexiaTheme.colors
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LexiaSectionHeader(title = "Gestión de Usuarios y Roles")
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Administra las cuentas registradas, asigna roles (Administrador, Abogado, Ciudadano) o habilita accesos.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }

        when (userAccountsState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = colors.gold)
                    }
                }
            }
            is UiState.Error -> {
                item { ErrorNoticeCard(message = userAccountsState.message) }
            }
            is UiState.Success -> {
                val accounts = userAccountsState.data
                if (accounts.isEmpty()) {
                    item {
                        LexiaSurfaceCard(
                            containerColor = colors.softSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Los usuarios autenticados con Google aparecerán aquí automáticamente.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.muted,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(accounts, key = { it.userId.ifBlank { it.id } }) { account ->
                        val currentRole = AppRole.fromRaw(account.role)
                        val isPrimaryAdmin = account.email.equals(AdminConfig.ADMIN_EMAIL, ignoreCase = true)
                        LexiaSurfaceCard(modifier = Modifier.fillMaxWidth()) {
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
                                            imageVector = Icons.Filled.Person,
                                            contentDescription = null,
                                            tint = colors.eyebrowGold
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = account.displayName.ifBlank { "Usuario" },
                                                style = MaterialTheme.typography.titleSmall,
                                                color = colors.heading,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = account.email,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.muted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = account.active,
                                        enabled = !isPrimaryAdmin,
                                        onCheckedChange = { checked ->
                                            onUpdateUserAccountRole(account, currentRole, checked)
                                        }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    AppRole.entries.forEach { roleOption ->
                                        val isSelected = currentRole == roleOption
                                        FilterChip(
                                            selected = isSelected,
                                            enabled = !isPrimaryAdmin,
                                            onClick = {
                                                onUpdateUserAccountRole(account, roleOption, account.active)
                                            },
                                            label = {
                                                Text(
                                                    text = when (roleOption) {
                                                        AppRole.ADMIN -> "Admin"
                                                        AppRole.ABOGADO -> "Abogado"
                                                        AppRole.CIUDADANO -> "Ciudadano"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            border = FilterChipDefaults.filterChipBorder(
                                                enabled = !isPrimaryAdmin,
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
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCasesAndConfigSubTab(
    appGlobalConfig: AppGlobalConfig,
    casesState: UiState<List<CaseRecord>>,
    deadlinesState: UiState<List<DeadlineRecord>>,
    onSaveAppGlobalConfig: (
        welcomeHeadline: String,
        bacnBaseUrl: String,
        supportEmail: String,
        maintenanceNotice: String
    ) -> Unit,
    onOpenDespachoCases: () -> Unit
) {
    val colors = LexiaTheme.colors
    var headline by remember { mutableStateOf(appGlobalConfig.welcomeHeadline) }
    var bacnUrl by remember { mutableStateOf(appGlobalConfig.bacnBaseUrl) }
    var supportEmail by remember { mutableStateOf(appGlobalConfig.supportEmail) }
    var maintenanceNotice by remember { mutableStateOf(appGlobalConfig.maintenanceNotice) }

    LaunchedEffect(appGlobalConfig) {
        headline = appGlobalConfig.welcomeHeadline
        bacnUrl = appGlobalConfig.bacnBaseUrl
        supportEmail = appGlobalConfig.supportEmail
        maintenanceNotice = appGlobalConfig.maintenanceNotice
    }

    val cases = (casesState as? UiState.Success)?.data.orEmpty()
    val deadlines = (deadlinesState as? UiState.Success)?.data.orEmpty()
    val urgentCount = deadlines.count { !it.completed && it.businessDaysRemaining <= 3 }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LexiaSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Folder, contentDescription = null, tint = colors.eyebrowGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Supervisión de Casos y Plazos",
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp,
                            color = colors.heading
                        )
                    }
                    Text(
                        text = "${cases.size} expedientes activos • ${deadlines.size} plazos agendados ($urgentCount urgentes <= 3 días).",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                    OutlinedButton(
                        onClick = onOpenDespachoCases,
                        border = BorderStroke(1.dp, colors.line),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.ink),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Ir a gestionar expedientes y plazos")
                    }
                }
            }
        }

        item {
            LexiaSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = colors.eyebrowGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Configuración Global de la App",
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp,
                            color = colors.heading
                        )
                    }
                    OutlinedTextField(
                        value = headline,
                        onValueChange = { headline = it.take(240) },
                        label = { Text("Título institucional de bienvenida") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_config_headline")
                    )
                    OutlinedTextField(
                        value = bacnUrl,
                        onValueChange = { bacnUrl = it.take(500) },
                        label = { Text("URL base oficial BACN") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = supportEmail,
                        onValueChange = { supportEmail = it.take(160) },
                        label = { Text("Correo de soporte") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = maintenanceNotice,
                        onValueChange = { maintenanceNotice = it.take(500) },
                        label = { Text("Banner informativo global (opcional)") },
                        placeholder = { Text("Ej: Actualización de tasas judiciales CSJ 2026") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSaveAppGlobalConfig(headline, bacnUrl, supportEmail, maintenanceNotice)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryBtnBg,
                            contentColor = colors.primaryBtnText
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("admin_save_config_button")
                    ) {
                        Text("Guardar configuración", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = LexiaTheme.colors
    LexiaSurfaceCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = LexiaMetricNumberStyle,
                color = colors.heading
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.muted
            )
        }
    }
}

@Composable
private fun NoticeEditorDialog(
    initialNotice: OfficialNotice?,
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        body: String,
        sourceLabel: String,
        targetUrl: String?,
        published: Boolean
    ) -> Unit
) {
    val colors = LexiaTheme.colors
    var title by remember { mutableStateOf(initialNotice?.title ?: "") }
    var sourceLabel by remember { mutableStateOf(initialNotice?.sourceLabel ?: "CSJ / BACN") }
    var targetUrl by remember { mutableStateOf(initialNotice?.targetUrl ?: "") }
    var body by remember { mutableStateOf(initialNotice?.body ?: "") }
    var published by remember { mutableStateOf(initialNotice?.published ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        title = {
            Text(
                text = if (initialNotice == null) "Publicar aviso oficial" else "Editar aviso oficial",
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.SemiBold,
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
                    label = { Text("Título del aviso") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notice_title_input")
                )
                OutlinedTextField(
                    value = sourceLabel,
                    onValueChange = { sourceLabel = it.take(80) },
                    label = { Text("Fuente (ej. CSJ, BACN)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetUrl,
                    onValueChange = { targetUrl = it.take(500) },
                    label = { Text("Enlace oficial opcional (https://...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it.take(2000) },
                    label = { Text("Detalle del comunicado") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notice_body_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Visible para todos los usuarios",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.ink
                    )
                    Switch(
                        checked = published,
                        onCheckedChange = { published = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        title,
                        body,
                        sourceLabel,
                        targetUrl.trim().ifBlank { null },
                        published
                    )
                },
                enabled = title.isNotBlank() && body.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryBtnBg,
                    contentColor = colors.primaryBtnText
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("admin_notice_save_button")
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = colors.muted)
            }
        }
    )
}
