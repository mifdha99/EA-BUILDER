package com.example.domain.model

import org.json.JSONArray
import org.json.JSONObject

enum class LogicOperator(val label: String) {
    AND("AND"),
    OR("OR"),
    NOT("NOT"),
    CROSS_ABOVE("CROSS ABOVE"),
    CROSS_BELOW("CROSS BELOW"),
    GREATER_THAN("GREATER THAN"),
    LESS_THAN("LESS THAN"),
    EQUAL("EQUAL"),
    TOUCH("TOUCH"),
    BREAKOUT("BREAKOUT")
}

enum class LotMode(val labelId: String, val labelEn: String) {
    FIXED("Fixed Lot", "Fixed Lot"),
    DYNAMIC_BALANCE("Dynamic Lot (Balance)", "Dynamic Lot (Balance)"),
    RISK_PERCENT("Risk Percentage (%)", "Risk Percentage (%)"),
    SL_BASED("Lot Berdasarkan Stop Loss", "Stop-Loss Based Lot"),
    MONEY_RISK("Lot Berdasarkan Risiko Uang ($)", "Money-Risk Based Lot ($)"),
    ADAPTIVE("Adaptive Lot", "Adaptive Lot"),
    CUSTOM_SEQUENCE("Custom Lot Sequence", "Custom Lot Sequence"),
    RECOVERY_CALC("Recovery Lot Calculation", "Recovery Lot Calculation")
}

enum class EntryMode(val labelId: String, val labelEn: String) {
    SINGLE("Single Entry", "Single Entry"),
    MULTIPLE("Multiple Entries", "Multiple Entries"),
    MULTI_LAYER("Multi-Layer Entry", "Multi-Layer Entry"),
    BUY_ONLY("BUY Only", "BUY Only"),
    SELL_ONLY("SELL Only", "SELL Only"),
    BUY_AND_SELL("BUY & SELL Bersamaan", "Simultaneous BUY & SELL"),
    HEDGING("Hedging", "Hedging"),
    GRID("Grid", "Grid"),
    PENDING_ORDERS("Pending Orders", "Pending Orders"),
    RECOVERY_ENTRIES("Recovery Entries", "Recovery Entries")
}

enum class AccountMode(val label: String) {
    AUTO_DETECT("Auto-Detect (Hedging / Netting)"),
    HEDGING("Hedging Account"),
    NETTING("Netting Account")
}

data class IndicatorSpec(
    val id: String,
    val name: String, // e.g., "EMA", "RSI", "MACD", "Bollinger Bands", "ATR"
    val timeframe: String = "CURRENT", // CURRENT, M1, M5, M15, M30, H1, H4, D1
    val period: Int = 14,
    val secondaryPeriod: Int = 0, // e.g., Slow EMA / Signal / Shift
    val tertiaryPeriod: Int = 0,
    val appliedPrice: String = "PRICE_CLOSE",
    val bufferIndex: Int = 0,
    val shift: Int = 1 // 1 = closed candle (safe), 0 = current candle
)

data class StrategyRule(
    val leftOperand: String,
    val operator: LogicOperator,
    val rightOperand: String,
    val combinator: String = "AND"
)

data class AgentAnalysisStage(
    val stageName: String,
    val agentRole: String,
    val summary: String,
    val warnings: List<String> = emptyList()
)

