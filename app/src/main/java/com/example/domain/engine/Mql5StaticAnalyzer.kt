package com.example.domain.engine

enum class AuditSeverity { PASSED, WARNING, ERROR }

data class AuditCheckItem(
    val id: Int,
    val title: String,
    val severity: AuditSeverity,
    val detail: String
)

data class StaticAuditResult(
    val compilationStatus: String,
    val passedCount: Int,
    val warningCount: Int,
    val errorCount: Int,
    val score: Int,
    val items: List<AuditCheckItem>
) {
    val isStaticPassed: Boolean get() = errorCount == 0

    fun toMarkdownReport(eaName: String): String = buildString {
        appendLine("# MQL5 STATIC CODE AUDIT REPORT: $eaName")
        appendLine("Status: $compilationStatus")
        appendLine("Quality Score: $score/100 | Passed: $passedCount | Warnings: $warningCount | Errors: $errorCount")
        appendLine()
        items.forEach { item ->
            appendLine("[${item.severity.name}] #${item.id} ${item.title}: ${item.detail}")
        }
    }
}

object Mql5StaticAnalyzer {

    const val STATUS_PASSED = "STATIC VALIDATION PASSED. COMPILATION NOT YET VERIFIED."
    const val STATUS_ISSUES = "STATIC ISSUES DETECTED. COMPILATION NOT YET VERIFIED."

