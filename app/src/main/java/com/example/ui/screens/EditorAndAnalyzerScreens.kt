package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.engine.AuditSeverity
import com.example.ui.components.AiTaskBanner
import com.example.ui.components.L
import com.example.ui.components.Mq5ExportBar
import com.example.ui.components.StatusPill
import com.example.ui.components.TradingPanelCard
import com.example.ui.components.highlightMql5Line
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.GoldTertiary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.viewmodel.JarvisUiState

@Composable
fun Mql5CodeEditorScreen(
    uiState: JarvisUiState,
    isDarkMode: Boolean,
    lang: String,
    onCodeChange: (String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSaveProject: (String) -> Unit,
    onAiAction: (String) -> Unit,
    onDismissTask: () -> Unit,
    onDownloadSaf: () -> Unit,
    onSaveDownloads: () -> Unit,
    onShareMq5: () -> Unit,
    onShareStrategyReport: () -> Unit,
    onShareAuditReport: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var isEditMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearchBar by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var changeNote by remember { mutableStateOf("Manual edit") }
    var textFieldValue by remember(uiState.sourceCode) {
        mutableStateOf(TextFieldValue(uiState.sourceCode))
    }

    val lines = remember(uiState.sourceCode) { uiState.sourceCode.split("\n") }
    val matchCount = remember(uiState.sourceCode, searchQuery) {
        if (searchQuery.isBlank()) 0
        else Regex(Regex.escape(searchQuery), RegexOption.IGNORE_CASE).findAll(uiState.sourceCode).count()
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text(L("Simpan Proyek & Versi", "Save Project & Version", lang)) },
            text = {
                OutlinedTextField(
                    value = changeNote,
                    onValueChange = { changeNote = it },
                    label = { Text(L("Catatan Perubahan", "Change Note", lang)) },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSaveProject(changeNote.ifBlank { "Saved snapshot" })
                    showSaveDialog = false
                }) { Text(L("Simpan", "Save", lang)) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text(L("Batal", "Cancel", lang)) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { AiTaskBanner(state = uiState.aiTaskState, onDismiss = onDismissTask) }

        // Header + Export Bar
        item {
            TradingPanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${uiState.blueprint.eaName}.mq5",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${lines.size} lines • UTF-8 MQL5 • ${uiState.staticAudit.compilationStatus}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (uiState.staticAudit.isStaticPassed) BullishGreen else GoldTertiary
                        )
                    }
                    FilterChip(
                        selected = isEditMode,
                        onClick = { isEditMode = !isEditMode },
                        leadingIcon = {
                            Icon(
                                if (isEditMode) Icons.Default.Visibility else Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(if (isEditMode) L("Preview", "Preview", lang) else L("Edit", "Edit", lang)) }
                    )
                }

                Mq5ExportBar(
                    eaName = uiState.blueprint.eaName,
                    lang = lang,
                    onDownloadSaf = onDownloadSaf,
                    onSaveDownloads = onSaveDownloads,
                    onShareMq5 = onShareMq5
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onShareStrategyReport, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(L("Laporan Strategi", "Strategy Report", lang), maxLines = 1)
                    }
                    OutlinedButton(onClick = onShareAuditReport, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(L("Laporan Audit", "Audit Report", lang), maxLines = 1)
                    }
                }
            }
        }

        // Toolbar: Undo, Redo, Search, Copy, Select All, Save
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onUndo, enabled = uiState.undoStack.isNotEmpty()) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                        }
                        IconButton(onClick = onRedo, enabled = uiState.redoStack.isNotEmpty()) {
                            Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                        }
                        IconButton(onClick = { showSearchBar = !showSearchBar }) {
                            Icon(Icons.Default.Search, contentDescription = "Search Code")
                        }
                        IconButton(onClick = {
                            isEditMode = true
                            textFieldValue = textFieldValue.copy(selection = TextRange(0, textFieldValue.text.length))
                            onNotify(L("Seluruh kode dipilih", "All code selected", lang))
                        }) {
                            Icon(Icons.Default.SelectAll, contentDescription = "Select All")
                        }
                        IconButton(onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("MQL5 Source", uiState.sourceCode))
                            onNotify(L("Source code disalin ke clipboard!", "Source code copied to clipboard!", lang))
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Code")
                        }
                        Button(
                            onClick = { showSaveDialog = true },
                            modifier = Modifier.testTag("editor_save_project_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(L("Simpan", "Save", lang))
                        }
                    }

                    if (showSearchBar) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text(L("Cari di kode ($matchCount ditemukan)", "Search code ($matchCount matches)", lang)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // AI Explain / Fix / Optimize actions
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(onClick = { onAiAction("EXPLAIN") }) {
                            Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("AI Explain")
                        }
                        OutlinedButton(onClick = { onAiAction("FIX") }) {
                            Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("AI Fix Code")
                        }
                        OutlinedButton(onClick = { onAiAction("OPTIMIZE") }) {
                            Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("AI Optimize")
                        }
                    }
                }
            }
        }

        if (uiState.aiExplainOutput.isNotBlank()) {
            item {
                TradingPanelCard(borderColor = CyanSecondary) {
                    Text(L("Penjelasan AI", "AI Code Explanation", lang), style = MaterialTheme.typography.titleSmall, color = CyanSecondary)
                    Text(uiState.aiExplainOutput, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Code Viewport (Editable or Syntax-Highlighted with Line Numbers)
        item {
            Surface(
                color = if (isDarkMode) androidx.compose.ui.graphics.Color(0xFF05080F) else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 380.dp)
            ) {
                if (isEditMode) {
                    BasicTextField(
                        value = textFieldValue,
                        onValueChange = {
                            textFieldValue = it
                            onCodeChange(it.text)
                        },
                        textStyle = TextStyle(
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                            .testTag("mql5_raw_code_editor")
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        lines.forEachIndexed { idx, line ->
                            val isMatch = searchQuery.isNotBlank() && line.contains(searchQuery, ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .then(
                                        if (isMatch) Modifier.background(GoldTertiary.copy(alpha = 0.22f))
                                        else Modifier
                                    )
                            ) {
                                Text(
                                    text = "${idx + 1}".padStart(4, ' '),
                                    style = TextStyle(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    ),
                                    modifier = Modifier.width(38.dp)
                                )
                                Text(
                                    text = highlightMql5Line(line, isDarkMode),
                                    style = TextStyle(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontSize = 12.sp,
                                        lineHeight = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurface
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

@Composable
fun CodeAnalyzerScreen(
    uiState: JarvisUiState,
    lang: String,
    onRunStaticCheck: () -> Unit,
    onRunAiQa: () -> Unit,
    onAiAutoFix: () -> Unit,
    onShareAuditReport: () -> Unit,
    onDismissTask: () -> Unit
) {
    val audit = uiState.staticAudit

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { AiTaskBanner(state = uiState.aiTaskState, onDismiss = onDismissTask) }

        item {
            TradingPanelCard(
                borderColor = if (audit.isStaticPassed) BullishGreen else MaterialTheme.colorScheme.error
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(L("MQL5 Code Analyzer (20 Poin)", "MQL5 Code Analyzer (20 Checks)", lang), style = MaterialTheme.typography.titleMedium)
                    StatusPill(
                        text = "${audit.score}/100",
                        color = if (audit.isStaticPassed) BullishGreen else GoldTertiary
                    )
                }

                Text(
                    text = audit.compilationStatus,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (audit.isStaticPassed) BullishGreen else MaterialTheme.colorScheme.error
                )
                Text(
                    text = L(
                        "Catatan jujur: Pemeriksaan ini adalah validasi statis MQL5 & audit risiko. Kompilasi biner (.ex5) tetap harus dijalankan di MetaEditor MetaTrader 5.",
                        "Honest verification: This performs static MQL5 validation & risk auditing. Binary compilation (.ex5) must still be verified in MetaEditor MT5.",
                        lang
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill("PASS: ${audit.passedCount}", BullishGreen)
                    StatusPill("WARN: ${audit.warningCount}", GoldTertiary)
                    StatusPill("ERR: ${audit.errorCount}", MaterialTheme.colorScheme.error)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRunStaticCheck,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("run_static_analyzer_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(L("Periksa Ulang", "Re-Check", lang), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onAiAutoFix,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("AI Auto Fix", maxLines = 1)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onRunAiQa, modifier = Modifier.weight(1f)) {
                        Text(L("Audit 7-Agent AI", "7-Agent AI Audit", lang), maxLines = 1)
                    }
                    OutlinedButton(onClick = onShareAuditReport, modifier = Modifier.weight(1f)) {
                        Text(L("Ekspor Laporan", "Export Report", lang), maxLines = 1)
                    }
                }
            }
        }

        if (uiState.aiQaReport.isNotBlank()) {
            item {
                TradingPanelCard(borderColor = CyanSecondary) {
                    Text(L("Laporan Audit 7-Agent AI", "7-Agent AI QA Report", lang), style = MaterialTheme.typography.titleSmall, color = CyanSecondary)
                    Text(uiState.aiQaReport, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        items(audit.items) { item ->
            val (icon, color) = when (item.severity) {
                AuditSeverity.PASSED -> Icons.Default.CheckCircle to BullishGreen
                AuditSeverity.WARNING -> Icons.Default.Warning to GoldTertiary
                AuditSeverity.ERROR -> Icons.Default.Error to MaterialTheme.colorScheme.error
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(icon, contentDescription = item.severity.name, tint = color, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("#${item.id} ${item.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(item.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
