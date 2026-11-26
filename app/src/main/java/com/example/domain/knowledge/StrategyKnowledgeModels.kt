package com.example.domain.knowledge

enum class StrategyCategory(val labelId: String, val labelEn: String) {
    BASIC("Strategi Dasar", "Basic Strategies"),
    ADVANCED_SMC("Strategi Advanced (SMC/ICT)", "Advanced (SMC/ICT)"),
    ALGORITHMIC("Strategi Algorithmic", "Algorithmic Strategies"),
    ADVANCED_QUANT("Strategi Advanced Lainnya", "Quant & Regime Strategies")
}

data class StrategyKnowledgeItem(
    val id: String,
    val name: String,
    val category: StrategyCategory,
    val conceptExplanation: String,
    val howItWorks: String,
    val buyRules: String,
    val sellRules: String,
    val exitRules: String,
    val parameters: String,
    val pros: String,
    val cons: String,
    val risks: String,
    val suitableMarket: String,
    val mql5Snippet: String
)

object StrategyKnowledgeBase {
    val allStrategies: List<StrategyKnowledgeItem> by lazy {
        basicAndSmcStrategies + algorithmicAndQuantStrategies
    }

    fun search(query: String, category: StrategyCategory? = null): List<StrategyKnowledgeItem> {
        val q = query.trim().lowercase()
        return allStrategies.filter { item ->
            (category == null || item.category == category) &&
                (q.isEmpty() ||
                    item.name.lowercase().contains(q) ||
                    item.conceptExplanation.lowercase().contains(q) ||
                    item.suitableMarket.lowercase().contains(q))
        }
    }

    fun buildAiContextSummary(prompt: String): String {
        val q = prompt.lowercase()
        val matched = allStrategies.filter {
            q.contains(it.name.lowercase()) ||
                it.id.split("_").any { tok -> tok.length > 3 && q.contains(tok) }
        }.take(4)
        if (matched.isEmpty()) return ""
        return matched.joinToString("\n\n") { s ->
            """
            [KNOWLEDGE: ${s.name}]
            Konsep: ${s.conceptExplanation}
            BUY: ${s.buyRules}
            SELL: ${s.sellRules}
            EXIT: ${s.exitRules}
            Risiko: ${s.risks}
            """.trimIndent()
        }
    }
}
