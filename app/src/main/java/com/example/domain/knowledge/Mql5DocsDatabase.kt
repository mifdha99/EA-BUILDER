package com.example.domain.knowledge

data class Mql5DocTopic(
    val id: String,
    val category: String,
    val title: String,
    val officialUrl: String,
    val summary: String,
    val codeExample: String
)

object Mql5DocsDatabase {
    val topics: List<Mql5DocTopic> = listOf(
        Mql5DocTopic(
            id = "program_structure",
            category = "Struktur Program",
            title = "Struktur Dasar EA MQL5 (#property strict & Trade.mqh)",
            officialUrl = "https://www.mql5.com/en/docs/basis/structure",
            summary = "Program MQL5 menggunakan preprocessor #property strict, deklarasi input parameter agar muncul di tab Inputs MT5, class CTrade dari <Trade\\Trade.mqh>, serta event handler OnInit, OnDeinit, OnTick.",
            codeExample = """
                #property strict
                #include <Trade\Trade.mqh>
                CTrade trade;
                input ulong InpMagicNumber = 202611;
                int OnInit() {
                   trade.SetExpertMagicNumber(InpMagicNumber);
                   return(INIT_SUCCEEDED);
                }
            """.trimIndent()
        ),
        Mql5DocTopic(
            id = "event_handlers",
            category = "Event Handlers",
            title = "OnInit, OnDeinit, OnTick, OnTimer & OnTradeTransaction",
            officialUrl = "https://www.mql5.com/en/docs/event_handlers",
            summary = "OnInit() menginisialisasi handle indikator dan validasi parameter. OnDeinit() wajib memanggil IndicatorRelease(). OnTick() berjalan tiap tick baru. OnTimer() digunakan untuk multi-symbol atau cek berkala. OnTradeTransaction() memantau eksekusi order/deal.",
            codeExample = """
                void OnDeinit(const int reason) {
                   if(g_hEmaFast != INVALID_HANDLE) IndicatorRelease(g_hEmaFast);
                   EventKillTimer();
                }
            """.trimIndent()
        ),
        Mql5DocTopic(
            id = "ctrade",
            category = "Trading Functions",
            title = "Class Standar CTrade (Buy, Sell, PositionModify, PositionClose)",
            officialUrl = "https://www.mql5.com/en/docs/standardlibrary/tradeclasses/ctrade",
            summary = "CTrade menyederhanakan OrderSend MQL5 dengan metode Buy(), Sell(), BuyLimit(), SellStop(), PositionModify(), dan PositionClose(). Selalu periksa hasil boolean dan trade.ResultRetcode() untuk error handling.",
            codeExample = """
                trade.SetDeviationInPoints(InpMaxSlippage);
                if(!trade.Buy(lot, _Symbol, ask, sl, tp, "JARVIS_BUY")) {
                   Print("Buy failed: ", trade.ResultRetcode(), " - ", trade.ResultRetcodeDescription());
                }
            """.trimIndent()
        ),
        Mql5DocTopic(
            id = "indicators_copybuffer",
            category = "Indicator Functions",
            title = "Indicator Handle, CopyBuffer & ArraySetAsSeries",
            officialUrl = "https://www.mql5.com/en/docs/indicators",
            summary = "Di MQL5 indikator dibuat sekali di OnInit() sebagai integer handle (bukan dipanggil tiap tick seperti MQL4!). Data dibaca lewat CopyBuffer() dan wajib memanggil ArraySetAsSeries(arr, true) agar indeks [0] adalah candle berjalan dan [1] adalah candle terakhir yang sudah close.",
            codeExample = """
                double emaBuf[];
                ArraySetAsSeries(emaBuf, true);
                if(CopyBuffer(g_hEma, 0, 0, 3, emaBuf) < 3) return;
                // emaBuf[1] = candle selesai terakhir, emaBuf[2] = sebelumnya
            """.trimIndent()
        ),
        Mql5DocTopic(
            id = "account_info",
            category = "Account Information",
            title = "AccountInfoDouble & Mode Akun (Hedging vs Netting)",
            officialUrl = "https://www.mql5.com/en/docs/account",
            summary = "Gunakan AccountInfoInteger(ACCOUNT_MARGIN_MODE) untuk membedakan ACCOUNT_MARGIN_MODE_RETAIL_HEDGING dan ACCOUNT_MARGIN_MODE_RETAIL_NETTING. Di akun Netting, membuka Buy saat ada Sell akan menutup/mengurangi posisi Sell!",
            codeExample = """
                ENUM_ACCOUNT_MARGIN_MODE marginMode = (ENUM_ACCOUNT_MARGIN_MODE)AccountInfoInteger(ACCOUNT_MARGIN_MODE);
                bool isHedging = (marginMode == ACCOUNT_MARGIN_MODE_RETAIL_HEDGING);
                double freeMargin = AccountInfoDouble(ACCOUNT_MARGIN_FREE);
            """.trimIndent()
        ),
        Mql5DocTopic(
            id = "symbol_info",
            category = "Symbol Information",
            title = "SymbolInfoDouble, TickValue, Volume Step & Stops Level",
            officialUrl = "https://www.mql5.com/en/docs/marketinformation",
            summary = "Validasi order wajib membaca SYMBOL_VOLUME_MIN, SYMBOL_VOLUME_MAX, SYMBOL_VOLUME_STEP, SYMBOL_TRADE_STOPS_LEVEL, SYMBOL_TRADE_TICK_VALUE, SYMBOL_TRADE_TICK_SIZE, dan SYMBOL_SPREAD sebelum memanggil CTrade.",
            codeExample = """
                double minLot = SymbolInfoDouble(_Symbol, SYMBOL_VOLUME_MIN);
                double stepLot = SymbolInfoDouble(_Symbol, SYMBOL_VOLUME_STEP);
                double lot = MathFloor(rawLot / stepLot) * stepLot;
                lot = MathMax(minLot, MathMin(SymbolInfoDouble(_Symbol, SYMBOL_VOLUME_MAX), lot));
            """.trimIndent()
        ),
        Mql5DocTopic(
            id = "position_management",
            category = "Position Management",
            title = "Iterasi Posisi Terbuka (PositionsTotal & PositionGetTicket)",
            officialUrl = "https://www.mql5.com/en/docs/trading/positiongetticket",
            summary = "Berbeda dari MQL4 OrderSelect, MQL5 memisahkan Positions (posisi aktif), Orders (pending order), dan Deals (riwayat). Gunakan loop mundur (PositionsTotal()-1 downto 0) saat menutup posisi agar indeks tidak bergeser.",
            codeExample = """
                for(int i = PositionsTotal() - 1; i >= 0; i--) {
                   ulong ticket = PositionGetTicket(i);
                   if(ticket > 0 && PositionGetInteger(POSITION_MAGIC) == InpMagicNumber &&
                      PositionGetString(POSITION_SYMBOL) == _Symbol) {
                      double netProfit = PositionGetDouble(POSITION_PROFIT) + PositionGetDouble(POSITION_SWAP);
                   }
                }
            """.trimIndent()
        ),
        Mql5DocTopic(
            id = "order_management",
            category = "Order Management",
            title = "Pending Orders (OrdersTotal & OrderGetTicket)",
            officialUrl = "https://www.mql5.com/en/docs/trading/ordersend",
            summary = "Pending order (BuyLimit, SellLimit, BuyStop, SellStop) dikelola terpisah lewat OrdersTotal() dan dihapus dengan trade.OrderDelete(ticket).",
            codeExample = """
                for(int i = OrdersTotal() - 1; i >= 0; i--) {
                   ulong ticket = OrderGetTicket(i);
                   if(ticket > 0 && OrderGetInteger(ORDER_MAGIC) == InpMagicNumber) {
                      trade.OrderDelete(ticket);
                   }
                }
            """.trimIndent()
        ),
        Mql5DocTopic(
            id = "history_functions",
            category = "History Functions",
            title = "HistorySelect, Deal Profit, Commission & Swap",
            officialUrl = "https://www.mql5.com/en/docs/trading/historyselect",
            summary = "Untuk menghitung profit/loss harian atau kerugian siklus sebelumnya termasuk komisi riil, gunakan HistorySelect(startOfDay, TimeCurrent()) dan HistoryDealGetDouble(dealTicket, DEAL_PROFIT / DEAL_COMMISSION / DEAL_SWAP).",
            codeExample = """
                HistorySelect(iTime(_Symbol, PERIOD_D1, 0), TimeCurrent());
                for(int i = 0; i < HistoryDealsTotal(); i++) {
                   ulong dt = HistoryDealGetTicket(i);
                   if(HistoryDealGetInteger(dt, DEAL_MAGIC) == InpMagicNumber) {
                      dailyPnL += HistoryDealGetDouble(dt, DEAL_PROFIT) + HistoryDealGetDouble(dt, DEAL_COMMISSION) + HistoryDealGetDouble(dt, DEAL_SWAP);
                   }
                }
            """.trimIndent()
        ),
        Mql5DocTopic(
            id = "strategy_tester",
            category = "Strategy Tester",
            title = "Pengujian & Optimasi di Strategy Tester MT5",
            officialUrl = "https://www.mql5.com/en/docs/runtime/testing",
            summary = "Gunakan mode Every Tick Based on Real Ticks untuk menguji scalping/recovery. Pastikan kode memakai CopyRates/CopyBuffer berbasis bar yang sudah close (shift >= 1) agar hasil Open Prices Only selaras dengan Real Ticks.",
            codeExample = """
                bool IsNewBar() {
                   static datetime lastBar = 0;
                   datetime curr = iTime(_Symbol, _Period, 0);
                   if(curr != lastBar) { lastBar = curr; return true; }
                   return false;
                }
            """.trimIndent()
        )
    )

    fun search(query: String, category: String? = null): List<Mql5DocTopic> {
        val q = query.trim().lowercase()
        return topics.filter { t ->
            (category == null || category == "ALL" || t.category == category) &&
                (q.isEmpty() || t.title.lowercase().contains(q) || t.summary.lowercase().contains(q) || t.codeExample.lowercase().contains(q))
        }
    }
}