data class StrategyBlueprint(
    val eaName: String = "JARVIS_ALGO_EA",
    val instrument: String = "XAUUSD",
    val timeframe: String = "M5",
    val secondarySymbols: List<String> = emptyList(),
    val primaryStrategy: String = "Trend Following & EMA Crossover",
    val accountMode: AccountMode = AccountMode.AUTO_DETECT,
    val indicators: List<IndicatorSpec> = listOf(
        IndicatorSpec("ema_fast", "EMA", "CURRENT", 5, shift = 1),
        IndicatorSpec("ema_slow", "EMA", "CURRENT", 13, shift = 1)
    ),
    val buyConditions: List<StrategyRule> = listOf(
        StrategyRule("EMA(5)", LogicOperator.CROSS_ABOVE, "EMA(13)")
    ),
    val sellConditions: List<StrategyRule> = listOf(
        StrategyRule("EMA(5)", LogicOperator.CROSS_BELOW, "EMA(13)")
    ),
    val exitConditions: List<String> = listOf(
        "Hit Take Profit atau Stop Loss",
        "Sinyal pembalikan berlawanan jika mode single exit aktif"
    ),
    val trendFilter: String = "None",
    val volatilityFilter: String = "None",
    val lotMode: LotMode = LotMode.FIXED,
    val fixedLot: Double = 0.10,
    val riskPercent: Double = 1.0,
    val moneyRiskUsd: Double = 25.0,
    val customLotSequence: String = "0.01,0.02,0.03,0.05,0.08",
    val entryMode: EntryMode = EntryMode.MULTIPLE,
    val maxOpenPositions: Int = 5,
    val gridStepPoints: Int = 200,
    val dynamicGridAtrMultiplier: Double = 1.5,
    val tpPoints: Int = 0,
    val slPoints: Int = 0,
    val tpMoneyUsd: Double = 5.0,
    val slMoneyUsd: Double = 10.0,
    val trailingStopPoints: Int = 0,
    val trailingStepPoints: Int = 20,
    val breakEvenPoints: Int = 0,
    val breakEvenLockPoints: Int = 10,
    val partialClosePercent: Double = 0.0,
    val basketTpUsd: Double = 0.0,
    val basketSlUsd: Double = 0.0,
    val equityProtectionPercent: Double = 20.0,
    val recoveryEnabled: Boolean = false,
    val maxRecoveryLayers: Int = 4,
    val recoveryTargetNetUsd: Double = 2.0,
    val maxRecoveryLotCap: Double = 0.50,
    val hedgingEnabled: Boolean = false,
    val maxDrawdownPercent: Double = 15.0,
    val dailyLossLimitUsd: Double = 100.0,
    val dailyProfitTargetUsd: Double = 250.0,
    val maxSpreadPoints: Int = 40,
    val maxSlippagePoints: Int = 15,
    val tradingStartHour: Int = 0,
    val tradingEndHour: Int = 23,
    val minFreeMarginPercent: Double = 150.0,
    val emergencyStopEnabled: Boolean = true,
    val magicNumber: Int = 202611,
    val logicConflictsFound: List<String> = emptyList(),
    val riskAuditNotes: List<String> = listOf(
        "Tidak ada strategi yang menjamin profit. Selalu uji di akun Demo & Strategy Tester MT5."
    ),
    val agentStages: List<AgentAnalysisStage> = emptyList()
) {
    fun toJson(): String {
        val root = JSONObject()
        root.put("eaName", eaName)
        root.put("instrument", instrument)
        root.put("timeframe", timeframe)
        root.put("secondarySymbols", JSONArray(secondarySymbols))
        root.put("primaryStrategy", primaryStrategy)
        root.put("accountMode", accountMode.name)

        val indArr = JSONArray()
        indicators.forEach { ind ->
            indArr.put(JSONObject().apply {
                put("id", ind.id)
                put("name", ind.name)
                put("timeframe", ind.timeframe)
                put("period", ind.period)
                put("secondaryPeriod", ind.secondaryPeriod)
                put("tertiaryPeriod", ind.tertiaryPeriod)
                put("appliedPrice", ind.appliedPrice)
                put("bufferIndex", ind.bufferIndex)
                put("shift", ind.shift)
            })
        }
        root.put("indicators", indArr)

        fun rulesToArr(list: List<StrategyRule>): JSONArray {
            val arr = JSONArray()
            list.forEach { r ->
                arr.put(JSONObject().apply {
                    put("leftOperand", r.leftOperand)
                    put("operator", r.operator.name)
                    put("rightOperand", r.rightOperand)
                    put("combinator", r.combinator)
                })
            }
            return arr
        }
        root.put("buyConditions", rulesToArr(buyConditions))
        root.put("sellConditions", rulesToArr(sellConditions))
        root.put("exitConditions", JSONArray(exitConditions))
        root.put("trendFilter", trendFilter)
        root.put("volatilityFilter", volatilityFilter)
        root.put("lotMode", lotMode.name)
        root.put("fixedLot", fixedLot)
        root.put("riskPercent", riskPercent)
        root.put("moneyRiskUsd", moneyRiskUsd)
        root.put("customLotSequence", customLotSequence)
        root.put("entryMode", entryMode.name)
        root.put("maxOpenPositions", maxOpenPositions)
        root.put("gridStepPoints", gridStepPoints)
        root.put("dynamicGridAtrMultiplier", dynamicGridAtrMultiplier)
        root.put("tpPoints", tpPoints)
        root.put("slPoints", slPoints)
        root.put("tpMoneyUsd", tpMoneyUsd)
        root.put("slMoneyUsd", slMoneyUsd)
        root.put("trailingStopPoints", trailingStopPoints)
        root.put("trailingStepPoints", trailingStepPoints)
        root.put("breakEvenPoints", breakEvenPoints)
        root.put("breakEvenLockPoints", breakEvenLockPoints)
        root.put("partialClosePercent", partialClosePercent)
        root.put("basketTpUsd", basketTpUsd)
        root.put("basketSlUsd", basketSlUsd)
        root.put("equityProtectionPercent", equityProtectionPercent)
        root.put("recoveryEnabled", recoveryEnabled)
        root.put("maxRecoveryLayers", maxRecoveryLayers)
        root.put("recoveryTargetNetUsd", recoveryTargetNetUsd)
        root.put("maxRecoveryLotCap", maxRecoveryLotCap)
        root.put("hedgingEnabled", hedgingEnabled)
        root.put("maxDrawdownPercent", maxDrawdownPercent)
        root.put("dailyLossLimitUsd", dailyLossLimitUsd)
        root.put("dailyProfitTargetUsd", dailyProfitTargetUsd)
        root.put("maxSpreadPoints", maxSpreadPoints)
        root.put("maxSlippagePoints", maxSlippagePoints)
        root.put("tradingStartHour", tradingStartHour)
        root.put("tradingEndHour", tradingEndHour)
        root.put("minFreeMarginPercent", minFreeMarginPercent)
        root.put("emergencyStopEnabled", emergencyStopEnabled)
        root.put("magicNumber", magicNumber)
        root.put("logicConflictsFound", JSONArray(logicConflictsFound))
        root.put("riskAuditNotes", JSONArray(riskAuditNotes))

        val stageArr = JSONArray()
        agentStages.forEach { st ->
            stageArr.put(JSONObject().apply {
                put("stageName", st.stageName)
                put("agentRole", st.agentRole)
                put("summary", st.summary)
                put("warnings", JSONArray(st.warnings))
            })
        }
        root.put("agentStages", stageArr)
        return root.toString(2)
    }

    fun toMarkdownReport(): String = buildString {
        appendLine("# STRATEGY BLUEPRINT: $eaName")
        appendLine("- Instrument: $instrument | Timeframe: $timeframe")
        if (secondarySymbols.isNotEmpty()) {
            appendLine("- Secondary Symbols: ${secondarySymbols.joinToString(", ")}")
        }
        appendLine("- Primary Strategy: $primaryStrategy")
        appendLine("- Account Mode: ${accountMode.label}")
        appendLine("- Magic Number: $magicNumber")
        appendLine()
        appendLine("## Indicators")
        indicators.forEach {
            appendLine("- ${it.name} (Period=${it.period}, TF=${it.timeframe}, Buffer=${it.bufferIndex}, Shift=${it.shift})")
        }
        appendLine()
        appendLine("## BUY Conditions")
        buyConditions.forEach {
            appendLine("- ${it.leftOperand} ${it.operator.label} ${it.rightOperand} (${it.combinator})")
        }
        appendLine()
        appendLine("## SELL Conditions")
        sellConditions.forEach {
            appendLine("- ${it.leftOperand} ${it.operator.label} ${it.rightOperand} (${it.combinator})")
        }
        appendLine()
        appendLine("## EXIT & Position Management")
        appendLine("- Lot Mode: ${lotMode.labelEn} | Fixed Lot: $fixedLot | Risk%: $riskPercent | MoneyRisk: $$moneyRiskUsd")
        appendLine("- Entry Mode: ${entryMode.labelEn} | Max Positions: $maxOpenPositions")
        appendLine("- SL Points: $slPoints | TP Points: $tpPoints | SL Money: $$slMoneyUsd | TP Money: $$tpMoneyUsd")
        appendLine("- Trailing Stop: $trailingStopPoints pts | Break Even: $breakEvenPoints pts | Partial Close: $partialClosePercent%")
        appendLine("- Basket TP: $$basketTpUsd | Basket SL: $$basketSlUsd | Equity Protection: $equityProtectionPercent%")
        appendLine("- Recovery Enabled: $recoveryEnabled (MaxLayers=$maxRecoveryLayers, TargetNet=$$recoveryTargetNetUsd, MaxLotCap=$maxRecoveryLotCap)")
        appendLine("- Hedging Enabled: $hedgingEnabled")
        appendLine()
        appendLine("## Risk Management")
        appendLine("- Max Drawdown: $maxDrawdownPercent% | Daily Loss Limit: $$dailyLossLimitUsd | Daily Profit Target: $$dailyProfitTargetUsd")
        appendLine("- Max Spread: $maxSpreadPoints pts | Max Slippage: $maxSlippagePoints pts | Session: $tradingStartHour:00-$tradingEndHour:00")
        appendLine("- Min Free Margin: $minFreeMarginPercent% | Emergency Stop: $emergencyStopEnabled")
        if (riskAuditNotes.isNotEmpty()) {
            appendLine()
            appendLine("## Risk Audit Notes")
            riskAuditNotes.forEach { appendLine("- $it") }
        }
    }

    companion object {
        fun fromJson(jsonStr: String): StrategyBlueprint {
            if (jsonStr.isBlank()) return StrategyBlueprint()
            return try {
                val obj = JSONObject(jsonStr)
                val secSymbols = mutableListOf<String>()
                obj.optJSONArray("secondarySymbols")?.let { arr ->
                    for (i in 0 until arr.length()) secSymbols.add(arr.getString(i))
                }
                val inds = mutableListOf<IndicatorSpec>()
                obj.optJSONArray("indicators")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        inds.add(
                            IndicatorSpec(
                                id = o.optString("id", "ind_$i"),
                                name = o.optString("name", "EMA"),
                                timeframe = o.optString("timeframe", "CURRENT"),
                                period = o.optInt("period", 14),
                                secondaryPeriod = o.optInt("secondaryPeriod", 0),
                                tertiaryPeriod = o.optInt("tertiaryPeriod", 0),
                                appliedPrice = o.optString("appliedPrice", "PRICE_CLOSE"),
                                bufferIndex = o.optInt("bufferIndex", 0),
                                shift = o.optInt("shift", 1)
                            )
                        )
                    }
                }
                fun parseRules(arr: JSONArray?): List<StrategyRule> {
                    val out = mutableListOf<StrategyRule>()
                    if (arr == null) return out
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val opName = o.optString("operator", LogicOperator.CROSS_ABOVE.name)
                        val op = LogicOperator.entries.firstOrNull { it.name == opName } ?: LogicOperator.CROSS_ABOVE
                        out.add(
                            StrategyRule(
                                leftOperand = o.optString("leftOperand", ""),
                                operator = op,
                                rightOperand = o.optString("rightOperand", ""),
                                combinator = o.optString("combinator", "AND")
                            )
                        )
                    }
                    return out
                }
                val exits = mutableListOf<String>()
                obj.optJSONArray("exitConditions")?.let { arr ->
                    for (i in 0 until arr.length()) exits.add(arr.getString(i))
                }
                val conflicts = mutableListOf<String>()
                obj.optJSONArray("logicConflictsFound")?.let { arr ->
                    for (i in 0 until arr.length()) conflicts.add(arr.getString(i))
                }
                val riskNotes = mutableListOf<String>()
                obj.optJSONArray("riskAuditNotes")?.let { arr ->
                    for (i in 0 until arr.length()) riskNotes.add(arr.getString(i))
                }
                val stages = mutableListOf<AgentAnalysisStage>()
                obj.optJSONArray("agentStages")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val warns = mutableListOf<String>()
                        o.optJSONArray("warnings")?.let { wa ->
                            for (j in 0 until wa.length()) warns.add(wa.getString(j))
                        }
                        stages.add(
                            AgentAnalysisStage(
                                stageName = o.optString("stageName"),
                                agentRole = o.optString("agentRole"),
                                summary = o.optString("summary"),
                                warnings = warns
                            )
                        )
                    }
                }
                StrategyBlueprint(
                    eaName = obj.optString("eaName", "JARVIS_ALGO_EA"),
                    instrument = obj.optString("instrument", "XAUUSD"),
                    timeframe = obj.optString("timeframe", "M5"),
                    secondarySymbols = secSymbols,
                    primaryStrategy = obj.optString("primaryStrategy", "Custom Algorithmic Strategy"),
                    accountMode = AccountMode.entries.firstOrNull { it.name == obj.optString("accountMode") } ?: AccountMode.AUTO_DETECT,
                    indicators = inds,
                    buyConditions = parseRules(obj.optJSONArray("buyConditions")),
                    sellConditions = parseRules(obj.optJSONArray("sellConditions")),
                    exitConditions = exits,
                    trendFilter = obj.optString("trendFilter", "None"),
                    volatilityFilter = obj.optString("volatilityFilter", "None"),
                    lotMode = LotMode.entries.firstOrNull { it.name == obj.optString("lotMode") } ?: LotMode.FIXED,
                    fixedLot = obj.optDouble("fixedLot", 0.10),
                    riskPercent = obj.optDouble("riskPercent", 1.0),
                    moneyRiskUsd = obj.optDouble("moneyRiskUsd", 25.0),
                    customLotSequence = obj.optString("customLotSequence", "0.01,0.02,0.03"),
                    entryMode = EntryMode.entries.firstOrNull { it.name == obj.optString("entryMode") } ?: EntryMode.MULTIPLE,
                    maxOpenPositions = obj.optInt("maxOpenPositions", 5),
                    gridStepPoints = obj.optInt("gridStepPoints", 200),
                    dynamicGridAtrMultiplier = obj.optDouble("dynamicGridAtrMultiplier", 1.5),
                    tpPoints = obj.optInt("tpPoints", 0),
                    slPoints = obj.optInt("slPoints", 0),
                    tpMoneyUsd = obj.optDouble("tpMoneyUsd", 5.0),
                    slMoneyUsd = obj.optDouble("slMoneyUsd", 10.0),
                    trailingStopPoints = obj.optInt("trailingStopPoints", 0),
                    trailingStepPoints = obj.optInt("trailingStepPoints", 20),
                    breakEvenPoints = obj.optInt("breakEvenPoints", 0),
                    breakEvenLockPoints = obj.optInt("breakEvenLockPoints", 10),
                    partialClosePercent = obj.optDouble("partialClosePercent", 0.0),
                    basketTpUsd = obj.optDouble("basketTpUsd", 0.0),
                    basketSlUsd = obj.optDouble("basketSlUsd", 0.0),
                    equityProtectionPercent = obj.optDouble("equityProtectionPercent", 20.0),
                    recoveryEnabled = obj.optBoolean("recoveryEnabled", false),
                    maxRecoveryLayers = obj.optInt("maxRecoveryLayers", 4),
                    recoveryTargetNetUsd = obj.optDouble("recoveryTargetNetUsd", 2.0),
                    maxRecoveryLotCap = obj.optDouble("maxRecoveryLotCap", 0.50),
                    hedgingEnabled = obj.optBoolean("hedgingEnabled", false),
                    maxDrawdownPercent = obj.optDouble("maxDrawdownPercent", 15.0),
                    dailyLossLimitUsd = obj.optDouble("dailyLossLimitUsd", 100.0),
                    dailyProfitTargetUsd = obj.optDouble("dailyProfitTargetUsd", 250.0),
                    maxSpreadPoints = obj.optInt("maxSpreadPoints", 40),
                    maxSlippagePoints = obj.optInt("maxSlippagePoints", 15),
                    tradingStartHour = obj.optInt("tradingStartHour", 0),
                    tradingEndHour = obj.optInt("tradingEndHour", 23),
                    minFreeMarginPercent = obj.optDouble("minFreeMarginPercent", 150.0),
                    emergencyStopEnabled = obj.optBoolean("emergencyStopEnabled", true),
                    magicNumber = obj.optInt("magicNumber", 202611),
                    logicConflictsFound = conflicts,
                    riskAuditNotes = riskNotes,
                    agentStages = stages
                )
            } catch (_: Exception) {
                StrategyBlueprint()
            }
        }
    }
}
