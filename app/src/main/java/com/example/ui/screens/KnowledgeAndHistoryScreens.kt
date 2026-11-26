package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiConnectionStatus
import com.example.data.local.AppSettings
import com.example.data.local.EaProjectEntity
import com.example.data.local.EaRevisionEntity
import com.example.domain.knowledge.IndicatorDatabase
import com.example.domain.knowledge.Mql5DocsDatabase
import com.example.domain.knowledge.StrategyCategory
import com.example.domain.knowledge.StrategyKnowledgeBase
import com.example.domain.model.LotMode
import com.example.domain.model.StrategyBlueprint
import com.example.ui.components.L
import com.example.ui.components.StatusPill
import com.example.ui.components.TradingPanelCard
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.GoldTertiary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.JarvisUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

@Composable
fun StrategyLibraryScreen(
    lang: String,
    onUseStrategyPrompt: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<StrategyCategory?>(null) }
    var expandedId by remember { mutableStateOf<String?>(null) }

    val filtered = remember(query, selectedCategory) {
        StrategyKnowledgeBase.search(query, selectedCategory)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TradingPanelCard {
                Text(
                    L("Strategy Knowledge Engine (${StrategyKnowledgeBase.allStrategies.size} Strategi)", "Strategy Knowledge Engine (${StrategyKnowledgeBase.allStrategies.size} Strategies)", lang),
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text(L("Cari strategi (SMC, Grid, Scalping, Recovery...)", "Search strategy...", lang)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(L("Semua", "All", lang)) }
                    )
                    StrategyCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(L(cat.labelId, cat.labelEn, lang)) }
                        )
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { item ->
            val isExpanded = expandedId == item.id
            TradingPanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(L(item.category.labelId, item.category.labelEn, lang), style = MaterialTheme.typography.labelSmall, color = CyanSecondary)
                    }
                    OutlinedButton(onClick = { expandedId = if (isExpanded) null else item.id }) {
                        Text(if (isExpanded) L("Tutup", "Hide", lang) else L("Detail 11 Poin", "11-Point Guide", lang))
                    }
                }
                Text(item.conceptExplanation, style = MaterialTheme.typography.bodySmall)

                if (isExpanded) {
                    Text("2. Cara Kerja: ${item.howItWorks}", style = MaterialTheme.typography.bodySmall)
                    Text("3. Aturan BUY: ${item.buyRules}", style = MaterialTheme.typography.bodySmall, color = BullishGreen)
                    Text("4. Aturan SELL: ${item.sellRules}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    Text("5. Aturan EXIT: ${item.exitRules}", style = MaterialTheme.typography.bodySmall)
                    Text("6. Parameter: ${item.parameters}", style = MaterialTheme.typography.bodySmall)
                    Text("7. Kelebihan: ${item.pros}", style = MaterialTheme.typography.bodySmall)
                    Text("8. Kekurangan: ${item.cons}", style = MaterialTheme.typography.bodySmall)
                    Text("9. Risiko: ${item.risks}", style = MaterialTheme.typography.bodySmall, color = GoldTertiary)
                    Text("10. Market Sesuai: ${item.suitableMarket}", style = MaterialTheme.typography.bodySmall)
                    Text("11. Contoh MQL5:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(
                        item.mql5Snippet,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily)
                    )
                    Button(
                        onClick = {
                            onUseStrategyPrompt("Buat EA menggunakan strategi ${item.name}. BUY: ${item.buyRules} SELL: ${item.sellRules} EXIT: ${item.exitRules} Parameter: ${item.parameters}")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(L("Muat ke AI Strategy Designer", "Load into AI Strategy Designer", lang))
                    }
                }
            }
        }
    }
}

