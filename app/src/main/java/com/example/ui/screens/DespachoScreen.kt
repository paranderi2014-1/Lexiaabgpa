package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CaseRecord
import com.example.data.model.CaseStatus
import com.example.data.model.DeadlineRecord
import com.example.data.model.LegalField
import com.example.data.model.PortalResource
import com.example.data.model.UiState
import com.example.ui.components.LexiaPageVisualBanner
import com.example.ui.components.LexiaSectionHeader
import com.example.ui.components.LexiaSurfaceCard
import com.example.ui.components.LexiaTagPill
import com.example.ui.components.LexiaTagTone
import com.example.ui.theme.LexiaTheme
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.StatusResolved
import com.example.ui.theme.StatusUrgent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DespachoScreen(
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    casesState: UiState<List<CaseRecord>>,
    caseSearchQuery: String,
    caseStatusFilter: CaseStatus?,
    selectedCase: CaseRecord?,
    showNewCaseDialog: Boolean,
    onCaseSearchChanged: (String) -> Unit,
    onCaseStatusFilterSelected: (CaseStatus?) -> Unit,
    onSelectCase: (CaseRecord?) -> Unit,
    onOpenNewCaseDialog: () -> Unit,
    onCloseNewCaseDialog: () -> Unit,
    onCreateCase: (
        caseNumber: String,
        title: String,
        court: String,
        secretary: String,
        judge: String,
        client: String,
        counterparty: String,
        field: LegalField,
        status: CaseStatus,
        notes: String
    ) -> Unit,
    onDeleteCase: (CaseRecord) -> Unit,
    deadlinesState: UiState<List<DeadlineRecord>>,
    showNewDeadlineDialog: Boolean,
    onOpenNewDeadlineDialog: () -> Unit,
    onCloseNewDeadlineDialog: () -> Unit,
    onCreateDeadline: (
        caseTitle: String,
        title: String,
        description: String,
        businessDays: Int,
        isFatal: Boolean
    ) -> Unit,
    onToggleDeadline: (DeadlineRecord) -> Unit,
    onDeleteDeadline: (DeadlineRecord) -> Unit,
    onOpenPortal: (PortalResource) -> Unit,
    isVaultUnlocked: Boolean = true,
    onOpenSecurity: () -> Unit = {},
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
                text = { Text("Expedientes", maxLines = 1, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("despacho_subtab_cases")
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { onSelectSubTab(1) },
                selectedContentColor = colors.heading,
                unselectedContentColor = colors.muted,
                text = { Text("Plazos", maxLines = 1, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("despacho_subtab_deadlines")
            )
            Tab(
                selected = selectedSubTab == 2,
                onClick = { onSelectSubTab(2) },
                selectedContentColor = colors.heading,
                unselectedContentColor = colors.muted,
                text = { Text("Portales CSJ", maxLines = 1, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("despacho_subtab_csj")
            )
        }

        when (selectedSubTab) {
            0 -> {
                when (casesState) {
                    is UiState.Loading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = colors.gold)
                    }
                    is UiState.Error -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorNoticeCard(message = casesState.message)
                    }
                    is UiState.Success -> {
                        CasesBody(
                            cases = casesState.data,
                            searchQuery = caseSearchQuery,
                            statusFilter = caseStatusFilter,
                            selectedCase = selectedCase,
                            showNewCaseDialog = showNewCaseDialog,
                            isVaultUnlocked = isVaultUnlocked,
                            onOpenSecurity = onOpenSecurity,
                            onSearchChanged = onCaseSearchChanged,
                            onStatusFilterSelected = onCaseStatusFilterSelected,
                            onSelectCase = onSelectCase,
                            onOpenNewCaseDialog = onOpenNewCaseDialog,
                            onCloseNewCaseDialog = onCloseNewCaseDialog,
                            onCreateCase = onCreateCase,
                            onDeleteCase = onDeleteCase
                        )
                    }
                }
            }
            1 -> {
                when (deadlinesState) {
                    is UiState.Loading -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = colors.gold)
                    }
                    is UiState.Error -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorNoticeCard(message = deadlinesState.message)
                    }
                    is UiState.Success -> {
                        CalendarBody(
                            deadlines = deadlinesState.data,
                            showNewDeadlineDialog = showNewDeadlineDialog,
                            onOpenNewDeadlineDialog = onOpenNewDeadlineDialog,
                            onCloseNewDeadlineDialog = onCloseNewDeadlineDialog,
                            onCreateDeadline = onCreateDeadline,
                            onToggleDeadline = onToggleDeadline,
                            onDeleteDeadline = onDeleteDeadline
                        )
                    }
                }
            }
            else -> {
                GestionJudicialScreen(onOpenPortal = onOpenPortal)
            }
        }
    }
}

