package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LegalConversation
import com.example.data.model.LegalMessage
import com.example.data.model.ParaguayanLegalCatalog
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.WebViewSnapshot
import com.example.ui.components.LexiaCalloutBanner
import com.example.ui.components.LexiaPageVisualBanner
import com.example.ui.components.LexiaSurfaceCard
import com.example.ui.components.LexiaTagPill
import com.example.ui.components.LexiaTagTone
import com.example.ui.theme.LexiaTheme
import com.example.ui.theme.PlayfairDisplayFamily

private val PARAGUAYAN_LEGAL_SPECIALTIES = listOf(
    "General",
    "Constitucional",
    "Civil y Procesal",
    "Laboral",
    "Penal",
    "Niñez",
    "Gestión CSJ"
)

private val FOLLOW_UP_SUGGESTIONS = listOf(
    "Citar artículos" to "¿Qué artículos exactos de las leyes o códigos paraguayos respaldan tu respuesta anterior?",
    "Plazos y trámites" to "Detalla los plazos procesales y el procedimiento práctico ante los juzgados o la CSJ para este caso.",
    "Esquema de escrito" to "Redacta una estructura breve de escrito o solicitud modelo adaptada a la práctica forense en Paraguay."
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatLegalScreen(
    userProfile: UserProfile,
    conversationsState: UiState<List<LegalConversation>>,
    activeConversationId: String?,
    messagesState: UiState<List<LegalMessage>>,
    selectedTopicTag: String,
    streamingReply: String?,
    isSendingMessage: Boolean,
    chatError: String?,
    canRetryLastMessage: Boolean,
    isStructuringNote: Boolean,
    activeWebViewSnapshot: WebViewSnapshot?,
    onSelectTopicTag: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onRetryLastMessage: () -> Unit,
    onStartNewConversation: () -> Unit,
    onSelectConversation: (String) -> Unit,
    onDeleteConversation: (String) -> Unit,
    onSaveMessageAsNote: (content: String, sourceRef: String?) -> Unit,
    onOpenSourceUrl: (String, String) -> Unit,
    onSummarizeWebViewPage: () -> Unit,
    onRestoreMinimizedPortal: () -> Unit,
    onShowFeedback: (String) -> Unit
) {
    val colors = LexiaTheme.colors
    var inputText by remember { mutableStateOf("") }
    var showHistorySheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val clipboardManager = LocalClipboardManager.current

    val messages = (messagesState as? UiState.Success)?.data ?: emptyList()

    val quickQuestions = remember(userProfile) {
        if (userProfile == UserProfile.ABOGADO) {
            listOf(
                "Cómputo de plazo para contestar demanda ordinaria (Art. 145 y 396 CPC)",
                "Indemnización Art. 91 Código del Trabajo",
                "Redactar escrito con excepción de prescripción",
                "Caducidad y perención de instancia Art. 172 CPC",
                "Criterio de la Sala Civil CSJ sobre daño moral"
            )
        } else {
            listOf(
                "¿Cuánto me corresponde si me despidieron sin justa causa?",
                "¿Cómo solicitar la cuota de alimentos para mi hijo?",
                "¿Qué plazos tengo para apelar una sentencia?",
                "¿Cómo calcular el aguinaldo proporcional?",
                "Guía de trámites judiciales para ciudadanos"
            )
        }
    }

    LaunchedEffect(messages.size, streamingReply) {
        val totalItems = messages.size + (if (streamingReply != null) 1 else 0)
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .imePadding()
    ) {
        Surface(
            color = colors.card,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val activeTitle = (conversationsState as? UiState.Success)
                            ?.data
                            ?.firstOrNull { it.id == activeConversationId }
                            ?.title
                            ?: "Nueva consulta jurídica"
                        Text(
                            text = activeTitle,
                            fontFamily = PlayfairDisplayFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp,
                            color = colors.heading,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val turnCount = messages.size
                        val subtitleText = if (turnCount > 0) {
                            "$turnCount mensajes • $selectedTopicTag • ${userProfile.shortLabel}"
                        } else {
                            "Especialidad: $selectedTopicTag • ${userProfile.label}"
                        }
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showHistorySheet = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = "Historial de consultas",
                                tint = colors.ink
                            )
                        }
                        IconButton(
                            onClick = onStartNewConversation,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_new_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddComment,
                                contentDescription = "Nueva consulta",
                                tint = colors.ink
                            )
                        }
                    }
                }

                // Legal Specialty Chips matching HTML .tabs
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(PARAGUAYAN_LEGAL_SPECIALTIES) { specialty ->
                        val selected = specialty == selectedTopicTag
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectTopicTag(specialty) },
                            label = {
                                Text(
                                    text = specialty,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = colors.card,
                                labelColor = colors.tabInactiveInk,
                                selectedContainerColor = colors.tabActiveBg,
                                selectedLabelColor = colors.tabActiveInk
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = colors.line,
                                selectedBorderColor = colors.tabActiveBg
                            ),
                            modifier = Modifier.testTag("chat_specialty_${specialty.lowercase().replace(" ", "_")}")
                        )
                    }
                }

                // Quick Profile Questions Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickQuestions.forEach { question ->
                        FilterChip(
                            selected = false,
                            onClick = { onSendMessage(question) },
                            label = {
                                Text(
                                    text = question,
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = colors.eyebrowGold
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = colors.inputBg,
                                labelColor = colors.ink
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = false,
                                borderColor = colors.line
                            )
                        )
                    }
                }

                // Live WebView Extraction & Auto-Summary Action Strip
                Surface(
                    color = colors.softSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.line),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Summarize,
                            contentDescription = null,
                            tint = colors.eyebrowGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (activeWebViewSnapshot != null) {
                                    "WebView activo: ${activeWebViewSnapshot.title}"
                                } else {
                                    "Extraer texto legal desde WebView"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.heading,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeWebViewSnapshot?.url ?: "Abre BACN o CSJ para resumir automáticamente una ley",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (activeWebViewSnapshot != null) {
                            IconButton(
                                onClick = onRestoreMinimizedPortal,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.OpenInBrowser,
                                    contentDescription = "Volver al WebView",
                                    tint = colors.eyebrowGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Button(
                            onClick = onSummarizeWebViewPage,
                            enabled = !isSendingMessage,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .testTag("chat_summarize_webview_button")
                        ) {
                            Text(
                                text = if (activeWebViewSnapshot != null) "Resumir página" else "Abrir BACN",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = colors.line)
            }
        }

        AnimatedVisibility(visible = isSendingMessage) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.chatboxBg)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = colors.gold
                )
                Text(
                    text = "Consultando normativa paraguaya vigente y jurisprudencia...",
                    fontSize = 11.sp,
                    color = colors.muted,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Chat Surface matching HTML .chatbox
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(colors.chatboxBg)
        ) {
            when (messagesState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorNoticeCard(message = messagesState.message)
                    }
                }
                is UiState.Success -> {
                    if (messages.isEmpty() && streamingReply == null) {
                        EmptyChatWelcome(
                            userProfile = userProfile,
                            selectedSpecialty = selectedTopicTag,
                            savedConversations = (conversationsState as? UiState.Success)?.data.orEmpty().take(3),
                            onResumeConversation = onSelectConversation,
                            onSelectStarter = { starter -> onSendMessage(starter) }
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(messages, key = { "msg_${it.id}" }) { msg ->
                                ChatMessageBubble(
                                    message = msg,
                                    isStructuringNote = isStructuringNote,
                                    onCopy = {
                                        clipboardManager.setText(AnnotatedString(msg.content))
                                        onShowFeedback("Texto copiado al portapapeles.")
                                    },
                                    onSaveAsNote = {
                                        onSaveMessageAsNote(msg.content, msg.portalContextUrl)
                                    },
                                    onOpenContextUrl = { url ->
                                        onOpenSourceUrl(url, "Portal de referencia")
                                    }
                                )
                            }

                            if (streamingReply != null) {
                                item(key = "streaming_bubble") {
                                    StreamingBubble(text = streamingReply)
                                }
                            }

                            if (!isSendingMessage && streamingReply == null && messages.lastOrNull()?.role == "model") {
                                item(key = "followup_suggestions") {
                                    FollowUpSuggestionsRow(
                                        onSelectFollowUp = { followUpPrompt ->
                                            onSendMessage(followUpPrompt)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (chatError != null) {
            Surface(
                color = colors.tagRedBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, colors.tagRedInk.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = chatError,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.tagRedInk,
                        modifier = Modifier.weight(1f)
                    )
                    if (canRetryLastMessage) {
                        TextButton(
                            onClick = onRetryLastMessage,
                            modifier = Modifier.testTag("chat_retry_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                tint = colors.tagRedInk,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reintentar", color = colors.tagRedInk)
                        }
                    }
                }
            }
        }

        // Bottom Composer matching HTML .chatcomposer & .callout
        Surface(
            color = colors.card,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(thickness = 1.dp, color = colors.line)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text(
                                    text = if (userProfile == UserProfile.ABOGADO) {
                                        "Consulta técnica (ej: Art. 396 CPC, prescripción, excepciones)..."
                                    } else {
                                        "Escribe tu consulta legal en lenguaje sencillo..."
                                    },
                                    color = colors.muted,
                                    fontSize = 13.sp
                                )
                            },
                            maxLines = 4,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (inputText.isNotBlank() && !isSendingMessage) {
                                        onSendMessage(inputText)
                                        inputText = ""
                                    }
                                }
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = colors.ink,
                                unfocusedTextColor = colors.ink,
                                focusedContainerColor = colors.inputBg,
                                unfocusedContainerColor = colors.inputBg,
                                focusedBorderColor = colors.gold,
                                unfocusedBorderColor = colors.inputBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_message_input")
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (inputText.isNotBlank() && !isSendingMessage) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                colors.softSurface
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (inputText.isNotBlank() && !isSendingMessage) {
                                        onSendMessage(inputText)
                                        inputText = ""
                                    }
                                },
                                enabled = inputText.isNotBlank() && !isSendingMessage,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("chat_send_button")
                            ) {
                                if (isSendingMessage) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Enviar consulta",
                                        tint = if (inputText.isNotBlank()) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            colors.muted
                                        }
                                    )
                                }
                            }
                        }
                    }
                    LexiaCalloutBanner(text = stringResource(R.string.legal_disclaimer))
                }
            }
        }
    }

    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            containerColor = colors.card
        ) {
            ConversationHistorySheetContent(
                conversationsState = conversationsState,
                activeConversationId = activeConversationId,
                onSelect = { convId ->
                    showHistorySheet = false
                    onSelectConversation(convId)
                },
                onDelete = onDeleteConversation,
                onNewConversation = {
                    showHistorySheet = false
                    onStartNewConversation()
                }
            )
        }
    }
}

