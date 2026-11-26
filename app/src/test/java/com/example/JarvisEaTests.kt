package com.example

import com.example.domain.engine.DeterministicMql5Generator
import com.example.domain.engine.Mql5StaticAnalyzer
import com.example.domain.knowledge.IndicatorDatabase
import com.example.domain.knowledge.Mql5DocsDatabase
import com.example.domain.knowledge.StrategyKnowledgeBase
import com.example.domain.model.AccountMode
import com.example.domain.model.EntryMode
import com.example.domain.model.IndicatorSpec
import com.example.domain.model.LogicOperator
import com.example.domain.model.LotMode
import com.example.domain.model.StrategyBlueprint
import com.example.domain.model.StrategyRule
import com.example.utils.Mq5FileExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JarvisEaTests {

    @Test
    fun `1_simple_ea_xauusd_m1_ema_crossover_generates_and_passes_static_audit`() {
        val bp = StrategyBlueprint(
            eaName = "JARVIS_SCALPER_XAU",
            instrument = "XAUUSD",
            timeframe = "M1",
            indicators = listOf(
                IndicatorSpec("ema_5", "EMA", "CURRENT", period = 5, shift = 1),
                IndicatorSpec("ema_13", "EMA", "CURRENT", period = 13, shift = 1)
            ),
            buyConditions = listOf(StrategyRule("EMA(5)", LogicOperator.CROSS_ABOVE, "EMA(13)")),
            sellConditions = listOf(StrategyRule("EMA(5)", LogicOperator.CROSS_BELOW, "EMA(13)")),
            fixedLot = 0.10,
            tpMoneyUsd = 5.0,
            slMoneyUsd = 10.0,
            maxOpenPositions = 5
        )
        val code = DeterministicMql5Generator.generate(bp)
        assertTrue(code.contains("#property strict"))
        assertTrue(code.contains("#include <Trade\\Trade.mqh>"))
        assertTrue(code.contains("InpFixedLot         = 0.10"))
        assertTrue(code.contains("InpTakeProfitMoneyUSD = 5.00"))
        assertTrue(code.contains("InpStopLossMoneyUSD = 10.00"))
        assertTrue(code.contains("InpMaxPositions     = 5"))

        val audit = Mql5StaticAnalyzer.analyze(code)
        assertTrue(audit.isStaticPassed)
        assertEquals(Mql5StaticAnalyzer.STATUS_PASSED, audit.compilationStatus)
    }

    @Test
    fun `2_multi_indicator_scalping_hedging_grid_recovery_mtf_multisymbol_generation`() {
        val complexBp = StrategyBlueprint(
            eaName = "JARVIS_RECOVERY_HEDGE",
            instrument = "EURUSD",
            timeframe = "M5",
            secondarySymbols = listOf("GBPUSD", "XAUUSD"),
            accountMode = AccountMode.HEDGING,
            entryMode = EntryMode.GRID,
            lotMode = LotMode.RECOVERY_CALC,
            indicators = listOf(
                IndicatorSpec("htf_ema", "EMA", "H1", period = 50, shift = 1),
                IndicatorSpec("rsi_m5", "RSI", "CURRENT", period = 14, shift = 1),
                IndicatorSpec("adx_m5", "ADX", "CURRENT", period = 14, shift = 1)
            ),
            buyConditions = listOf(
                StrategyRule("RSI(14)", LogicOperator.LESS_THAN, "30"),
                StrategyRule("ADX(14)", LogicOperator.GREATER_THAN, "25")
            ),
            sellConditions = listOf(
                StrategyRule("RSI(14)", LogicOperator.GREATER_THAN, "70"),
                StrategyRule("ADX(14)", LogicOperator.GREATER_THAN, "25")
            ),
            recoveryEnabled = true,
            hedgingEnabled = true,
            maxRecoveryLayers = 4,
            maxRecoveryLotCap = 0.50,
            recoveryTargetNetUsd = 2.0
        )
        val code = DeterministicMql5Generator.generate(complexBp)
        assertTrue(code.contains("PERIOD_H1"))
        assertTrue(code.contains("OnTimer()"))
        assertTrue(code.contains("ACCOUNT_MARGIN_MODE_RETAIL_HEDGING"))
        assertTrue(code.contains("InpUseRecovery      = true"))
        assertTrue(code.contains("SYMBOL_TRADE_TICK_VALUE"))
        assertTrue(code.contains("IndicatorRelease(g_h_htf_ema)"))

        val audit = Mql5StaticAnalyzer.analyze(code)
        assertTrue("Expected static audit to pass, errors=${audit.errorCount}", audit.isStaticPassed)
    }

    @Test
    fun `3_static_analyzer_catches_mql4_and_missing_indicator_release`() {
        val badCode = """
            void OnTick() {
               if(OrdersTotal() == 0) {
                  OrderSelect(0, SELECT_BY_POS, MODE_TRADES);
               }
            }
        """.trimIndent()
        val audit = Mql5StaticAnalyzer.analyze(badCode)
        assertFalse(audit.isStaticPassed)
        assertEquals(Mql5StaticAnalyzer.STATUS_ISSUES, audit.compilationStatus)
        assertTrue(audit.errorCount > 0)
    }

    @Test
    fun `4_mq5_filename_sanitization_and_markdown_report_complete`() {
        val sanitized = Mq5FileExporter.sanitizeFileName("JARVIS AI EA 2026!", ".mq5")
        assertEquals("JARVIS_AI_EA_2026.mq5", sanitized)

        val bp = StrategyBlueprint(eaName = "JARVIS_TEST_REPORT")
        val md = bp.toMarkdownReport()
        assertTrue(md.contains("# STRATEGY BLUEPRINT: JARVIS_TEST_REPORT"))
        assertTrue(md.contains("## BUY Conditions"))
        assertTrue(md.contains("## Risk Management"))
    }

    @Test
    fun `5_knowledge_and_documentation_databases_populated`() {
        assertTrue(StrategyKnowledgeBase.allStrategies.size >= 30)
        assertTrue(IndicatorDatabase.indicators.size >= 22)
        assertTrue(Mql5DocsDatabase.topics.size >= 10)
    }
}