private fun CaseStatus.toLexiaTagTone(): LexiaTagTone = when (this) {
    CaseStatus.EN_TRAMITE -> LexiaTagTone.GOLD
    CaseStatus.AUTOS_PARA_SENTENCIA -> LexiaTagTone.NEUTRAL
    CaseStatus.APELACION -> LexiaTagTone.GOLD
    CaseStatus.PLAZO_URGENTE -> LexiaTagTone.RED
    CaseStatus.CONCLUIDO -> LexiaTagTone.GREEN
}

@Composable
private fun CasesBody(
    cases: List<CaseRecord>,
    searchQuery: String,
    statusFilter: CaseStatus?,
    selectedCase: CaseRecord?,
    showNewCaseDialog: Boolean,
    isVaultUnlocked: Boolean,
    onOpenSecurity: () -> Unit,
    onSearchChanged: (String) -> Unit,
    onStatusFilterSelected: (CaseStatus?) -> Unit,
    onSelectCase: (CaseRecord?) -> Unit,
    onOpenNewCaseDialog: () -> Unit,
    onCloseNewCaseDialog: () -> Unit,
    onCreateCase: (
        caseNumber: String,
        title: String,
        court: String,
        secretary: String,
        judge: String,
        client: String,
        counterparty: String,
        field: LegalField,
        status: CaseStatus,
        notes: String
    ) -> Unit,
    onDeleteCase: (CaseRecord) -> Unit
) {
    val colors = LexiaTheme.colors
    val filteredCases = cases.filter { caseItem ->
        val matchesStatus = statusFilter == null || caseItem.status == statusFilter.name
        val matchesQuery = if (searchQuery.isBlank()) {
            true
        } else {
            caseItem.title.contains(searchQuery, ignoreCase = true) ||
                caseItem.caseNumber.contains(searchQuery, ignoreCase = true) ||
                caseItem.clientName.contains(searchQuery, ignoreCase = true) ||
                caseItem.counterpartyName.contains(searchQuery, ignoreCase = true) ||
                caseItem.court.contains(searchQuery, ignoreCase = true)
        }
        matchesStatus && matchesQuery
    }

    Scaffold(
        containerColor = colors.bg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenNewCaseDialog,
                containerColor = colors.primaryBtnBg,
                contentColor = colors.primaryBtnText,
                modifier = Modifier.testTag("add_case_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo Expediente")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(colors.bg)
        ) {
            Surface(
                color = colors.card,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChanged,
                        placeholder = {
                            Text("Buscar expediente por carátula, parte, N°...", color = colors.muted)
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = colors.eyebrowGold
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { onSearchChanged("") }) {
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
                            .testTag("case_search_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = statusFilter == null,
                            onClick = { onStatusFilterSelected(null) },
                            label = { Text("Todos (${cases.size})", fontWeight = FontWeight.SemiBold) },
                            shape = RoundedCornerShape(8.dp),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = statusFilter == null,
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
                        CaseStatus.entries.forEach { status ->
                            val count = cases.count { it.status == status.name }
                            val isSelected = statusFilter == status
                            val chipBg = Color(status.colorHex)
                            val chipFg = if (status == CaseStatus.EN_TRAMITE) Color(0xFF24221E) else Color.White
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    onStatusFilterSelected(if (isSelected) null else status)
                                },
                                label = { Text("${status.label} ($count)", fontWeight = FontWeight.SemiBold) },
                                shape = RoundedCornerShape(8.dp),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = colors.line,
                                    selectedBorderColor = chipBg
                                ),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = colors.softSurface,
                                    labelColor = colors.tabInactiveInk,
                                    selectedContainerColor = chipBg,
                                    selectedLabelColor = chipFg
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
                        imageRes = R.drawable.visual_expedientes_visor,
                        eyebrow = "GESTIÓN DE CAUSAS",
                        headline = "Expedientes Judiciales",
                        subtitle = "Trazabilidad en juzgados con resguardo SHA-256",
                        height = 134.dp
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${filteredCases.size} causas registradas",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.heading
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = colors.tagGreenInk
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Sello SHA-256 & Cloud Sync",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.tagGreenInk
                            )
                        }
                    }
                }

                items(filteredCases, key = { it.id }) { caseItem ->
                    CaseCard(
                        caseRecord = caseItem,
                        onClick = { onSelectCase(caseItem) }
                    )
                }
                item { Spacer(modifier = Modifier.height(76.dp)) }
            }
        }
    }

    if (selectedCase != null) {
        CaseDetailDialog(
            caseRecord = selectedCase,
            isVaultUnlocked = isVaultUnlocked,
            onOpenSecurity = onOpenSecurity,
            onDismiss = { onSelectCase(null) },
            onDelete = {
                onDeleteCase(selectedCase)
                onSelectCase(null)
            }
        )
    }

    if (showNewCaseDialog) {
        NewCaseDialog(
            onDismiss = onCloseNewCaseDialog,
            onConfirm = onCreateCase
        )
    }
}

