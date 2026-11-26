package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schema
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ai.AiConnectionStatus
import com.example.data.local.EaProjectEntity
import com.example.ui.components.L
import com.example.ui.components.StatusPill
import com.example.ui.components.TradingPanelCard
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.GoldTertiary
import com.example.ui.viewmodel.JarvisUiState

object Routes {
    const val DASHBOARD = "dashboard"
    const val AI_DESIGNER = "ai_designer"
    const val ADVANCED_BUILDER = "advanced_builder"
    const val VISUAL_BUILDER = "visual_builder"
    const val CODE_EDITOR = "code_editor"
    const val CODE_ANALYZER = "code_analyzer"
    const val STRATEGY_LIBRARY = "strategy_library"
    const val RISK_MANAGEMENT = "risk_management"
    const val PROJECT_HISTORY = "project_history"
    const val DOCS_CENTER = "docs_center"
    const val SETTINGS = "settings"
}

private data class MenuModuleItem(
    val titleId: String,
    val titleEn: String,
    val subtitleId: String,
    val subtitleEn: String,
    val icon: ImageVector,
    val accent: Color,
    val route: String,
    val testTag: String
)

@Composable
fun DashboardScreen(
    uiState: JarvisUiState,
    projects: List<EaProjectEntity>,
    lang: String,
    onNavigate: (String) -> Unit,
    onCreateNewEa: () -> Unit,
    onRetryAiCheck: () -> Unit,
    onOpenLatestProject: (EaProjectEntity) -> Unit
) {
    val latestProject = projects.firstOrNull()

    val modules = listOf(
        MenuModuleItem("Create New EA", "Create New EA", "Mulai workspace EA baru", "Start fresh EA workspace", Icons.Default.AddCircle, MaterialTheme.colorScheme.primary, Routes.AI_DESIGNER, "menu_create_ea"),
        MenuModuleItem("AI Strategy Designer", "AI Strategy Designer", "Bahasa manusia -> Blueprint -> .MQ5", "Natural language -> Blueprint -> .MQ5", Icons.Default.AutoAwesome, CyanSecondary, Routes.AI_DESIGNER, "menu_ai_designer"),
        MenuModuleItem("Advanced EA Builder", "Advanced EA Builder", "Grid, Hedging, Recovery & Multi-Symbol", "Grid, Hedging, Recovery & Multi-Symbol", Icons.Default.Build, GoldTertiary, Routes.ADVANCED_BUILDER, "menu_advanced_builder"),
        MenuModuleItem("Visual Strategy Builder", "Visual Strategy Builder", "Indikator & operator logika modular", "Modular indicators & logic operators", Icons.Default.Schema, MaterialTheme.colorScheme.primary, Routes.VISUAL_BUILDER, "menu_visual_builder"),
        MenuModuleItem("MQL5 Code Editor", "MQL5 Code Editor", "Syntax highlight, AI Fix & Export .mq5", "Syntax highlight, AI Fix & Export .mq5", Icons.Default.Code, CyanSecondary, Routes.CODE_EDITOR, "menu_code_editor"),
        MenuModuleItem("Code Analyzer", "Code Analyzer", "Audit 20 titik MQL5 & Risiko", "20-point MQL5 & Risk Audit", Icons.Default.VerifiedUser, BullishGreen, Routes.CODE_ANALYZER, "menu_code_analyzer"),
        MenuModuleItem("Strategy Library", "Strategy Library", "25+ Strategi SMC, Grid & Quant", "25+ SMC, Grid & Quant Strategies", Icons.AutoMirrored.Filled.LibraryBooks, GoldTertiary, Routes.STRATEGY_LIBRARY, "menu_strategy_library"),
        MenuModuleItem("Risk Management", "Risk Management", "Kalkulator Lot, Recovery & Drawdown", "Lot, Recovery & Drawdown Calculator", Icons.Default.Security, MaterialTheme.colorScheme.error, Routes.RISK_MANAGEMENT, "menu_risk_management"),
        MenuModuleItem("Project History", "Project History", "Database lokal & riwayat versi", "Local DB & version revisions", Icons.Default.FolderCopy, CyanSecondary, Routes.PROJECT_HISTORY, "menu_project_history"),
        MenuModuleItem("Documentation Center", "Documentation Center", "Referensi MQL5 & 22 Indikator Offline", "Offline MQL5 & 22 Indicators Docs", Icons.AutoMirrored.Filled.MenuBook, MaterialTheme.colorScheme.primary, Routes.DOCS_CENTER, "menu_docs_center"),
        MenuModuleItem("Settings", "Settings", "Bahasa, Tema, Model AI & Keamanan", "Language, Theme, AI Model & Security", Icons.Default.Settings, MaterialTheme.colorScheme.onSurfaceVariant, Routes.SETTINGS, "menu_settings")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(188.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_jarvis_hero),
                    contentDescription = "JARVIS AI EA BUILDER Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x66070B12), Color(0xEA070B12))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = "MT5 NATIVE .MQ5 ENGINE",
                                color = MaterialTheme.colorScheme.primary
                            )
                            val (aiLabel, aiColor) = when (val st = uiState.aiConnectionStatus) {
                                AiConnectionStatus.Checking -> "AI: Checking..." to CyanSecondary
                                is AiConnectionStatus.Connected -> "AI: ${st.modelName}" to BullishGreen
                                is AiConnectionStatus.Error -> "AI: Offline/Error" to MaterialTheme.colorScheme.error
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(text = aiLabel, color = aiColor)
                                IconButton(
                                    onClick = onRetryAiCheck,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Refresh,
                                        contentDescription = L("Periksa Koneksi AI", "Check AI Connection", lang),
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Column {
                            Text(
                                text = "JARVIS AI EA BUILDER",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = L(
                                    "Generator Expert Advisor MetaTrader 5 dari Strategi Sederhana hingga Kompleks",
                                    "MetaTrader 5 Expert Advisor Generator from Simple to Institutional Algo",
                                    lang
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1)
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = onCreateNewEa,
                                modifier = Modifier.testTag("dashboard_create_new_ea_btn")
                            ) {
                                Icon(Icons.Default.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(L("Buat EA Baru Sekarang", "Create New EA Now", lang))
                            }
                        }
                    }
                }
            }
        }

        // Telemetry Metrics Card
        item {
            TradingPanelCard {
                Text(
                    text = L("Status Sistem & Proyek", "System & Project Telemetry", lang),
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricBox(
                        label = L("EA Dibuat / Proyek", "EAs Saved", lang),
                        value = "${projects.size}",
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = L("Skor Validasi Statis", "Static Audit Score", lang),
                        value = "${uiState.staticAudit.score}/100",
                        accent = if (uiState.staticAudit.isStaticPassed) BullishGreen else GoldTertiary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = L("EA Terakhir / Aktif:", "Latest / Active EA:", lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = latestProject?.let { "${it.eaName}.mq5 (${it.instrument} ${it.timeframe})" }
                                ?: "${uiState.blueprint.eaName}.mq5 (${uiState.blueprint.instrument} ${uiState.blueprint.timeframe})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = latestProject?.validationStatus ?: uiState.staticAudit.compilationStatus,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (uiState.staticAudit.isStaticPassed) BullishGreen else GoldTertiary
                        )
                        if (latestProject != null) {
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        onOpenLatestProject(latestProject)
                                        onNavigate(Routes.CODE_EDITOR)
                                    }
                                ) {
                                    Text(L("Buka di Editor", "Open in Editor", lang))
                                }
                            }
                        }
                    }
                }
            }
        }

        // All 11 Module Tiles
        item {
            Text(
                text = L("Modul Utama JARVIS (11 Fitur)", "JARVIS Core Modules (11 Tools)", lang),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(modules.size) { index ->
            val mod = modules[index]
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(mod.testTag)
                    .clickable {
                        if (mod.testTag == "menu_create_ea") onCreateNewEa()
                        else onNavigate(mod.route)
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(mod.accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = mod.icon,
                            contentDescription = null,
                            tint = mod.accent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${index + 1}. ${L(mod.titleId, mod.titleEn, lang)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = L(mod.subtitleId, mod.subtitleEn, lang),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = accent, fontWeight = FontWeight.Bold)
        }
    }
}
