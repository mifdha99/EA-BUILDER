package com.example.data.ai

import android.util.Log
import com.example.domain.engine.DeterministicMql5Generator
import com.example.domain.engine.Mql5StaticAnalyzer
import com.example.domain.knowledge.StrategyKnowledgeBase
import com.example.domain.model.AccountMode
import com.example.domain.model.AgentAnalysisStage
import com.example.domain.model.EntryMode
import com.example.domain.model.IndicatorSpec
import com.example.domain.model.LogicOperator
import com.example.domain.model.LotMode
import com.example.domain.model.StrategyBlueprint
import com.example.domain.model.StrategyRule
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "JarvisAiRepo"

sealed interface AiConnectionStatus {
    data object Checking : AiConnectionStatus
    data class Connected(val modelName: String) : AiConnectionStatus
    data class Error(val message: String) : AiConnectionStatus
}

class JarvisAiRepository {

    private fun getModel(modelName: String) = Firebase.ai.generativeModel(modelName = modelName)

    private val blueprintSchema = Schema.obj(
        properties = mapOf(
            "eaName" to Schema.string("Valid MQL5 EA identifier using letters, numbers, underscores"),
            "instrument" to Schema.string("Primary trading symbol e.g. XAUUSD, EURUSD, MULTI"),
            "timeframe" to Schema.string("Primary timeframe: M1, M5, M15, M30, H1, H4, D1"),
            "primaryStrategy" to Schema.string("Main trading strategy name"),
            "accountMode" to Schema.enumeration(listOf("AUTO_DETECT", "HEDGING", "NETTING")),
            "indicators" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "id" to Schema.string(),
                        "name" to Schema.string("EMA, SMA, WMA, RSI, MACD, Stochastic, Bollinger Bands, ATR, ADX, CCI, Ichimoku, Parabolic SAR, Momentum"),
                        "timeframe" to Schema.string("CURRENT or M1/M5/M15/H1/H4/D1"),
                        "period" to Schema.integer(),
                        "secondaryPeriod" to Schema.integer(),
                        "bufferIndex" to Schema.integer(),
                        "shift" to Schema.integer()
                    )
                )
            ),
            "buyConditions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "leftOperand" to Schema.string(),
                        "operator" to Schema.enumeration(LogicOperator.entries.map { it.name }),
                        "rightOperand" to Schema.string(),
                        "combinator" to Schema.string("AND or OR")
                    )
                )
            ),
            "sellConditions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "leftOperand" to Schema.string(),
                        "operator" to Schema.enumeration(LogicOperator.entries.map { it.name }),
                        "rightOperand" to Schema.string(),
                        "combinator" to Schema.string("AND or OR")
                    )
                )
            ),
            "exitConditions" to Schema.array(items = Schema.string()),
            "trendFilter" to Schema.string(),
            "volatilityFilter" to Schema.string(),
            "lotMode" to Schema.enumeration(LotMode.entries.map { it.name }),
            "fixedLot" to Schema.double(),
            "riskPercent" to Schema.double(),
            "moneyRiskUsd" to Schema.double(),
            "entryMode" to Schema.enumeration(EntryMode.entries.map { it.name }),
            "maxOpenPositions" to Schema.integer(),
            "gridStepPoints" to Schema.integer(),
            "tpPoints" to Schema.integer(),
            "slPoints" to Schema.integer(),
            "tpMoneyUsd" to Schema.double(),
            "slMoneyUsd" to Schema.double(),
            "trailingStopPoints" to Schema.integer(),
            "breakEvenPoints" to Schema.integer(),
            "basketTpUsd" to Schema.double(),
            "basketSlUsd" to Schema.double(),
            "recoveryEnabled" to Schema.boolean(),
            "maxRecoveryLayers" to Schema.integer(),
            "recoveryTargetNetUsd" to Schema.double(),
            "maxRecoveryLotCap" to Schema.double(),
            "hedgingEnabled" to Schema.boolean(),
            "maxDrawdownPercent" to Schema.double(),
            "dailyLossLimitUsd" to Schema.double(),
            "dailyProfitTargetUsd" to Schema.double(),
            "maxSpreadPoints" to Schema.integer(),
            "logicConflictsFound" to Schema.array(items = Schema.string()),
            "riskAuditNotes" to Schema.array(items = Schema.string()),
            "agentStages" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "stageName" to Schema.string(),
                        "agentRole" to Schema.string(),
                        "summary" to Schema.string()
                    )
                )
            )
        )
    )

    suspend fun testConnection(modelName: String): AiConnectionStatus {
        return try {
            val response = withTimeout(30_000L) {
                getModel(modelName).generateContent("Reply with OK.")
            }
            if (!response.text.isNullOrBlank()) {
                AiConnectionStatus.Connected(modelName)
            } else {
                AiConnectionStatus.Error("Empty response from $modelName")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI connection check failed", e)
            AiConnectionStatus.Error(e.localizedMessage ?: "Connection failed")
        }
    }

    suspend fun analyzeStrategyToBlueprint(
        userPrompt: String,
        modelName: String,
        language: String
    ): Result<StrategyBlueprint> {
        return try {
            val knowledgeContext = StrategyKnowledgeBase.buildAiContextSummary(userPrompt)
            val langInstruction = if (language == "id") "Indonesian" else "English"
            val config = generationConfig {
                responseMimeType = "application/json"
                responseSchema = blueprintSchema
            }
            val structuredModel = Firebase.ai.generativeModel(
                modelName = modelName,
                generationConfig = config
            )
            val prompt = """
                You are JARVIS AI Multi-Agent Strategy Architect & Quantitative Analyst for MetaTrader 5 (MQL5).
                Translate the user's request faithfully into a structured StrategyBlueprint JSON WITHOUT silently altering their core strategy rules.
                Perform the 7-stage analysis in agentStages (roles: STRATEGY ARCHITECT, QUANTITATIVE ANALYST, LOGIC TESTER, RISK AUDITOR).
                Check for logic conflicts (e.g., simultaneous BUY & SELL on Netting account, missing SL, or unbounded Martingale) and explain fixes in logicConflictsFound and riskAuditNotes.
                Never claim any strategy guarantees profit.
                Output explanations in $langInstruction.
                
                ${if (knowledgeContext.isNotBlank()) "Relevant Strategy Knowledge:\n$knowledgeContext\n" else ""}
                User Strategy Instruction:
                $userPrompt
            """.trimIndent()

            val response = withTimeout(60_000L) {
                structuredModel.generateContent(prompt)
            }
            val rawJson = response.text ?: error("Model returned empty blueprint JSON")
            Result.success(parseBlueprintJson(rawJson))
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Strategy analysis timed out", e)
            Result.failure(Exception("AI request timed out after 60s. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Strategy analysis failed", e)
            Result.failure(e)
        }
    }

    fun generateMql5FromBlueprintStream(
        blueprint: StrategyBlueprint,
        extraInstructions: String,
        modelName: String
    ): Flow<String> = flow {
        val prompt = """
            You are AGENT 3 (SENIOR MQL5 PROGRAMMER), AGENT 4 (CODE REVIEWER), AGENT 5 (RISK AUDITOR), AGENT 6 (LOGIC TESTER), and AGENT 7 (FINAL QA ENGINEER).
            Generate a COMPLETE, 100% native MetaTrader 5 (.mq5) Expert Advisor source file for the approved StrategyBlueprint below.

            STRICT RULES:
            - Output ONLY raw MQL5 source code (no markdown fences, no prose before or after).
            - Must start with //+------------------------------------------------------------------+
            - Must include #property strict and #include <Trade\Trade.mqh> and CTrade.
            - Must implement OnInit(), OnDeinit() with IndicatorRelease(), OnTick(), and OnTimer() if multi-symbol.
            - Every strategy parameter MUST be an `input` variable editable in MT5 Inputs tab.
            - Check INVALID_HANDLE, CopyBuffer with ArraySetAsSeries(..., true), SYMBOL_VOLUME_MIN/MAX/STEP, SYMBOL_TRADE_STOPS_LEVEL, SYMBOL_SPREAD, ACCOUNT_MARGIN_FREE, ACCOUNT_MARGIN_MODE (Hedging vs Netting), MagicNumber filtering, Duplicate Order protection, and full error handling via ResultRetcode().
            - For Recovery: calculate total floating loss + commission + swap + spread + tickValue + tickSize, capped by InpMaxRecoveryLot and FreeMargin.
            - NEVER use MQL4 functions (OrderSelect, OrdersTotal for positions, OP_BUY, OP_SELL, RefreshRates, Bid/Ask globals) or fictitious functions like iVWAP().
            - NEVER truncate code or leave placeholders/TODOs.

            APPROVED BLUEPRINT JSON:
            ${blueprint.toJson()}

            ${if (extraInstructions.isNotBlank()) "Additional User Notes:\n$extraInstructions" else ""}
        """.trimIndent()

        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                getModel(modelName).generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { t ->
                        accumulated.append(t)
                        emit(stripCodeFences(accumulated.toString()))
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "MQL5 generation timed out", e)
            throw Exception("MQL5 generation timed out after 60s.")
        } catch (e: Exception) {
            Log.e(TAG, "MQL5 generation error", e)
            throw e
        }
    }

    suspend fun aiCodeAction(
        action: String, // "EXPLAIN", "FIX", "OPTIMIZE"
        currentCode: String,
        auditFindings: String,
        modelName: String,
        language: String
    ): Result<String> {
        return try {
            val lang = if (language == "id") "Indonesian" else "English"
            val prompt = when (action) {
                "EXPLAIN" -> """
                    Explain this MQL5 Expert Advisor clearly in $lang, covering:
                    1. Entry & Exit logic
                    2. Indicators & buffers
                    3. Risk, Lot & Recovery calculations
                    4. Any potential runtime pitfalls.
                    
                    CODE:
                    $currentCode
                """.trimIndent()
                "FIX" -> """
                    Fix any MQL5 syntax, handle management, CopyBuffer, lot normalization, StopsLevel, Hedging/Netting, or static analysis issues in this EA WITHOUT altering the user's trading strategy or manual edits.
                    Static Audit Findings:
                    $auditFindings
                    
                    Output ONLY the complete fixed MQL5 source code without markdown fences.
                    CODE:
                    $currentCode
                """.trimIndent()
                else -> """
                    Optimize the structure, readability, memory safety (IndicatorRelease, ArraySetAsSeries), and error handling of this MQL5 EA WITHOUT altering the trading strategy rules or deleting manual user edits.
                    Output ONLY the complete MQL5 source code without markdown fences.
                    CODE:
                    $currentCode
                """.trimIndent()
            }
            val response = withTimeout(60_000L) {
                getModel(modelName).generateContent(prompt)
            }
            val text = response.text ?: error("Empty AI response")
            Result.success(if (action == "EXPLAIN") text else stripCodeFences(text))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI code action failed", e)
            Result.failure(e)
        }
    }

    suspend fun runFullMultiAgentQa(
        blueprint: StrategyBlueprint,
        code: String,
        modelName: String,
        language: String
    ): Result<String> {
        return try {
            val staticResult = Mql5StaticAnalyzer.analyze(code)
            val lang = if (language == "id") "Indonesian" else "English"
            val prompt = """
                Act as the 7-Agent QA Council (Strategy Architect, Quantitative Analyst, Senior MQL5 Programmer, Code Reviewer, Risk Auditor, Logic Tester, Final QA Engineer).
                Review the MQL5 code against the Blueprint and Static Analyzer results in $lang.
                Identify any hidden logic errors, risk issues, recovery math flaws, or netting/hedging bugs.
                Be honest: explicitly note that compilation must still be verified in MetaEditor MT5.
                
                Static Analyzer Status: ${staticResult.compilationStatus} (Score ${staticResult.score}/100)
                Blueprint:
                ${blueprint.toMarkdownReport()}
                
                Code:
                $code
            """.trimIndent()
            val response = withTimeout(60_000L) {
                getModel(modelName).generateContent(prompt)
            }
            Result.success(response.text ?: staticResult.toMarkdownReport(blueprint.eaName))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Multi-agent QA failed", e)
            Result.failure(e)
        }
    }

    fun generateDeterministicFallback(blueprint: StrategyBlueprint): String {
        return DeterministicMql5Generator.generate(blueprint)
    }

    private fun stripCodeFences(raw: String): String {
        var text = raw.trim()
        if (text.startsWith("```")) {
            val firstNewline = text.indexOf('\n')
            if (firstNewline != -1) {
                text = text.substring(firstNewline + 1)
            }
        }
        if (text.endsWith("```")) {
            text = text.substring(0, text.length - 3)
        }
        return text.trim()
    }

    private fun parseBlueprintJson(jsonStr: String): StrategyBlueprint {
        val obj = JSONObject(jsonStr)
        val inds = mutableListOf<IndicatorSpec>()
        obj.optJSONArray("indicators")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                inds += IndicatorSpec(
                    id = o.optString("id", "ind_$i").ifBlank { "ind_$i" },
                    name = o.optString("name", "EMA"),
                    timeframe = o.optString("timeframe", "CURRENT"),
                    period = o.optInt("period", 14).coerceAtLeast(1),
                    secondaryPeriod = o.optInt("secondaryPeriod", 0),
                    bufferIndex = o.optInt("bufferIndex", 0),
                    shift = o.optInt("shift", 1)
                )
            }
        }
        fun parseRules(arr: JSONArray?): List<StrategyRule> {
            if (arr == null) return emptyList()
            return (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val op = LogicOperator.entries.firstOrNull { it.name == o.optString("operator") }
                    ?: LogicOperator.CROSS_ABOVE
                StrategyRule(
                    leftOperand = o.optString("leftOperand", "EMA(5)"),
                    operator = op,
                    rightOperand = o.optString("rightOperand", "EMA(13)"),
                    combinator = o.optString("combinator", "AND")
                )
            }
        }
        fun parseStrings(arr: JSONArray?): List<String> {
            if (arr == null) return emptyList()
            return (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }
        }
        val stages = mutableListOf<AgentAnalysisStage>()
        obj.optJSONArray("agentStages")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                stages += AgentAnalysisStage(
                    stageName = o.optString("stageName", "Stage ${i + 1}"),
                    agentRole = o.optString("agentRole", "AI AGENT"),
                    summary = o.optString("summary", "")
                )
            }
        }
        return StrategyBlueprint(
            eaName = obj.optString("eaName", "JARVIS_AI_EA").replace(Regex("[^A-Za-z0-9_]"), "_"),
            instrument = obj.optString("instrument", "XAUUSD"),
            timeframe = obj.optString("timeframe", "M5"),
            primaryStrategy = obj.optString("primaryStrategy", "AI Custom Strategy"),
            accountMode = AccountMode.entries.firstOrNull { it.name == obj.optString("accountMode") } ?: AccountMode.AUTO_DETECT,
            indicators = inds,
            buyConditions = parseRules(obj.optJSONArray("buyConditions")),
            sellConditions = parseRules(obj.optJSONArray("sellConditions")),
            exitConditions = parseStrings(obj.optJSONArray("exitConditions")),
            trendFilter = obj.optString("trendFilter", "None"),
            volatilityFilter = obj.optString("volatilityFilter", "None"),
            lotMode = LotMode.entries.firstOrNull { it.name == obj.optString("lotMode") } ?: LotMode.FIXED,
            fixedLot = obj.optDouble("fixedLot", 0.10),
            riskPercent = obj.optDouble("riskPercent", 1.0),
            moneyRiskUsd = obj.optDouble("moneyRiskUsd", 25.0),
            entryMode = EntryMode.entries.firstOrNull { it.name == obj.optString("entryMode") } ?: EntryMode.MULTIPLE,
            maxOpenPositions = obj.optInt("maxOpenPositions", 5).coerceAtLeast(1),
            gridStepPoints = obj.optInt("gridStepPoints", 200),
            tpPoints = obj.optInt("tpPoints", 0),
            slPoints = obj.optInt("slPoints", 0),
            tpMoneyUsd = obj.optDouble("tpMoneyUsd", 5.0),
            slMoneyUsd = obj.optDouble("slMoneyUsd", 10.0),
            trailingStopPoints = obj.optInt("trailingStopPoints", 0),
            breakEvenPoints = obj.optInt("breakEvenPoints", 0),
            basketTpUsd = obj.optDouble("basketTpUsd", 0.0),
            basketSlUsd = obj.optDouble("basketSlUsd", 0.0),
            recoveryEnabled = obj.optBoolean("recoveryEnabled", false),
            maxRecoveryLayers = obj.optInt("maxRecoveryLayers", 4),
            recoveryTargetNetUsd = obj.optDouble("recoveryTargetNetUsd", 2.0),
            maxRecoveryLotCap = obj.optDouble("maxRecoveryLotCap", 0.50),
            hedgingEnabled = obj.optBoolean("hedgingEnabled", false),
            maxDrawdownPercent = obj.optDouble("maxDrawdownPercent", 15.0),
            dailyLossLimitUsd = obj.optDouble("dailyLossLimitUsd", 100.0),
            dailyProfitTargetUsd = obj.optDouble("dailyProfitTargetUsd", 250.0),
            maxSpreadPoints = obj.optInt("maxSpreadPoints", 40),
            logicConflictsFound = parseStrings(obj.optJSONArray("logicConflictsFound")),
            riskAuditNotes = parseStrings(obj.optJSONArray("riskAuditNotes")),
            agentStages = stages
        )
    }
}