@Composable
fun RiskManagementScreen(
    uiState: JarvisUiState,
    lang: String,
    onUpdateBlueprint: (StrategyBlueprint) -> Unit,
    onApplyAndRegenerate: () -> Unit
) {
    var bp by remember(uiState.blueprint) { mutableStateOf(uiState.blueprint) }
    var simBalance by remember { mutableStateOf("1000") }
    var simFloatingLoss by remember { mutableStateOf("25.0") }
    var simCommissionSwap by remember { mutableStateOf("2.5") }
    var simSpreadPts by remember { mutableStateOf("20") }
    var simTickValue by remember { mutableStateOf("1.0") }
    var simSlTpPts by remember { mutableStateOf("200") }

    val bal = simBalance.toDoubleOrNull() ?: 1000.0
    val slPts = max(10.0, simSlTpPts.toDoubleOrNull() ?: 200.0)
    val tickVal = max(0.01, simTickValue.toDoubleOrNull() ?: 1.0)
    val riskUsd = bal * (bp.riskPercent / 100.0)
    val calcRiskLot = ((riskUsd / (slPts * tickVal)) * 100.0).toInt() / 100.0

    val lossAbs = max(0.0, simFloatingLoss.toDoubleOrNull() ?: 0.0)
    val fees = max(0.0, simCommissionSwap.toDoubleOrNull() ?: 0.0)
    val spreadPts = max(0.0, simSpreadPts.toDoubleOrNull() ?: 20.0)
    val effectiveTpPts = max(10.0, slPts - spreadPts)
    val rawRecLot = (lossAbs + fees + bp.recoveryTargetNetUsd) / (effectiveTpPts * tickVal)
    val cappedRecLot = min(bp.maxRecoveryLotCap, max(0.01, ((rawRecLot * 100.0).toInt() / 100.0)))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TradingPanelCard(borderColor = CyanSecondary) {
                Text(L("Kalkulator Kuantitatif Lot & Recovery", "Quantitative Lot & Recovery Calculator", lang), style = MaterialTheme.typography.titleMedium, color = CyanSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = simBalance, onValueChange = { simBalance = it }, label = { Text("Balance ($)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = simSlTpPts, onValueChange = { simSlTpPts = it }, label = { Text("SL/TP (pts)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = simTickValue, onValueChange = { simTickValue = it }, label = { Text("TickVal") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = simFloatingLoss, onValueChange = { simFloatingLoss = it }, label = { Text("Float Loss ($)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = simCommissionSwap, onValueChange = { simCommissionSwap = it }, label = { Text("Comm+Swap ($)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = simSpreadPts, onValueChange = { simSpreadPts = it }, label = { Text("Spread (pts)") }, modifier = Modifier.weight(1f))
                }
                Text(
                    "• Lot Berbasis Risk ${bp.riskPercent}% ($${"%.2f".format(riskUsd)}): ${"%.2f".format(max(0.01, calcRiskLot))} lot\n" +
                        "• Lot Recovery Terkontrol (Loss + Biaya + Target $${bp.recoveryTargetNetUsd}): ${"%.2f".format(cappedRecLot)} lot (Max Cap=${bp.maxRecoveryLotCap})",
                    style = MaterialTheme.typography.bodySmall,
                    color = BullishGreen
                )
            }
        }

        item {
            TradingPanelCard {
                Text(L("Parameter Proteksi Akun EA Aktif", "Active EA Risk Protection Settings", lang), style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LotMode.entries.forEach { lm ->
                        FilterChip(
                            selected = bp.lotMode == lm,
                            onClick = { bp = bp.copy(lotMode = lm); onUpdateBlueprint(bp) },
                            label = { Text(L(lm.labelId, lm.labelEn, lang)) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bp.maxDrawdownPercent.toString(),
                        onValueChange = { bp = bp.copy(maxDrawdownPercent = it.toDoubleOrNull() ?: 15.0); onUpdateBlueprint(bp) },
                        label = { Text("Max DD (%)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bp.dailyLossLimitUsd.toString(),
                        onValueChange = { bp = bp.copy(dailyLossLimitUsd = it.toDoubleOrNull() ?: 100.0); onUpdateBlueprint(bp) },
                        label = { Text("Daily Loss ($)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bp.dailyProfitTargetUsd.toString(),
                        onValueChange = { bp = bp.copy(dailyProfitTargetUsd = it.toDoubleOrNull() ?: 250.0); onUpdateBlueprint(bp) },
                        label = { Text("Daily TP ($)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bp.maxSpreadPoints.toString(),
                        onValueChange = { bp = bp.copy(maxSpreadPoints = it.toIntOrNull() ?: 40); onUpdateBlueprint(bp) },
                        label = { Text("Max Spread") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bp.maxSlippagePoints.toString(),
                        onValueChange = { bp = bp.copy(maxSlippagePoints = it.toIntOrNull() ?: 15); onUpdateBlueprint(bp) },
                        label = { Text("Slippage") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bp.minFreeMarginPercent.toString(),
                        onValueChange = { bp = bp.copy(minFreeMarginPercent = it.toDoubleOrNull() ?: 150.0); onUpdateBlueprint(bp) },
                        label = { Text("Min Margin%") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bp.tradingStartHour.toString(),
                        onValueChange = { bp = bp.copy(tradingStartHour = (it.toIntOrNull() ?: 0).coerceIn(0, 23)); onUpdateBlueprint(bp) },
                        label = { Text("Start Hour") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bp.tradingEndHour.toString(),
                        onValueChange = { bp = bp.copy(tradingEndHour = (it.toIntOrNull() ?: 23).coerceIn(0, 23)); onUpdateBlueprint(bp) },
                        label = { Text("End Hour") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(onClick = onApplyAndRegenerate, modifier = Modifier.fillMaxWidth()) {
                    Text(L("Terapkan ke Blueprint & Generate Ulang .MQ5", "Apply to Blueprint & Regenerate .MQ5", lang))
                }
            }
        }
    }
}

@Composable
fun ProjectHistoryScreen(
    projects: List<EaProjectEntity>,
    activeRevisions: List<EaRevisionEntity>,
    activeProjectId: Long?,
    lang: String,
    onOpenProject: (EaProjectEntity) -> Unit,
    onDuplicateProject: (Long) -> Unit,
    onRenameProject: (Long, String) -> Unit,
    onDeleteProject: (Long) -> Unit,
    onRestoreRevision: (EaRevisionEntity) -> Unit,
    onShareProjectMq5: (EaProjectEntity) -> Unit
) {
    var renameTarget by remember { mutableStateOf<EaProjectEntity?>(null) }
    var renameText by remember { mutableStateOf("") }
    var revisionsTarget by remember { mutableStateOf<EaProjectEntity?>(null) }
    val fmt = remember { SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()) }

    if (renameTarget != null) {
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text(L("Ubah Nama Proyek", "Rename Project", lang)) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text(L("Nama EA Baru", "New EA Name", lang)) }
                )
            },
            confirmButton = {
                Button(onClick = {
                    renameTarget?.let { onRenameProject(it.id, renameText) }
                    renameTarget = null
                }) { Text(L("Simpan", "Save", lang)) }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text(L("Batal", "Cancel", lang)) }
            }
        )
    }

    if (revisionsTarget != null) {
        AlertDialog(
            onDismissRequest = { revisionsTarget = null },
            title = { Text("${L("Riwayat Versi", "Version History", lang)}: ${revisionsTarget?.eaName}") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (activeRevisions.isEmpty()) {
                        item { Text(L("Belum ada revisi tersimpan.", "No saved revisions yet.", lang)) }
                    } else {
                        items(activeRevisions) { rev ->
                            TradingPanelCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("v${rev.versionNumber} • ${fmt.format(Date(rev.createdAt))}", style = MaterialTheme.typography.titleSmall)
                                        Text(rev.changeNote, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = {
                                        onRestoreRevision(rev)
                                        revisionsTarget = null
                                    }) {
                                        Icon(Icons.Default.Restore, contentDescription = "Restore")
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { revisionsTarget = null }) { Text(L("Tutup", "Close", lang)) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TradingPanelCard {
                Text(L("Project History (SQLite Offline)", "Project History (Offline SQLite)", lang), style = MaterialTheme.typography.titleMedium)
                Text(
                    L(
                        "Seluruh EA, Strategy Blueprint, source code .mq5, dan riwayat versi disimpan permanen di perangkat agar tetap dapat dibuka tanpa internet.",
                        "All EAs, Strategy Blueprints, .mq5 code, and version revisions are saved permanently offline.",
                        lang
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (projects.isEmpty()) {
            item {
                TradingPanelCard {
                    Text(
                        L("Belum ada proyek tersimpan. Buat EA baru dari Dashboard atau AI Strategy Designer.", "No saved projects yet. Create an EA from Dashboard or AI Designer.", lang),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(projects, key = { it.id }) { proj ->
                TradingPanelCard(
                    borderColor = if (proj.id == activeProjectId) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${proj.eaName}.mq5", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${proj.instrument} • ${proj.timeframe} • ${fmt.format(Date(proj.updatedAt))}", style = MaterialTheme.typography.labelSmall, color = CyanSecondary)
                        }
                        StatusPill(proj.strategyMode, MaterialTheme.colorScheme.primary)
                    }
                    Text(proj.description, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                    Text(proj.validationStatus, style = MaterialTheme.typography.labelSmall, color = BullishGreen)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(onClick = { onOpenProject(proj) }, modifier = Modifier.testTag("open_project_${proj.id}")) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(L("Buka", "Open", lang))
                        }
                        OutlinedButton(onClick = {
                            onOpenProject(proj)
                            revisionsTarget = proj
                        }) {
                            Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(L("Versi", "Versions", lang))
                        }
                        OutlinedButton(onClick = { onShareProjectMq5(proj) }) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(".MQ5")
                        }
                        IconButton(onClick = { onDuplicateProject(proj.id) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate")
                        }
                        IconButton(onClick = {
                            renameText = proj.eaName
                            renameTarget = proj
                        }) {
                            Icon(Icons.Default.DriveFileRenameOutline, contentDescription = "Rename")
                        }
                        IconButton(onClick = { onDeleteProject(proj.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DocumentationCenterScreen(lang: String) {
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("DOCS") } // "DOCS" or "INDICATORS"
    val docs = remember(query) { Mql5DocsDatabase.search(query) }
    val indicators = remember(query) {
        val q = query.trim().lowercase()
        IndicatorDatabase.indicators.filter {
            q.isEmpty() || it.name.lowercase().contains(q) || it.mql5Function.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TradingPanelCard {
                Text(L("MQL5 Documentation Center (Offline)", "MQL5 Documentation Center (Offline)", lang), style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text(L("Cari fungsi MQL5, CTrade, CopyBuffer, Indikator...", "Search MQL5 docs & indicators...", lang)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = tab == "DOCS", onClick = { tab = "DOCS" }, label = { Text("MQL5 Docs (${Mql5DocsDatabase.topics.size})") })
                    FilterChip(selected = tab == "INDICATORS", onClick = { tab = "INDICATORS" }, label = { Text("22 Indicators") })
                }
            }
        }

        if (tab == "DOCS") {
            items(docs, key = { it.id }) { doc ->
                TradingPanelCard {
                    StatusPill(doc.category, CyanSecondary)
                    Text(doc.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(doc.summary, style = MaterialTheme.typography.bodySmall)
                    Text(doc.officialUrl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(
                        doc.codeExample,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily)
                    )
                }
            }
        } else {
            items(indicators, key = { it.id }) { ind ->
                TradingPanelCard {
                    Text(ind.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(ind.mql5Function, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Rumus: ${ind.formulaSummary}", style = MaterialTheme.typography.bodySmall)
                    Text("Parameter: ${ind.parameters}", style = MaterialTheme.typography.bodySmall)
                    Text("Buffer: ${ind.bufferIndices}", style = MaterialTheme.typography.bodySmall, color = CyanSecondary)
                    Text("MTF: ${ind.multiTimeframeNotes}", style = MaterialTheme.typography.bodySmall)
                    Text("Crossover/Candle: ${ind.crossoverAndCandleNotes}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        ind.copyBufferExample,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily)
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    aiConnectionStatus: AiConnectionStatus,
    lang: String,
    onSetLanguage: (String) -> Unit,
    onSetDarkMode: (Boolean) -> Unit,
    onSetAiModel: (String) -> Unit,
    onSetAutoAnalyze: (Boolean) -> Unit,
    onSetOfflineDocs: (Boolean) -> Unit,
    onTestAiConnection: () -> Unit
) {
    val models = listOf("gemini-3.8-flash", "gemini-3.5-flash-lite", "gemini-4-argon")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TradingPanelCard {
                Text(L("Pengaturan Aplikasi", "Application Settings", lang), style = MaterialTheme.typography.titleMedium)

                Text(L("Bahasa / Language", "Language / Bahasa", lang), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.language == "id",
                        onClick = { onSetLanguage("id") },
                        label = { Text("Bahasa Indonesia") }
                    )
                    FilterChip(
                        selected = settings.language == "en",
                        onClick = { onSetLanguage("en") },
                        label = { Text("English") }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(L("Mode Gelap (Dark Trading UI)", "Dark Mode (Trading UI)", lang))
                    Switch(checked = settings.isDarkMode, onCheckedChange = onSetDarkMode)
                }
            }
        }

        item {
            TradingPanelCard(borderColor = CyanSecondary) {
                Text(L("Konfigurasi Model Gemini & Keamanan", "Gemini AI Model & Security", lang), style = MaterialTheme.typography.titleMedium, color = CyanSecondary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = BullishGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        L(
                            "Koneksi Gemini diamankan via Firebase AI Logic + App Check (tidak ada API Key hardcoded di kode sumber atau repositori GitHub).",
                            "Gemini runs securely via Firebase AI Logic + App Check (no client-side API key hardcoded in source code or GitHub).",
                            lang
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(L("Pilih Model AI", "Select AI Model", lang), style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    models.forEach { m ->
                        FilterChip(
                            selected = settings.selectedAiModel == m,
                            onClick = { onSetAiModel(m) },
                            label = { Text(m) }
                        )
                    }
                }

                val statusText = when (aiConnectionStatus) {
                    AiConnectionStatus.Checking -> L("Menguji koneksi...", "Checking connection...", lang)
                    is AiConnectionStatus.Connected -> L("Terhubung (${aiConnectionStatus.modelName})", "Connected (${aiConnectionStatus.modelName})", lang)
                    is AiConnectionStatus.Error -> "Error: ${aiConnectionStatus.message}"
                }
                Text(statusText, style = MaterialTheme.typography.bodySmall, color = BullishGreen)

                Button(onClick = onTestAiConnection, modifier = Modifier.fillMaxWidth()) {
                    Text(L("Uji Koneksi Gemini AI", "Test Gemini AI Connection", lang))
                }
            }
        }

        item {
            TradingPanelCard {
                Text(L("Penyimpanan & Dokumentasi Offline", "Storage & Offline Docs", lang), style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(L("Validasi Statis Otomatis Setelah Generate", "Auto Static Audit After Generate", lang), modifier = Modifier.weight(1f))
                    Switch(checked = settings.autoAnalyzeCode, onCheckedChange = onSetAutoAnalyze)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(L("Database Dokumentasi MQL5 Offline", "Offline MQL5 Docs Database", lang), modifier = Modifier.weight(1f))
                    Switch(checked = settings.offlineDocsEnabled, onCheckedChange = onSetOfflineDocs)
                }
            }
        }
    }
}
