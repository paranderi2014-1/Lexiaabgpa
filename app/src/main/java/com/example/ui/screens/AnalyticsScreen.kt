package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CaseRecord
import com.example.data.model.CaseStatus
import com.example.data.model.DeadlineRecord
import com.example.data.model.LegalField
import com.example.data.model.UiState
import com.example.ui.components.LexiaEyebrowHeader
import com.example.ui.components.LexiaMetricTile
import com.example.ui.components.LexiaPageVisualBanner
import com.example.ui.components.LexiaSilverGradientButton
import com.example.ui.components.LexiaSurfaceCard
import com.example.ui.theme.LexiaTheme
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.StatusResolved
import com.example.ui.theme.StatusUrgent

@Composable
fun AnalyticsScreen(
    casesState: UiState<List<CaseRecord>>,
    deadlinesState: UiState<List<DeadlineRecord>>,
    auditLogs: List<String>,
    onExportExcel: (Context) -> Unit,
    onExportPdf: (Context) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LexiaTheme.colors
    val context = LocalContext.current

    if (casesState is UiState.Loading || deadlinesState is UiState.Loading) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.bg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = colors.gold)
        }
        return
    }

    if (casesState is UiState.Error) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.bg)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            ErrorNoticeCard(message = casesState.message)
        }
        return
    }

    val cases = (casesState as? UiState.Success)?.data ?: emptyList()
    val deadlines = (deadlinesState as? UiState.Success)?.data ?: emptyList()

    val totalCases = cases.size
    val pendingDeadlines = deadlines.filter { !it.completed }
    val fatalDeadlines = pendingDeadlines.filter { it.fatal && it.businessDaysRemaining <= 3 }
    val completedDeadlines = deadlines.filter { it.completed }
    val complianceRate = if (deadlines.isNotEmpty()) {
        (completedDeadlines.size * 100) / deadlines.size
    } else {
        100
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LexiaPageVisualBanner(
            imageRes = R.drawable.visual_reportes_empresas,
            eyebrow = "DIRECCIÓN DE ESTUDIO JURÍDICO",
            headline = "Analítica y Reportes",
            subtitle = "Métricas de causas, control de términos procesales y auditoría",
            height = 148.dp
        )

        LexiaEyebrowHeader(
            eyebrow = "INDICADORES EN TIEMPO REAL",
            title = "Estado del Despacho"
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= 560.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LexiaMetricTile(
                        title = "Causas Activas",
                        value = "$totalCases",
                        subtitle = "En juzgados PY",
                        icon = Icons.Default.Folder,
                        modifier = Modifier.weight(1f)
                    )
                    LexiaMetricTile(
                        title = "Términos Fatales",
                        value = "${fatalDeadlines.size}",
                        subtitle = "Próximos <= 3 días",
                        icon = Icons.Default.Warning,
                        iconTint = if (fatalDeadlines.isNotEmpty()) colors.tagRedInk else StatusResolved,
                        iconContainerColor = if (fatalDeadlines.isNotEmpty()) colors.tagRedBg else colors.tagGreenBg,
                        valueColor = if (fatalDeadlines.isNotEmpty()) colors.tagRedInk else colors.heading,
                        modifier = Modifier.weight(1f)
                    )
                    LexiaMetricTile(
                        title = "Cumplimiento",
                        value = "$complianceRate%",
                        subtitle = "Términos atendidos",
                        icon = Icons.Default.Gavel,
                        iconTint = colors.tagGreenInk,
                        iconContainerColor = colors.tagGreenBg,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LexiaMetricTile(
                            title = "Causas Activas",
                            value = "$totalCases",
                            subtitle = "En juzgados PY",
                            icon = Icons.Default.Folder,
                            modifier = Modifier.weight(1f)
                        )
                        LexiaMetricTile(
                            title = "Términos Fatales",
                            value = "${fatalDeadlines.size}",
                            subtitle = "Próximos <= 3 días",
                            icon = Icons.Default.Warning,
                            iconTint = if (fatalDeadlines.isNotEmpty()) colors.tagRedInk else StatusResolved,
                            iconContainerColor = if (fatalDeadlines.isNotEmpty()) colors.tagRedBg else colors.tagGreenBg,
                            valueColor = if (fatalDeadlines.isNotEmpty()) colors.tagRedInk else colors.heading,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    LexiaMetricTile(
                        title = "Cumplimiento Procesal",
                        value = "$complianceRate%",
                        subtitle = "Términos atendidos sobre ${deadlines.size} registrados",
                        icon = Icons.Default.Gavel,
                        iconTint = colors.tagGreenInk,
                        iconContainerColor = colors.tagGreenBg,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        LexiaSurfaceCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Generación y Exportación de Informes",
                    fontFamily = PlayfairDisplayFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = colors.heading
                )
                Text(
                    text = "Exporte el consolidado procesal con carátulas, juzgados, secretarías y términos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                    modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onExportExcel(context) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryBtnBg,
                            contentColor = colors.primaryBtnText
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 46.dp)
                            .testTag("export_excel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.TableChart,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Excel (CSV)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    LexiaSilverGradientButton(
                        text = "Informe PDF",
                        icon = Icons.Default.PictureAsPdf,
                        onClick = { onExportPdf(context) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_pdf_button")
                    )
                }
            }
        }

        LexiaSurfaceCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Distribución de Causas por Fuero",
                    fontFamily = PlayfairDisplayFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = colors.heading
                )
                Spacer(modifier = Modifier.height(10.dp))

                LegalField.entries.forEach { field ->
                    val count = cases.count { it.legalField == field.name }
                    val ratio = if (totalCases > 0) count.toFloat() / totalCases else 0f

                    Column(modifier = Modifier.padding(vertical = 5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = field.displayName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.ink
                            )
                            Text(
                                text = "$count casos (${(ratio * 100).toInt()}%)",
                                fontSize = 11.sp,
                                color = colors.muted
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = colors.gold,
                            trackColor = colors.softSurface
                        )
                    }
                }
            }
        }

        LexiaSurfaceCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Estado Procesal de Expedientes",
                    fontFamily = PlayfairDisplayFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    color = colors.heading
                )
                Spacer(modifier = Modifier.height(10.dp))

                CaseStatus.entries.forEach { status ->
                    val count = cases.count { it.status == status.name }
                    Column(modifier = Modifier.padding(vertical = 5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(Color(status.colorHex))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = status.label,
                                    fontSize = 12.sp,
                                    color = colors.ink
                                )
                            }
                            Text(
                                text = "$count",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.heading
                            )
                        }
                    }
                }
            }
        }

        LexiaSurfaceCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = colors.eyebrowGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Registro de Auditoría y Ciberseguridad (E2EE)",
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = colors.heading
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                auditLogs.take(5).forEach { log ->
                    Text(
                        text = "• $log",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = colors.muted,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