@Composable
private fun FollowUpSuggestionsRow(
    onSelectFollowUp: (String) -> Unit
) {
    val colors = LexiaTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Continuar conversación:",
            style = MaterialTheme.typography.labelSmall,
            color = colors.muted
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(FOLLOW_UP_SUGGESTIONS) { (label, prompt) ->
                AssistChip(
                    onClick = { onSelectFollowUp(prompt) },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = colors.tagGoldInk,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = colors.tagGoldBg,
                        labelColor = colors.tagGoldInk
                    ),
                    border = null,
                    modifier = Modifier.testTag("followup_chip_${label.lowercase().replace(" ", "_")}")
                )
            }
        }
    }
}

@Composable
private fun EmptyChatWelcome(
    userProfile: UserProfile,
    selectedSpecialty: String,
    savedConversations: List<LegalConversation>,
    onResumeConversation: (String) -> Unit,
    onSelectStarter: (String) -> Unit
) {
    val colors = LexiaTheme.colors
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LexiaPageVisualBanner(
                imageRes = R.drawable.visual_chat_ley,
                eyebrow = "INTELIGENCIA JURÍDICA",
                headline = "Chat Ley Py",
                subtitle = "Modo activo: ${userProfile.shortLabel} • Enfoque: $selectedSpecialty",
                height = 148.dp
            )
        }
        item {
            Text(
                text = "Asistente conversacional orientado al ordenamiento jurídico paraguayo, Códigos vigentes, BACN y fallos de la CSJ.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }
        if (savedConversations.isNotEmpty()) {
            item {
                Text(
                    text = "Retomar conversaciones anteriores",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.eyebrowGold
                )
            }
            items(savedConversations, key = { "resume_${it.id}" }) { conv ->
                LexiaSurfaceCard(
                    onClick = { onResumeConversation(conv.id) },
                    borderColor = colors.gold.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("resume_conv_${conv.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = colors.eyebrowGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = conv.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.heading,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${conv.topicTag} • ${conv.lastMessagePreview}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.muted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        items(ParaguayanLegalCatalog.promptTemplates) { template ->
            LexiaSurfaceCard(
                onClick = { onSelectStarter(template.prompt) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("chat_starter_${template.topicTag.lowercase()}")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    LexiaTagPill(text = template.topicTag, tone = LexiaTagTone.GOLD)
                    Text(
                        text = template.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.heading
                    )
                    Text(
                        text = template.prompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: LegalMessage,
    isStructuringNote: Boolean,
    onCopy: () -> Unit,
    onSaveAsNote: () -> Unit,
    onOpenContextUrl: (String) -> Unit
) {
    val colors = LexiaTheme.colors
    val isUser = message.role == "user"
    val formattedText = remember(message.content, isUser) {
        if (isUser) AnnotatedString(message.content) else formatLegalMarkdown(message.content)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(colors.avatarBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Gavel,
                    contentDescription = null,
                    tint = colors.avatarInk,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) colors.userBubbleBg else colors.aiBubbleBg
            ),
            border = if (isUser) null else BorderStroke(1.dp, colors.line),
            shape = RoundedCornerShape(
                topStart = 14.dp,
                topEnd = 14.dp,
                bottomStart = if (isUser) 14.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 14.dp
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = if (isUser) 1.dp else 0.dp),
            modifier = Modifier.widthIn(max = 520.dp)
        ) {
            Column(modifier = Modifier.padding(13.dp)) {
                if (!isUser) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = colors.eyebrowGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LexIA Paraguay",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.eyebrowGold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                Text(
                    text = formattedText,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = if (isUser) colors.userBubbleInk else colors.ink
                )

                val ctxUrl = message.portalContextUrl
                if (!ctxUrl.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = if (isUser) {
                            colors.userBubbleInk.copy(alpha = 0.14f)
                        } else {
                            colors.softSurface
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.clickable { onOpenContextUrl(ctxUrl) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Link,
                                contentDescription = null,
                                tint = if (isUser) colors.userBubbleInk else colors.ink,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = ctxUrl,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUser) colors.userBubbleInk else colors.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (!isUser) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onCopy,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.heightIn(min = 40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = null,
                                tint = colors.muted,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copiar", style = MaterialTheme.typography.labelMedium, color = colors.ink)
                        }
                        TextButton(
                            onClick = onSaveAsNote,
                            enabled = !isStructuringNote,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .testTag("save_reply_as_note_${message.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BookmarkAdd,
                                contentDescription = null,
                                tint = colors.eyebrowGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isStructuringNote) "Guardando..." else "Guardar nota",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.eyebrowGold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StreamingBubble(text: String) {
    val colors = LexiaTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(colors.avatarBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Gavel,
                contentDescription = null,
                tint = colors.avatarInk,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = colors.aiBubbleBg),
            border = BorderStroke(1.dp, colors.line),
            shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomEnd = 14.dp, bottomStart = 4.dp),
            modifier = Modifier.widthIn(max = 520.dp)
        ) {
            Column(modifier = Modifier.padding(13.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = colors.gold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Analizando normativa paraguaya...",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.eyebrowGold
                    )
                }
                if (text.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = formatLegalMarkdown(text),
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = colors.ink
                    )
                }
            }
        }
    }
}

@Composable
private fun ConversationHistorySheetContent(
    conversationsState: UiState<List<LegalConversation>>,
    activeConversationId: String?,
    onSelect: (String) -> Unit,
    onDelete: (String) -> Unit,
    onNewConversation: () -> Unit
) {
    val colors = LexiaTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Historial de consultas",
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                color = colors.heading
            )
            TextButton(onClick = onNewConversation) {
                Text("Nueva consulta", color = colors.eyebrowGold)
            }
        }

        when (conversationsState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Error -> {
                ErrorNoticeCard(message = conversationsState.message)
            }
            is UiState.Success -> {
                if (conversationsState.data.isEmpty()) {
                    Text(
                        text = "No hay conversaciones guardadas todavía.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.muted,
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(conversationsState.data, key = { "hist_${it.id}" }) { conv ->
                            val isSelected = conv.id == activeConversationId
                            Surface(
                                color = if (isSelected) colors.softSurface else colors.inputBg,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) colors.gold else colors.line
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelect(conv.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = conv.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.heading,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${conv.topicTag} • ${conv.lastMessagePreview}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.muted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDelete(conv.id) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Eliminar conversación",
                                            tint = colors.tagRedInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun formatLegalMarkdown(raw: String): AnnotatedString {
    return buildAnnotatedString {
        val lines = raw.lines()
        lines.forEachIndexed { lineIdx, originalLine ->
            val trimmed = originalLine.trimStart()
            val normalizedLine = when {
                trimmed.startsWith("### ") -> "**${trimmed.removePrefix("### ")}**"
                trimmed.startsWith("## ") -> "**${trimmed.removePrefix("## ")}**"
                trimmed.startsWith("# ") -> "**${trimmed.removePrefix("# ")}**"
                trimmed.startsWith("* ") -> "• ${trimmed.removePrefix("* ")}"
                trimmed.startsWith("- ") -> "• ${trimmed.removePrefix("- ")}"
                else -> originalLine
            }

            var cursor = 0
            while (cursor < normalizedLine.length) {
                val boldStart = normalizedLine.indexOf("**", cursor)
                if (boldStart == -1) {
                    append(normalizedLine.substring(cursor))
                    break
                }
                val boldEnd = normalizedLine.indexOf("**", boldStart + 2)
                if (boldEnd == -1) {
                    append(normalizedLine.substring(cursor))
                    break
                }
                if (boldStart > cursor) {
                    append(normalizedLine.substring(cursor, boldStart))
                }
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(normalizedLine.substring(boldStart + 2, boldEnd))
                }
                cursor = boldEnd + 2
            }

            if (lineIdx < lines.lastIndex) {
                append('\n')
            }
        }
    }
}
