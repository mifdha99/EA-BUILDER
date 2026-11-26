package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BullishGreen
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.GoldTertiary
import com.example.ui.viewmodel.AiTaskState

fun L(idText: String, enText: String, lang: String): String = if (lang == "en") enText else idText

@Composable
fun TradingPanelCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun AiTaskBanner(state: AiTaskState, onDismiss: () -> Unit) {
    when (state) {
        AiTaskState.Idle -> Unit
        is AiTaskState.Loading -> {
            TradingPanelCard(borderColor = CyanSecondary) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = CyanSecondary
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(state.statusMessage, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        is AiTaskState.Streaming -> {
            TradingPanelCard(borderColor = MaterialTheme.colorScheme.primary) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Streaming MQL5 (${state.partialCode.lines().size} lines)...",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
        is AiTaskState.Success -> {
            TradingPanelCard(borderColor = BullishGreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BullishGreen)
                        Spacer(Modifier.width(8.dp))
                        Text(state.message, style = MaterialTheme.typography.bodyMedium)
                    }
                    OutlinedButton(onClick = onDismiss) { Text("OK") }
                }
            }
        }
        is AiTaskState.Error -> {
            TradingPanelCard(borderColor = MaterialTheme.colorScheme.error) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(8.dp))
                        Text(state.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    }
                    OutlinedButton(onClick = onDismiss) { Text("OK") }
                }
            }
        }
    }
}

@Composable
fun Mq5ExportBar(
    eaName: String,
    lang: String,
    onDownloadSaf: () -> Unit,
    onSaveDownloads: () -> Unit,
    onShareMq5: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onSaveDownloads,
            modifier = Modifier
                .weight(1f)
                .testTag("export_mq5_downloads_button"),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(L("Simpan .MQ5", "Save .MQ5", lang), maxLines = 1)
        }
        OutlinedButton(
            onClick = onDownloadSaf,
            modifier = Modifier
                .weight(1f)
                .testTag("export_mq5_picker_button")
        ) {
            Text(L("Pilih Folder", "Save As...", lang), maxLines = 1)
        }
        OutlinedButton(
            onClick = onShareMq5,
            modifier = Modifier.testTag("share_mq5_button")
        ) {
            Icon(Icons.Default.Share, contentDescription = L("Bagikan $eaName.mq5", "Share $eaName.mq5", lang), modifier = Modifier.size(18.dp))
        }
    }
}

fun highlightMql5Line(line: String, isDark: Boolean): AnnotatedString {
    val commentColor = if (isDark) Color(0xFF64748B) else Color(0xFF64748B)
    val directiveColor = if (isDark) GoldTertiary else Color(0xFFB45309)
    val keywordColor = if (isDark) CyanSecondary else Color(0xFF0369A1)
    val mqlBuiltInColor = if (isDark) Color(0xFF00E5A3) else Color(0xFF047857)
    val stringColor = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C)

    return buildAnnotatedString {
        append(line)
        val trimmed = line.trimStart()
        if (trimmed.startsWith("//")) {
            addStyle(SpanStyle(color = commentColor), 0, line.length)
            return@buildAnnotatedString
        }
        if (trimmed.startsWith("#")) {
            addStyle(SpanStyle(color = directiveColor, fontWeight = FontWeight.SemiBold), 0, line.length)
            return@buildAnnotatedString
        }
        val keywords = Regex("\\b(input|group|enum|void|int|double|bool|ulong|long|datetime|string|if|else|for|while|return|continue|break|class|struct|true|false)\\b")
        keywords.findAll(line).forEach { m ->
            addStyle(SpanStyle(color = keywordColor, fontWeight = FontWeight.SemiBold), m.range.first, m.range.last + 1)
        }
        val builtins = Regex("\\b(CTrade|OnInit|OnDeinit|OnTick|OnTimer|OnTradeTransaction|CopyBuffer|CopyRates|ArraySetAsSeries|IndicatorRelease|PositionGetTicket|PositionsTotal|OrdersTotal|HistorySelect|NormalizeDouble|SymbolInfoDouble|SymbolInfoInteger|AccountInfoDouble|AccountInfoInteger|iMA|iRSI|iMACD|iStochastic|iBands|iATR|iADX|iCCI|iIchimoku|iSAR|iAlligator|iAO|iMomentum|iWPR|iOBV|iMFI|iFractals|iEnvelopes|iCustom|Print)\\b")
        builtins.findAll(line).forEach { m ->
            addStyle(SpanStyle(color = mqlBuiltInColor), m.range.first, m.range.last + 1)
        }
        val strings = Regex("\"[^\"]*\"")
        strings.findAll(line).forEach { m ->
            addStyle(SpanStyle(color = stringColor), m.range.first, m.range.last + 1)
        }
    }
}