@Composable
fun CaseCard(
    caseRecord: CaseRecord,
    onClick: () -> Unit
) {
    val colors = LexiaTheme.colors
    val statusEnum = CaseStatus.fromName(caseRecord.status)

    LexiaSurfaceCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("case_card_${caseRecord.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = caseRecord.caseNumber,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = colors.eyebrowGold
                )
                LexiaTagPill(
                    text = statusEnum.label,
                    tone = statusEnum.toLexiaTagTone()
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = caseRecord.title,
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = colors.heading,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Gavel,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                    tint = colors.muted
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "${caseRecord.court} (${caseRecord.secretary})",
                    fontSize = 11.sp,
                    color = colors.muted
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                    tint = colors.muted
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "${caseRecord.clientName} vs. ${caseRecord.counterpartyName}",
                    fontSize = 11.sp,
                    color = colors.muted,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.softSurface)
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(11.dp),
                        tint = colors.eyebrowGold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "SHA-256: ${caseRecord.encryptionHash.take(12)}...",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = colors.ink
                    )
                }

                Text(
                    text = "${caseRecord.documentsCount} docs",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.muted
                )
            }
        }
    }
}

@Composable
fun CaseDetailDialog(
    caseRecord: CaseRecord,
    isVaultUnlocked: Boolean = true,
    onOpenSecurity: () -> Unit = {},
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LexiaTheme.colors
    val statusEnum = CaseStatus.fromName(caseRecord.status)
    val fieldEnum = LegalField.fromName(caseRecord.legalField)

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
                    Text(
                        text = caseRecord.caseNumber,
                        fontWeight = FontWeight.Bold,
                        color = colors.eyebrowGold,
                        fontSize = 14.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = colors.muted)
                    }
                }
                Text(
                    text = caseRecord.title,
                    fontFamily = PlayfairDisplayFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = colors.heading
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CaseDetailRow("Juzgado", caseRecord.court)
                CaseDetailRow("Secretaría", caseRecord.secretary)
                CaseDetailRow("Juez / Actuario", caseRecord.judge)
                CaseDetailRow("Cliente", caseRecord.clientName)
                CaseDetailRow("Contraparte", caseRecord.counterpartyName)
                CaseDetailRow("Fuero Jurídico", fieldEnum.displayName)
                CaseDetailRow("Estado Procesal", statusEnum.label)

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Notas y Observaciones de Secretaría:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = colors.eyebrowGold
                )
                if (!isVaultUnlocked) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.tagRedBg,
                        border = BorderStroke(1.dp, colors.tagRedInk.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Bóveda judicial bloqueada. Desbloquea con PIN (demo: 1234) para leer notas confidenciales y sellos SHA-256.",
                                fontSize = 12.sp,
                                color = colors.tagRedInk
                            )
                            TextButton(
                                onClick = onOpenSecurity,
                                colors = ButtonDefaults.textButtonColors(contentColor = colors.tagRedInk)
                            ) {
                                Text("Desbloquear bóveda ahora", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.softSurface,
                        border = BorderStroke(1.dp, colors.line),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = caseRecord.notes.ifBlank { "Sin notas registradas." },
                            fontSize = 12.sp,
                            color = colors.ink,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Bóveda Criptográfica (E2EE):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = colors.eyebrowGold
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.calloutBg,
                        border = BorderStroke(1.dp, colors.line),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Algoritmo: AES-256 GCM / SHA-256",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.calloutInk
                            )
                            Text(
                                text = "Hash SHA-256: ${caseRecord.encryptionHash}",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = colors.ink
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryBtnBg,
                    contentColor = colors.primaryBtnText
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Cerrar")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDelete,
                border = BorderStroke(1.dp, colors.tagRedInk.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.tagRedInk),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Eliminar")
            }
        }
    )
}

