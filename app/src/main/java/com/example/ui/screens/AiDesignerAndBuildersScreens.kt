package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.knowledge.IndicatorDatabase
import com.example.domain.model.AccountMode
import com.example.domain.model.EntryMode
import com.example.domain.model.IndicatorSpec
import com.example.domain.model.LogicOperator
import com.example.domain.model.LotMode
import com.example.domain.model.StrategyBlueprint
import com.example.domain.model.StrategyRule
import com.example.ui.components.AiTaskBanner
import com.example.ui.components.L
import com.example.ui.components.StatusPill
import com.example.ui.components.TradingPanelCard
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.GoldTertiary
import com.example.ui.viewmodel.JarvisUiState

@Composable
fun AiStrategyDesignerScreen(
    uiState: JarvisUiState,
    lang: String,
    onPromptChange: (String) -> Unit,
    onAnalyzeStrategy: () -> Unit,
    onApproveAndGenerate: (Boolean) -> Unit,
    onDismissTask: () -> Unit,
    onOpenEditor: () -> Unit
) {
    val presets = listOf(
        "XAUUSD M1 EMA 5/13" to "Buat EA XAUUSD M1. Gunakan EMA 5 dan EMA 13. BUY ketika EMA 5 memotong EMA 13 ke atas. SELL ketika EMA 5 memotong EMA 13 ke bawah. Lot 0.1. TP 5 dolar. SL 10 dolar. Maksimal 5 posisi.",
        "SMC Order Block + FVG" to "Buat EA XAUUSD M15 Smart Money Concepts: BUY saat Bullish BOS + harga retrace ke Fair Value Gap di zona Discount, SL di bawah Order Block, Risk 1% per trade, Break Even di 150 poin dan Trailing Stop 200 poin.",
        "Dynamic Grid + Recovery" to "Buat EA EURUSD M5 Dynamic Grid berbasis ATR(14) dengan Recovery System yang menghitung floating loss + swap + komisi, Max 5 layer, MaxLotCap 0.30, Basket TP 15 dolar, Max Drawdown 15%.",
        "MTF Trend ADX" to "Buat EA GBPUSD M15 Multi-Timeframe: Filter tren H1 EMA 50 > EMA 200, entry M15 saat ADX(14) > 25 dan RSI(14) keluar dari 40, Risk 1%, Daily Loss Limit 50 dolar."
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            AiTaskBanner(state = uiState.aiTaskState, onDismiss = onDismissTask)
        }

        item {
            TradingPanelCard {
                Text(
                    text = L("AI Strategy Designer (Natural Language)", "AI Strategy Designer (Natural Language)", lang),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = L(
                        "Jelaskan strategi trading Anda dalam bahasa Indonesia atau Inggris. AI akan melakukan Analisis 7 Tahap & membuat Strategy Blueprint untuk disetujui sebelum kode MQL5 dibuat.",
                        "Describe your trading strategy in plain language. AI runs a 7-stage analysis and builds a Strategy Blueprint for your approval before generating MQL5.",
                        lang
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { (title, body) ->
                        FilterChip(
                            selected = uiState.naturalLanguagePrompt == body,
                            onClick = { onPromptChange(body) },
                            label = { Text(title) }
                        )
                    }
                }

                OutlinedTextField(
                    value = uiState.naturalLanguagePrompt,
                    onValueChange = onPromptChange,
                    label = { Text(L("Instruksi Strategi EA", "EA Strategy Prompt", lang)) },
                    placeholder = { Text("Contoh: Buat EA XAUUSD M1. Gunakan EMA 5 dan EMA 13...") },
                    minLines = 5,
                    maxLines = 9,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_designer_prompt_input")
                )

                Button(
                    onClick = onAnalyzeStrategy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("analyze_strategy_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(L("Tahap 1-6: Analisis & Buat Strategy Blueprint", "Stage 1-6: Analyze & Build Blueprint", lang))
                }
            }
        }

        if (!uiState.hasAnalyzedBlueprint) {
            item {
                TradingPanelCard {
                    Image(
                        painter = painterResource(id = R.drawable.img_empty_blueprint),
                        contentDescription = "Blueprint Preview",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        text = L(
                            "Blueprint Strategi akan muncul di sini untuk persetujuan Anda sebelum kode .mq5 dihasilkan.",
                            "Your Strategy Blueprint will appear here for approval before .mq5 code generation.",
                            lang
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            item {
                StrategyBlueprintCard(
                    bp = uiState.blueprint,
                    lang = lang,
                    onApproveAi = { onApproveAndGenerate(true) },
                    onApproveDeterministic = { onApproveAndGenerate(false) },
                    onOpenEditor = onOpenEditor
                )
            }
        }
    }
}

@Composable
fun StrategyBlueprintCard(
    bp: StrategyBlueprint,
    lang: String,
    onApproveAi: () -> Unit,
    onApproveDeterministic: () -> Unit,
    onOpenEditor: () -> Unit
) {
    TradingPanelCard(borderColor = CyanSecondary) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = L("TAHAP 7: PERSETUJUAN BLUEPRINT", "STAGE 7: BLUEPRINT APPROVAL", lang),
                style = MaterialTheme.typography.labelLarge,
                color = CyanSecondary
            )
            StatusPill(text = "${bp.instrument} • ${bp.timeframe}", color = MaterialTheme.colorScheme.primary)
        }

        Text(bp.eaName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("${bp.primaryStrategy} | ${bp.accountMode.label}", style = MaterialTheme.typography.bodySmall)

        BlueprintSection(L("Indikator", "Indicators", lang)) {
            bp.indicators.forEach {
                Text("• ${it.name} (Period=${it.period}, TF=${it.timeframe}, Shift=${it.shift})", style = MaterialTheme.typography.bodySmall)
            }
        }
        BlueprintSection(L("Kondisi BUY", "BUY Conditions", lang)) {
            bp.buyConditions.forEach {
                Text("• ${it.leftOperand} ${it.operator.label} ${it.rightOperand}", style = MaterialTheme.typography.bodySmall, color = BullishGreen)
            }
        }
        BlueprintSection(L("Kondisi SELL", "SELL Conditions", lang)) {
            bp.sellConditions.forEach {
                Text("• ${it.leftOperand} ${it.operator.label} ${it.rightOperand}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
        BlueprintSection(L("Lot, Exit & Manajemen Risiko", "Lot, Exit & Risk Management", lang)) {
            Text(
                "• Lot: ${bp.lotMode.labelEn} (Fixed=${bp.fixedLot}, Risk=${bp.riskPercent}%, MaxPos=${bp.maxOpenPositions})\n" +
                    "• SL/TP: ${bp.slPoints}/${bp.tpPoints} pts | Money SL/TP: $${bp.slMoneyUsd}/$${bp.tpMoneyUsd}\n" +
                    "• Recovery: ${bp.recoveryEnabled} (Cap=${bp.maxRecoveryLotCap}) | Hedging: ${bp.hedgingEnabled}\n" +
                    "• MaxDD: ${bp.maxDrawdownPercent}% | DailyLoss: $${bp.dailyLossLimitUsd} | MaxSpread: ${bp.maxSpreadPoints} pts",
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (bp.logicConflictsFound.isNotEmpty() || bp.riskAuditNotes.isNotEmpty()) {
            BlueprintSection(L("Audit Konflik & Risiko", "Conflict & Risk Audit", lang)) {
                bp.logicConflictsFound.forEach { c ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = GoldTertiary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(c, style = MaterialTheme.typography.bodySmall, color = GoldTertiary)
                    }
                }
                bp.riskAuditNotes.forEach { r ->
                    Text("• $r", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (bp.agentStages.isNotEmpty()) {
            BlueprintSection(L("Ringkasan Multi-Agent AI", "Multi-Agent Council Summary", lang)) {
                bp.agentStages.forEach { st ->
                    Text("[${st.agentRole}] ${st.stageName}: ${st.summary}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Button(
            onClick = onApproveAi,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("approve_blueprint_generate_ai_btn")
        ) {
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(L("Setujui Blueprint & Generate .MQ5 (AI Multi-Agent)", "Approve & Generate .MQ5 (AI Multi-Agent)", lang))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onApproveDeterministic,
                modifier = Modifier
                    .weight(1f)
                    .testTag("generate_deterministic_btn")
            ) {
                Text(L("Generate Instan (Offline)", "Instant Engine (Offline)", lang), maxLines = 1)
            }
            OutlinedButton(
                onClick = onOpenEditor,
                modifier = Modifier.weight(1f)
            ) {
                Text(L("Lihat Editor", "Open Editor", lang), maxLines = 1)
            }
        }
    }
}

@Composable
private fun BlueprintSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisualStrategyBuilderScreen(
    uiState: JarvisUiState,
    lang: String,
    onUpdateBlueprint: (StrategyBlueprint) -> Unit,
    onGenerateCode: (Boolean) -> Unit,
    onOpenEditor: () -> Unit
) {
    var bp by remember(uiState.blueprint) { mutableStateOf(uiState.blueprint) }
    var selectedIndicatorName by remember { mutableStateOf("EMA") }
    var newIndPeriod by remember { mutableStateOf("20") }
    var indMenuExpanded by remember { mutableStateOf(false) }

    var ruleLeft by remember { mutableStateOf("EMA(5)") }
    var ruleOp by remember { mutableStateOf(LogicOperator.CROSS_ABOVE) }
    var ruleRight by remember { mutableStateOf("EMA(13)") }
    var opMenuExpanded by remember { mutableStateOf(false) }

    val timeframes = listOf("M1", "M5", "M15", "M30", "H1", "H4", "D1")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { AiTaskBanner(state = uiState.aiTaskState, onDismiss = {}) }

        item {
            TradingPanelCard {
                Text(L("Visual Strategy Builder", "Visual Strategy Builder", lang), style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = bp.eaName,
                    onValueChange = { bp = bp.copy(eaName = it.replace(" ", "_")); onUpdateBlueprint(bp) },
                    label = { Text(L("Nama EA (.mq5)", "EA Name (.mq5)", lang)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bp.instrument,
                        onValueChange = { bp = bp.copy(instrument = it.uppercase()); onUpdateBlueprint(bp) },
                        label = { Text(L("Instrumen", "Symbol", lang)) },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bp.maxOpenPositions.toString(),
                        onValueChange = {
                            bp = bp.copy(maxOpenPositions = it.toIntOrNull()?.coerceAtLeast(1) ?: 1)
                            onUpdateBlueprint(bp)
                        },
                        label = { Text("Max Pos") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(L("Timeframe", "Timeframe", lang), style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    timeframes.forEach { tf ->
                        FilterChip(
                            selected = bp.timeframe == tf,
                            onClick = { bp = bp.copy(timeframe = tf); onUpdateBlueprint(bp) },
                            label = { Text(tf) }
                        )
                    }
                }
            }
        }

        // Indicator Builder
        item {
            TradingPanelCard {
                Text(L("1. Tambah Indikator (22 Tersedia)", "1. Add Indicator (22 Supported)", lang), style = MaterialTheme.typography.titleSmall)
                ExposedDropdownMenuBox(expanded = indMenuExpanded, onExpandedChange = { indMenuExpanded = it }) {
                    OutlinedTextField(
                        value = selectedIndicatorName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(L("Pilih Indikator", "Select Indicator", lang)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = indMenuExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = indMenuExpanded, onDismissRequest = { indMenuExpanded = false }) {
                        IndicatorDatabase.indicators.forEach { spec ->
                            val shortName = spec.name.substringBefore(" (")
                            DropdownMenuItem(
                                text = { Text(spec.name) },
                                onClick = {
                                    selectedIndicatorName = shortName
                                    indMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newIndPeriod,
                        onValueChange = { newIndPeriod = it },
                        label = { Text("Period") },
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val p = newIndPeriod.toIntOrNull()?.coerceAtLeast(1) ?: 14
                            val id = "${selectedIndicatorName.lowercase().replace(" ", "_")}_$p"
                            val updated = bp.copy(
                                indicators = bp.indicators + IndicatorSpec(id = id, name = selectedIndicatorName, period = p)
                            )
                            bp = updated
                            onUpdateBlueprint(updated)
                        },
                        modifier = Modifier.testTag("visual_add_indicator_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(L("Tambah", "Add", lang))
                    }
                }
                bp.indicators.forEachIndexed { idx, ind ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("• ${ind.name} (${ind.period}) [${ind.timeframe}]", style = MaterialTheme.typography.bodySmall)
                        IconButton(onClick = {
                            val updated = bp.copy(indicators = bp.indicators.filterIndexed { i, _ -> i != idx })
                            bp = updated
                            onUpdateBlueprint(updated)
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove indicator")
                        }
                    }
                }
            }
        }

        // Logic Rules Builder (All 10 Operators)
        item {
            TradingPanelCard {
                Text(L("2. Kondisi BUY / SELL (10 Operator Logika)", "2. BUY / SELL Rules (10 Logic Operators)", lang), style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ruleLeft,
                        onValueChange = { ruleLeft = it },
                        label = { Text("Left") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ruleRight,
                        onValueChange = { ruleRight = it },
                        label = { Text("Right") },
                        modifier = Modifier.weight(1f)
                    )
                }
                ExposedDropdownMenuBox(expanded = opMenuExpanded, onExpandedChange = { opMenuExpanded = it }) {
                    OutlinedTextField(
                        value = ruleOp.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(L("Operator Logika", "Logic Operator", lang)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = opMenuExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = opMenuExpanded, onDismissRequest = { opMenuExpanded = false }) {
                        LogicOperator.entries.forEach { op ->
                            DropdownMenuItem(
                                text = { Text(op.label) },
                                onClick = {
                                    ruleOp = op
                                    opMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val updated = bp.copy(buyConditions = bp.buyConditions + StrategyRule(ruleLeft, ruleOp, ruleRight))
                            bp = updated
                            onUpdateBlueprint(updated)
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("+ BUY Rule") }
                    OutlinedButton(
                        onClick = {
                            val updated = bp.copy(sellConditions = bp.sellConditions + StrategyRule(ruleLeft, ruleOp, ruleRight))
                            bp = updated
                            onUpdateBlueprint(updated)
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("+ SELL Rule") }
                }

                Text("BUY: ${bp.buyConditions.joinToString(" AND ") { "${it.leftOperand} ${it.operator.label} ${it.rightOperand}" }}", style = MaterialTheme.typography.bodySmall, color = BullishGreen)
                Text("SELL: ${bp.sellConditions.joinToString(" AND ") { "${it.leftOperand} ${it.operator.label} ${it.rightOperand}" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }

        // Exit, SL/TP, Trailing, Recovery, Hedging
        item {
            TradingPanelCard {
                Text(L("3. Exit, SL/TP, Trailing, Recovery & Hedging", "3. Exit, SL/TP, Trailing, Recovery & Hedging", lang), style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bp.fixedLot.toString(),
                        onValueChange = { bp = bp.copy(fixedLot = it.toDoubleOrNull() ?: 0.01); onUpdateBlueprint(bp) },
                        label = { Text("Fixed Lot") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bp.tpMoneyUsd.toString(),
                        onValueChange = { bp = bp.copy(tpMoneyUsd = it.toDoubleOrNull() ?: 0.0); onUpdateBlueprint(bp) },
                        label = { Text("TP ($)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bp.slMoneyUsd.toString(),
                        onValueChange = { bp = bp.copy(slMoneyUsd = it.toDoubleOrNull() ?: 0.0); onUpdateBlueprint(bp) },
                        label = { Text("SL ($)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bp.trailingStopPoints.toString(),
                        onValueChange = { bp = bp.copy(trailingStopPoints = it.toIntOrNull() ?: 0); onUpdateBlueprint(bp) },
                        label = { Text("Trailing (pts)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bp.breakEvenPoints.toString(),
                        onValueChange = { bp = bp.copy(breakEvenPoints = it.toIntOrNull() ?: 0); onUpdateBlueprint(bp) },
                        label = { Text("BreakEven (pts)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(L("Aktifkan Recovery System", "Enable Recovery System", lang))
                    Switch(checked = bp.recoveryEnabled, onCheckedChange = { bp = bp.copy(recoveryEnabled = it); onUpdateBlueprint(bp) })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(L("Aktifkan Smart Hedging", "Enable Smart Hedging", lang))
                    Switch(checked = bp.hedgingEnabled, onCheckedChange = { bp = bp.copy(hedgingEnabled = it); onUpdateBlueprint(bp) })
                }

                Button(
                    onClick = { onGenerateCode(false); onOpenEditor() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("visual_generate_instant_btn")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(L("Generate Kode .MQ5 (Deterministik)", "Generate .MQ5 Code (Deterministic)", lang))
                }
                OutlinedButton(
                    onClick = { onGenerateCode(true) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(L("Generate & Sempurnakan dengan AI", "Generate & Enhance with AI", lang))
                }
            }
        }
    }
}

@Composable
fun AdvancedEaBuilderScreen(
    uiState: JarvisUiState,
    lang: String,
    onUpdateBlueprint: (StrategyBlueprint) -> Unit,
    onExtraNotesChange: (String) -> Unit,
    onGenerateCode: (Boolean) -> Unit,
    onOpenEditor: () -> Unit
) {
    var bp by remember(uiState.blueprint) { mutableStateOf(uiState.blueprint) }
    var secondarySymbolsText by remember(bp.secondarySymbols) { mutableStateOf(bp.secondarySymbols.joinToString(",")) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { AiTaskBanner(state = uiState.aiTaskState, onDismiss = {}) }

        item {
            TradingPanelCard(borderColor = GoldTertiary) {
                Text(L("Advanced Complex Strategy Engine", "Advanced Complex Strategy Engine", lang), style = MaterialTheme.typography.titleMedium, color = GoldTertiary)
                Text(
                    L(
                        "Konfigurasi EA kompleks: Hedging vs Netting MT5, Dynamic Grid ATR, Recovery System (floating loss + komisi + swap + spread + tick value), Basket TP/SL, dan Multi-Symbol.",
                        "Configure complex EAs: MT5 Hedging vs Netting mode, Dynamic ATR Grid, Recovery System (floating loss + commission + swap + spread + tick value), Basket TP/SL, and Multi-Symbol.",
                        lang
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(L("Mode Akun MT5", "MT5 Account Mode", lang), style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AccountMode.entries.forEach { mode ->
                        FilterChip(
                            selected = bp.accountMode == mode,
                            onClick = { bp = bp.copy(accountMode = mode); onUpdateBlueprint(bp) },
                            label = { Text(mode.name) }
                        )
                    }
                }

                Text(L("Mode Entry", "Entry Mode", lang), style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EntryMode.entries.forEach { em ->
                        FilterChip(
                            selected = bp.entryMode == em,
                            onClick = {
                                bp = bp.copy(entryMode = em, hedgingEnabled = em == EntryMode.HEDGING || em == EntryMode.BUY_AND_SELL)
                                onUpdateBlueprint(bp)
                            },
                            label = { Text(L(em.labelId, em.labelEn, lang)) }
                        )
                    }
                }

                Text(L("Mode Lot", "Lot Mode", lang), style = MaterialTheme.typography.labelMedium)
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
            }
        }

        item {
            TradingPanelCard {
                Text(L("Dynamic Grid, Recovery & Basket", "Dynamic Grid, Recovery & Basket", lang), style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bp.gridStepPoints.toString(),
                        onValueChange = { bp = bp.copy(gridStepPoints = it.toIntOrNull() ?: 200); onUpdateBlueprint(bp) },
                        label = { Text("Grid Step (pts)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bp.dynamicGridAtrMultiplier.toString(),
                        onValueChange = { bp = bp.copy(dynamicGridAtrMultiplier = it.toDoubleOrNull() ?: 1.5); onUpdateBlueprint(bp) },
                        label = { Text("ATR Mult") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bp.basketTpUsd.toString(),
                        onValueChange = { bp = bp.copy(basketTpUsd = it.toDoubleOrNull() ?: 0.0); onUpdateBlueprint(bp) },
                        label = { Text("Basket TP ($)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bp.basketSlUsd.toString(),
                        onValueChange = { bp = bp.copy(basketSlUsd = it.toDoubleOrNull() ?: 0.0); onUpdateBlueprint(bp) },
                        label = { Text("Basket SL ($)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bp.maxRecoveryLayers.toString(),
                        onValueChange = { bp = bp.copy(maxRecoveryLayers = it.toIntOrNull() ?: 4); onUpdateBlueprint(bp) },
                        label = { Text("Max Rec Layers") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bp.maxRecoveryLotCap.toString(),
                        onValueChange = { bp = bp.copy(maxRecoveryLotCap = it.toDoubleOrNull() ?: 0.5); onUpdateBlueprint(bp) },
                        label = { Text("Max Lot Cap") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bp.recoveryTargetNetUsd.toString(),
                        onValueChange = { bp = bp.copy(recoveryTargetNetUsd = it.toDoubleOrNull() ?: 2.0); onUpdateBlueprint(bp) },
                        label = { Text("Net Target ($)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = secondarySymbolsText,
                    onValueChange = {
                        secondarySymbolsText = it
                        val syms = it.split(",").map { s -> s.trim().uppercase() }.filter { s -> s.isNotBlank() }
                        bp = bp.copy(secondarySymbols = syms)
                        onUpdateBlueprint(bp)
                    },
                    label = { Text(L("Simbol Sekunder Multi-Symbol (opsional, pisah koma)", "Secondary Multi-Symbols (comma separated)", lang)) },
                    placeholder = { Text("EURUSD,GBPUSD") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = uiState.advancedInstructions,
                    onValueChange = onExtraNotesChange,
                    label = { Text(L("Logika Kompleks Kustom (SMC, Market Regime, Correlation)", "Custom Complex Logic (SMC, Regime, Correlation)", lang)) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { onGenerateCode(true) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("advanced_generate_ai_btn")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(L("Generate EA Kompleks dengan 7-Agent AI", "Generate Complex EA via 7-Agent AI", lang))
                }
                OutlinedButton(
                    onClick = { onGenerateCode(false); onOpenEditor() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(L("Generate via Engine Deterministik & Buka Editor", "Generate via Deterministic Engine & Open Editor", lang))
                }
            }
        }
    }
}