    fun analyze(code: String): StaticAuditResult {
        val trimmed = code.trim()
        val items = mutableListOf<AuditCheckItem>()

        if (trimmed.isEmpty()) {
            return StaticAuditResult(
                compilationStatus = STATUS_ISSUES,
                passedCount = 0,
                warningCount = 0,
                errorCount = 1,
                score = 0,
                items = listOf(
                    AuditCheckItem(1, "Source Code Empty", AuditSeverity.ERROR, "Kode sumber .mq5 kosong.")
                )
            )
        }

        // 1. MQL5 Syntax & #property strict
        val hasStrict = trimmed.contains("#property strict")
        val hasOnTickOrTimer = trimmed.contains("void OnTick") || trimmed.contains("void OnTimer")
        items += if (hasStrict && hasOnTickOrTimer) {
            AuditCheckItem(1, "Sintaks MQL5 & #property strict", AuditSeverity.PASSED, "Memiliki #property strict dan event handler eksekusi.")
        } else {
            AuditCheckItem(1, "Sintaks MQL5 & #property strict", AuditSeverity.ERROR, "Wajib memiliki #property strict serta OnTick() atau OnTimer().")
        }

        // 2. Variable & Input Declarations
        val hasInputs = trimmed.contains("input ")
        items += if (hasInputs) {
            AuditCheckItem(2, "Deklarasi Variabel & Input", AuditSeverity.PASSED, "Parameter input terdefinisi untuk tab Inputs MT5.")
        } else {
            AuditCheckItem(2, "Deklarasi Variabel & Input", AuditSeverity.WARNING, "Tidak ada parameter 'input' yang dapat diubah di MT5.")
        }

        // 3. Data Types
        val codeWithoutComments = trimmed.lines().joinToString("\n") { line ->
            val idx = line.indexOf("//")
            if (idx >= 0) line.substring(0, idx) else line
        }
        val usesUntypedOrBad = Regex("\\b(var|let)\\s+[A-Za-z_]|\\bfunction\\s+[A-Za-z_]").containsMatchIn(codeWithoutComments)
        items += if (!usesUntypedOrBad) {
            AuditCheckItem(3, "Tipe Data MQL5", AuditSeverity.PASSED, "Tidak ditemukan kata kunci non-MQL5 (JS/TS).")
        } else {
            AuditCheckItem(3, "Tipe Data MQL5", AuditSeverity.ERROR, "Ditemukan sintaks non-MQL5 seperti var/let/function.")
        }

        // 4. Forbidden MQL4 or fictitious functions
        val mql4Patterns = listOf(
            "OrdersTotal()" to "OrdersTotal() di MQL5 hanya untuk pending order; gunakan PositionsTotal() untuk posisi aktif",
            "OrderSelect(" to "OrderSelect() adalah fungsi MQL4; gunakan PositionGetTicket() di MQL5",
            "OP_BUY" to "OP_BUY adalah konstanta MQL4; gunakan ORDER_TYPE_BUY / POSITION_TYPE_BUY",
            "OP_SELL" to "OP_SELL adalah konstanta MQL4; gunakan ORDER_TYPE_SELL / POSITION_TYPE_SELL",
            "MODE_TRADES" to "MODE_TRADES tidak berlaku di MQL5",
            "RefreshRates()" to "RefreshRates() adalah fungsi MQL4",
            "iVWAP(" to "iVWAP() bukan fungsi bawaan MQL5; wajib hitung manual via CopyRates"
        )
        val foundMql4 = mql4Patterns.filter { (token, _) ->
            if (token == "OrdersTotal()") {
                trimmed.contains("OrdersTotal()") && !trimmed.contains("PositionsTotal()")
            } else {
                trimmed.contains(token)
            }
        }
        items += if (foundMql4.isEmpty()) {
            AuditCheckItem(4, "Kompatibilitas Fungsi MQL5 Native", AuditSeverity.PASSED, "Bebas dari fungsi MQL4 usang atau fungsi fiktif.")
        } else {
            AuditCheckItem(4, "Kompatibilitas Fungsi MQL5 Native", AuditSeverity.ERROR, foundMql4.joinToString("; ") { it.second })
        }

        // 5. CTrade usage
        val hasTradeInclude = trimmed.contains("#include <Trade\\Trade.mqh>") || trimmed.contains("#include <Trade/Trade.mqh>")
        val hasCTrade = trimmed.contains("CTrade")
        items += if (hasTradeInclude && hasCTrade) {
            AuditCheckItem(5, "Penggunaan CTrade", AuditSeverity.PASSED, "Menggunakan <Trade\\Trade.mqh> dan instance CTrade.")
        } else {
            AuditCheckItem(5, "Penggunaan CTrade", AuditSeverity.ERROR, "Wajib menyertakan #include <Trade\\Trade.mqh> dan CTrade.")
        }

        // 6. Indicator Handle check
        val usesIndicators = Regex("\\bi(MA|RSI|MACD|Stochastic|Bands|ATR|ADX|CCI|Ichimoku|SAR|Alligator|AO|Momentum|WPR|OBV|MFI|Fractals|Envelopes|Custom)\\s*\\(").containsMatchIn(trimmed)
        val checksInvalidHandle = trimmed.contains("INVALID_HANDLE")
        items += if (!usesIndicators || checksInvalidHandle) {
            AuditCheckItem(6, "Indicator Handle Validation", AuditSeverity.PASSED, if (usesIndicators) "Handle indikator divalidasi dengan INVALID_HANDLE." else "Strategi Price Action tanpa handle indikator eksternal.")
        } else {
            AuditCheckItem(6, "Indicator Handle Validation", AuditSeverity.ERROR, "Handle indikator harus dicek terhadap INVALID_HANDLE di OnInit().")
        }

        // 7. CopyBuffer & ArraySetAsSeries
        val usesCopyBuffer = trimmed.contains("CopyBuffer(")
        val usesSeries = trimmed.contains("ArraySetAsSeries(")
        items += if (!usesIndicators || (usesCopyBuffer && usesSeries)) {
            AuditCheckItem(7, "CopyBuffer & ArraySetAsSeries", AuditSeverity.PASSED, if (usesIndicators) "CopyBuffer() dipasangkan dengan ArraySetAsSeries(..., true)." else "Tidak memerlukan CopyBuffer.")
        } else {
            AuditCheckItem(7, "CopyBuffer & ArraySetAsSeries", AuditSeverity.WARNING, "Pastikan CopyBuffer disertai ArraySetAsSeries(..., true) agar indeks [0]/[1] akurat.")
        }

        // 8. Array & Indexing
        val hasDangerousZero = trimmed.contains("CopyBuffer(") && !trimmed.contains("< ") && !trimmed.contains("<= 0")
        items += if (!hasDangerousZero) {
            AuditCheckItem(8, "Keamanan Array & Indexing", AuditSeverity.PASSED, "Pemeriksaan jumlah data hasil CopyBuffer/CopyRates tersedia.")
        } else {
            AuditCheckItem(8, "Keamanan Array & Indexing", AuditSeverity.WARNING, "Selalu cek nilai kembalian CopyBuffer(...) >= jumlah bar yang dibaca.")
        }

        // 9. Lot Calculation & Volume Step Normalization
        val hasVolumeValidation = trimmed.contains("SYMBOL_VOLUME_MIN") && trimmed.contains("SYMBOL_VOLUME_STEP")
        items += if (hasVolumeValidation) {
            AuditCheckItem(9, "Perhitungan & Validasi Lot", AuditSeverity.PASSED, "Volume dinormalisasi terhadap SYMBOL_VOLUME_MIN, MAX, dan STEP.")
        } else {
            AuditCheckItem(9, "Perhitungan & Validasi Lot", AuditSeverity.ERROR, "Perhitungan lot wajib memvalidasi SYMBOL_VOLUME_MIN dan SYMBOL_VOLUME_STEP.")
        }

        // 10. Price Normalization
        val hasNormalizeDouble = trimmed.contains("NormalizeDouble")
        items += if (hasNormalizeDouble) {
            AuditCheckItem(10, "Normalisasi Harga (_Digits)", AuditSeverity.PASSED, "Menggunakan NormalizeDouble(..., _Digits).")
        } else {
            AuditCheckItem(10, "Normalisasi Harga (_Digits)", AuditSeverity.WARNING, "Disarankan menormalisasi SL/TP dengan NormalizeDouble(..., _Digits).")
        }

        // 11. Stop Loss & Stops Level
        val hasStopsLevel = trimmed.contains("SYMBOL_TRADE_STOPS_LEVEL")
        items += if (hasStopsLevel) {
            AuditCheckItem(11, "Validasi Stop Loss & Stops Level", AuditSeverity.PASSED, "Memeriksa jarak minimum broker via SYMBOL_TRADE_STOPS_LEVEL.")
        } else {
            AuditCheckItem(11, "Validasi Stop Loss & Stops Level", AuditSeverity.WARNING, "Belum memeriksa SYMBOL_TRADE_STOPS_LEVEL broker.")
        }

        // 12. Take Profit Validation
        val hasTpLogic = trimmed.contains("tp") || trimmed.contains("TP") || trimmed.contains("TakeProfit")
        items += if (hasTpLogic) {
            AuditCheckItem(12, "Logika Take Profit", AuditSeverity.PASSED, "Mekanisme Take Profit (poin/uang/basket) terdefinisi.")
        } else {
            AuditCheckItem(12, "Logika Take Profit", AuditSeverity.WARNING, "Tidak ditemukan parameter Take Profit eksplisit.")
        }

        // 13. Duplicate Orders Protection
        val hasNewBarOrPosCap = trimmed.contains("IsNewBar") || trimmed.contains("PositionsTotal()")
        items += if (hasNewBarOrPosCap) {
            AuditCheckItem(13, "Proteksi Duplicate Order", AuditSeverity.PASSED, "Menggunakan kontrol bar baru / batas posisi aktif.")
        } else {
            AuditCheckItem(13, "Proteksi Duplicate Order", AuditSeverity.ERROR, "Rentan membuka order ganda setiap tick tanpa proteksi bar/posisi.")
        }

        // 14. Infinite Trading Guard
        val hasInfiniteWhile = Regex("while\\s*\\(\\s*true\\s*\\)").containsMatchIn(trimmed)
        items += if (!hasInfiniteWhile) {
            AuditCheckItem(14, "Proteksi Infinite Trading Loop", AuditSeverity.PASSED, "Tidak ditemukan loop tak terbatas while(true).")
        } else {
            AuditCheckItem(14, "Proteksi Infinite Trading Loop", AuditSeverity.ERROR, "Ditemukan while(true) yang berpotensi memicu hang/infinite trading.")
        }

        // 15. Re-entry / Cooldown Protection
        val hasMaxPosCheck = trimmed.contains("InpMaxPositions") || trimmed.contains("MaxPositions") || trimmed.contains("maxPos")
        items += if (hasMaxPosCheck) {
            AuditCheckItem(15, "Kontrol Entry Berulang", AuditSeverity.PASSED, "Batas maksimum posisi terbuka diterapkan.")
        } else {
            AuditCheckItem(15, "Kontrol Entry Berulang", AuditSeverity.WARNING, "Disarankan menambahkan batas maksimum posisi (InpMaxPositions).")
        }

        // 16. Magic Number Filtering
        val hasMagicFilter = trimmed.contains("POSITION_MAGIC") && trimmed.contains("SetExpertMagicNumber")
        items += if (hasMagicFilter) {
            AuditCheckItem(16, "Identifikasi Magic Number", AuditSeverity.PASSED, "SetExpertMagicNumber dan filter POSITION_MAGIC aktif.")
        } else {
            AuditCheckItem(16, "Identifikasi Magic Number", AuditSeverity.ERROR, "EA wajib memakai SetExpertMagicNumber dan memfilter POSITION_MAGIC.")
        }

        // 17. Hedging vs Netting Account Check
        val hasMarginModeCheck = trimmed.contains("ACCOUNT_MARGIN_MODE")
        items += if (hasMarginModeCheck) {
            AuditCheckItem(17, "Verifikasi Hedging vs Netting", AuditSeverity.PASSED, "Memeriksa ACCOUNT_MARGIN_MODE untuk kompatibilitas Hedging/Netting.")
        } else {
            AuditCheckItem(17, "Verifikasi Hedging vs Netting", AuditSeverity.WARNING, "Belum memeriksa ACCOUNT_MARGIN_MODE akun MT5.")
        }

        // 18. Memory & Handle Management (OnDeinit + IndicatorRelease)
        val hasOnDeinit = trimmed.contains("void OnDeinit")
        val hasRelease = trimmed.contains("IndicatorRelease(")
        items += if (hasOnDeinit && (!usesIndicators || hasRelease)) {
            AuditCheckItem(18, "Manajemen Memori & Handle", AuditSeverity.PASSED, "OnDeinit() melepaskan seluruh resource/handle indikator.")
        } else {
            AuditCheckItem(18, "Manajemen Memori & Handle", AuditSeverity.ERROR, "OnDeinit() wajib memanggil IndicatorRelease() untuk mencegah kebocoran memori.")
        }

        // 19. Error Handling & Spread/Margin Validation
        val hasErrorHandling = trimmed.contains("ResultRetcode") || trimmed.contains("GetLastError")
        val hasSpreadOrMargin = trimmed.contains("SYMBOL_SPREAD") && trimmed.contains("ACCOUNT_MARGIN_FREE")
        items += if (hasErrorHandling && hasSpreadOrMargin) {
            AuditCheckItem(19, "Error Handling, Spread & Free Margin", AuditSeverity.PASSED, "Validasi spread, free margin, dan retcode transaksi lengkap.")
        } else {
            AuditCheckItem(19, "Error Handling, Spread & Free Margin", AuditSeverity.WARNING, "Lengkapi cek ResultRetcode(), SYMBOL_SPREAD, dan ACCOUNT_MARGIN_FREE.")
        }

        // 20. Strategy Conflict & Unbounded Risk Audit
        val hasMartingaleMult = Regex("\\*\\s*[2-9](\\.\\d+)?").containsMatchIn(trimmed)
        val hasDrawdownOrCap = trimmed.contains("MaxDrawdown") || trimmed.contains("MaxRecoveryLot") || trimmed.contains("EquityProtection")
        items += if (!hasMartingaleMult || hasDrawdownOrCap) {
            AuditCheckItem(20, "Audit Konflik Strategi & Risiko", AuditSeverity.PASSED, "Batas risiko/drawdown dan proteksi konflik strategi terverifikasi.")
        } else {
            AuditCheckItem(20, "Audit Konflik Strategi & Risiko", AuditSeverity.WARNING, "Penggandaan lot terdeteksi; pastikan MaxDrawdown dan MaxLotCap aktif.")
        }

        val passed = items.count { it.severity == AuditSeverity.PASSED }
        val warnings = items.count { it.severity == AuditSeverity.WARNING }
        val errors = items.count { it.severity == AuditSeverity.ERROR }
        val score = ((passed * 5) + (warnings * 2)).coerceIn(0, 100)

        return StaticAuditResult(
            compilationStatus = if (errors == 0) STATUS_PASSED else STATUS_ISSUES,
            passedCount = passed,
            warningCount = warnings,
            errorCount = errors,
            score = score,
            items = items
        )
    }
}