@Composable
private fun CaseDetailRow(label: String, value: String) {
    val colors = LexiaTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = colors.muted,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.ink
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewCaseDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        caseNumber: String,
        title: String,
        court: String,
        secretary: String,
        judge: String,
        client: String,
        counterparty: String,
        field: LegalField,
        status: CaseStatus,
        notes: String
    ) -> Unit
) {
    val colors = LexiaTheme.colors
    var caseNumber by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var court by remember { mutableStateOf("Juzgado Civil y Comercial del 3er Turno") }
    var secretary by remember { mutableStateOf("Secretaría N° 5") }
    var judge by remember { mutableStateOf("Dr. Alejandro Vera Benítez") }
    var client by remember { mutableStateOf("") }
    var counterparty by remember { mutableStateOf("") }
    var selectedField by remember { mutableStateOf(LegalField.CIVIL_COMERCIAL) }
    var selectedStatus by remember { mutableStateOf(CaseStatus.EN_TRAMITE) }
    var notes by remember { mutableStateOf("") }

    var fieldExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        title = {
            Text(
                text = "Registrar Nuevo Expediente",
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 19.sp,
                color = colors.heading
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = caseNumber,
                    onValueChange = { caseNumber = it },
                    label = { Text("Número y Año (ej: N° 195/2026)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Carátula del Juicio *") },
                    placeholder = { Text("ej: Gómez c/ Empresa S.A. s/ Indemnización") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_case_title_input")
                )
                OutlinedTextField(
                    value = client,
                    onValueChange = { client = it },
                    label = { Text("Nombre del Cliente *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_case_client_input")
                )
                OutlinedTextField(
                    value = counterparty,
                    onValueChange = { counterparty = it },
                    label = { Text("Contraparte / Demandado") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = fieldExpanded,
                    onExpandedChange = { fieldExpanded = !fieldExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedField.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fuero Jurídico") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fieldExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = fieldExpanded,
                        onDismissRequest = { fieldExpanded = false }
                    ) {
                        LegalField.entries.forEach { field ->
                            DropdownMenuItem(
                                text = { Text(field.displayName) },
                                onClick = {
                                    selectedField = field
                                    fieldExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = statusExpanded,
                    onExpandedChange = { statusExpanded = !statusExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedStatus.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Estado Procesal") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = { statusExpanded = false }
                    ) {
                        CaseStatus.entries.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st.label) },
                                onClick = {
                                    selectedStatus = st
                                    statusExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = court,
                    onValueChange = { court = it },
                    label = { Text("Juzgado / Circunscripción") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = secretary,
                    onValueChange = { secretary = it },
                    label = { Text("Secretaría") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = judge,
                    onValueChange = { judge = it },
                    label = { Text("Juez / Actuario") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas de Estado y Plazos") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && client.isNotBlank()) {
                        onConfirm(
                            caseNumber,
                            title,
                            court,
                            secretary,
                            judge,
                            client,
                            counterparty,
                            selectedField,
                            selectedStatus,
                            notes
                        )
                    }
                },
                enabled = title.isNotBlank() && client.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryBtnBg,
                    contentColor = colors.primaryBtnText
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("save_new_case_button")
            ) {
                Text("Guardar Expediente")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = colors.muted)
            }
        }
    )
}

@Composable
private fun CalendarBody(
    deadlines: List<DeadlineRecord>,
    showNewDeadlineDialog: Boolean,
    onOpenNewDeadlineDialog: () -> Unit,
    onCloseNewDeadlineDialog: () -> Unit,
    onCreateDeadline: (
        caseTitle: String,
        title: String,
        description: String,
        businessDays: Int,
        isFatal: Boolean
    ) -> Unit,
    onToggleDeadline: (DeadlineRecord) -> Unit,
    onDeleteDeadline: (DeadlineRecord) -> Unit
) {
    val colors = LexiaTheme.colors
    val pendingDeadlines = deadlines.filter { !it.completed }
    val completedDeadlines = deadlines.filter { it.completed }
    val urgentDeadlines = pendingDeadlines.filter { it.businessDaysRemaining <= 3 }

    Scaffold(
        containerColor = colors.bg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenNewDeadlineDialog,
                containerColor = colors.primaryBtnBg,
                contentColor = colors.primaryBtnText,
                modifier = Modifier.testTag("add_deadline_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agendar Plazo")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(colors.bg)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                LexiaPageVisualBanner(
                    imageRes = R.drawable.visual_plazos_procesales,
                    eyebrow = "ART. 145 DEL C.P.C. PARAGUAYO",
                    headline = "Agenda de Plazos Procesales",
                    subtitle = "Cómputo en días hábiles judiciales (excluye fines de semana)",
                    height = 140.dp
                )
            }

            item {
                LexiaSurfaceCard(modifier = Modifier.fillMaxWidth()) {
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
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = colors.eyebrowGold,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Cómputo en Días Hábiles Judiciales conforme al Art. 145 del C.P.C. Paraguayo (excluye sábados, domingos, feriados y asuetos de la CSJ).",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            if (urgentDeadlines.isNotEmpty()) {
                item {
                    Surface(
                        color = colors.tagRedBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colors.tagRedInk.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = colors.tagRedInk,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "¡Alerta de Términos Críticos!",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = colors.tagRedInk
                                )
                                Text(
                                    text = "Tiene ${urgentDeadlines.size} plazo(s) fatales que vencen en 3 días hábiles o menos.",
                                    fontSize = 11.sp,
                                    color = colors.ink
                                )
                            }
                        }
                    }
                }
            }

            item {
                LexiaSectionHeader(
                    title = "Plazos Activos (${pendingDeadlines.size})",
                    subtitleRight = "${urgentDeadlines.size} urgentes"
                )
            }

            items(pendingDeadlines, key = { it.id }) { deadline ->
                DeadlineCard(
                    deadline = deadline,
                    onToggle = { onToggleDeadline(deadline) },
                    onDelete = { onDeleteDeadline(deadline) }
                )
            }

            if (completedDeadlines.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    LexiaSectionHeader(title = "Plazos Cumplidos (${completedDeadlines.size})")
                }

                items(completedDeadlines, key = { it.id }) { deadline ->
                    DeadlineCard(
                        deadline = deadline,
                        onToggle = { onToggleDeadline(deadline) },
                        onDelete = { onDeleteDeadline(deadline) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(76.dp)) }
        }
    }

    if (showNewDeadlineDialog) {
        NewDeadlineDialog(
            onDismiss = onCloseNewDeadlineDialog,
            onConfirm = onCreateDeadline
        )
    }
}

@Composable
fun DeadlineCard(
    deadline: DeadlineRecord,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LexiaTheme.colors
    val isUrgent = !deadline.completed && deadline.businessDaysRemaining <= 3
    val dateStr = remember(deadline.dueDateMillis) {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(deadline.dueDateMillis))
    }

    LexiaSurfaceCard(
        containerColor = when {
            deadline.completed -> colors.card.copy(alpha = 0.65f)
            isUrgent -> colors.tagRedBg
            else -> colors.card
        },
        borderColor = when {
            isUrgent -> colors.tagRedInk.copy(alpha = 0.45f)
            else -> colors.line
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("deadline_card_${deadline.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggle) {
                Icon(
                    imageVector = if (deadline.completed) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Default.RadioButtonUnchecked
                    },
                    contentDescription = "Marcar Cumplido",
                    tint = when {
                        deadline.completed -> StatusResolved
                        isUrgent -> colors.tagRedInk
                        else -> colors.eyebrowGold
                    }
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = deadline.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (deadline.completed) colors.muted else colors.heading,
                        modifier = Modifier.weight(1f)
                    )

                    if (!deadline.completed) {
                        Spacer(modifier = Modifier.width(6.dp))
                        LexiaTagPill(
                            text = "${deadline.businessDaysRemaining} días hábiles",
                            tone = if (isUrgent) LexiaTagTone.RED else LexiaTagTone.GOLD
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Causa: ${deadline.caseTitle}",
                    fontSize = 11.sp,
                    color = if (isUrgent) colors.tagRedInk else colors.eyebrowGold,
                    fontWeight = FontWeight.SemiBold
                )

                if (deadline.description.isNotBlank()) {
                    Text(
                        text = deadline.description,
                        fontSize = 11.sp,
                        color = colors.muted,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Row(
                    modifier = Modifier.padding(top = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Alarm,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = if (isUrgent) colors.tagRedInk else colors.muted
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Vence: $dateStr • ${if (deadline.fatal) "Plazo Perentorio (Fatal)" else "Plazo Ordinario"}",
                        fontSize = 10.sp,
                        color = if (isUrgent) colors.tagRedInk else colors.muted,
                        fontWeight = if (isUrgent) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar plazo",
                    tint = colors.muted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun NewDeadlineDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        caseTitle: String,
        title: String,
        description: String,
        businessDays: Int,
        isFatal: Boolean
    ) -> Unit
) {
    val colors = LexiaTheme.colors
    var caseTitle by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var businessDaysText by remember { mutableStateOf("5") }
    var isFatal by remember { mutableStateOf(true) }

    val parsedDays = businessDaysText.toIntOrNull()
    val isDaysValid = parsedDays != null && parsedDays in 1..3650

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        title = {
            Text(
                text = "Agendar Plazo Judicial (C.P.C.)",
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                color = colors.heading
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Actuación / Plazo *") },
                    placeholder = { Text("ej: Contestar traslado de demanda") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_deadline_title_input")
                )

                OutlinedTextField(
                    value = caseTitle,
                    onValueChange = { caseTitle = it },
                    label = { Text("Carátula o N° de Causa") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = businessDaysText,
                    onValueChange = { raw -> businessDaysText = raw.filter { it.isDigit() }.take(4) },
                    label = { Text("Días Hábiles Judiciales *") },
                    isError = !isDaysValid && businessDaysText.isNotEmpty(),
                    supportingText = if (!isDaysValid) {
                        { Text("Ingresa un número entero entre 1 y 3650 días.") }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Fundamento o Instrucciones") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Plazo Fatal / Perentorio",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = colors.heading
                        )
                        Text(
                            "Caduca de pleno derecho (Art. 145 CPC)",
                            fontSize = 10.sp,
                            color = colors.muted
                        )
                    }
                    Switch(checked = isFatal, onCheckedChange = { isFatal = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val days = (parsedDays ?: 5).coerceIn(1, 3650)
                    if (title.isNotBlank()) {
                        onConfirm(caseTitle, title, description, days, isFatal)
                    }
                },
                enabled = title.isNotBlank() && isDaysValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryBtnBg,
                    contentColor = colors.primaryBtnText
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("save_new_deadline_button")
            ) {
                Text("Agendar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = colors.muted)
            }
        }
    )
}
