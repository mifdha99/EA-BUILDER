package com.example.domain.knowledge

data class TechnicalIndicatorSpec(
    val id: String,
    val name: String,
    val mql5Function: String,
    val formulaSummary: String,
    val parameters: String,
    val bufferIndices: String,
    val copyBufferExample: String,
    val multiTimeframeNotes: String,
    val crossoverAndCandleNotes: String
)

object IndicatorDatabase {
    val indicators: List<TechnicalIndicatorSpec> = listOf(
        TechnicalIndicatorSpec(
            id = "ema",
            name = "EMA (Exponential Moving Average)",
            mql5Function = "iMA(_Symbol, tf, period, ma_shift, MODE_EMA, applied_price)",
            formulaSummary = "EMA_t = Price_t * k + EMA_{t-1} * (1 - k), dengan k = 2 / (N + 1).",
            parameters = "period (int), ma_shift (int), applied_price (PRICE_CLOSE)",
            bufferIndices = "Buffer 0 = MAIN_LINE",
            copyBufferExample = "CopyBuffer(hEma, 0, 0, 3, buf); // buf[1]=closed candle, buf[2]=prev",
            multiTimeframeNotes = "Gunakan parameter timeframe eksplisit (misal PERIOD_H1) di iMA().",
            crossoverAndCandleNotes = "Cross Above: fast[1] > slow[1] && fast[2] <= slow[2] (pakai shift 1 & 2 agar non-repaint)."
        ),
        TechnicalIndicatorSpec(
            id = "sma",
            name = "SMA (Simple Moving Average)",
            mql5Function = "iMA(_Symbol, tf, period, ma_shift, MODE_SMA, applied_price)",
            formulaSummary = "SMA = Sum(Price_i, i=1..N) / N.",
            parameters = "period (int), ma_shift (int), applied_price",
            bufferIndices = "Buffer 0 = MAIN_LINE",
            copyBufferExample = "ArraySetAsSeries(buf, true); CopyBuffer(hSma, 0, 0, 3, buf);",
            multiTimeframeNotes = "Cocok sebagai filter tren HTF (SMA 200 H1/H4).",
            crossoverAndCandleNotes = "Gunakan shift=1 untuk candle selesai, shift=0 hanya untuk candle berjalan."
        ),
        TechnicalIndicatorSpec(
            id = "wma",
            name = "WMA (Linear Weighted Moving Average)",
            mql5Function = "iMA(_Symbol, tf, period, ma_shift, MODE_LWMA, applied_price)",
            formulaSummary = "Memberikan bobot linear lebih besar pada harga terbaru dibanding data lama.",
            parameters = "period (int), ma_shift (int), applied_price",
            bufferIndices = "Buffer 0 = MAIN_LINE",
            copyBufferExample = "CopyBuffer(hLwma, 0, 0, 3, buf);",
            multiTimeframeNotes = "Dapat dipanggil pada timeframe apapun melalui parameter tf.",
            crossoverAndCandleNotes = "Lebih responsif dari SMA namun sedikit lebih rentan noise."
        ),
        TechnicalIndicatorSpec(
            id = "rsi",
            name = "RSI (Relative Strength Index)",
            mql5Function = "iRSI(_Symbol, tf, ma_period, applied_price)",
            formulaSummary = "RSI = 100 - (100 / (1 + AvgGain / AvgLoss)).",
            parameters = "ma_period (default 14), applied_price (PRICE_CLOSE)",
            bufferIndices = "Buffer 0 = MAIN_LINE (0..100)",
            copyBufferExample = "CopyBuffer(hRsi, 0, 0, 3, rsiBuf);",
            multiTimeframeNotes = "Validasi momentum HTF dengan iRSI(_Symbol, PERIOD_H1, 14, PRICE_CLOSE).",
            crossoverAndCandleNotes = "Cross level 30 naik: rsi[1] > 30.0 && rsi[2] <= 30.0."
        ),
        TechnicalIndicatorSpec(
            id = "macd",
            name = "MACD",
            mql5Function = "iMACD(_Symbol, tf, fast_ema, slow_ema, signal_period, applied_price)",
            formulaSummary = "Main = EMA(fast) - EMA(slow); Signal = SMA(Main, signal_period).",
            parameters = "fast_ema=12, slow_ema=26, signal_period=9, applied_price",
            bufferIndices = "Buffer 0 = MAIN_LINE, Buffer 1 = SIGNAL_LINE",
            copyBufferExample = "CopyBuffer(hMacd, 0, 0, 3, macdMain); CopyBuffer(hMacd, 1, 0, 3, macdSig);",
            multiTimeframeNotes = "Konfirmasi arah momentum pada H1/H4 sebelum entry M5.",
            crossoverAndCandleNotes = "Bullish cross: macdMain[1] > macdSig[1] && macdMain[2] <= macdSig[2]."
        ),
        TechnicalIndicatorSpec(
            id = "stochastic",
            name = "Stochastic Oscillator",
            mql5Function = "iStochastic(_Symbol, tf, Kperiod, Dperiod, slowing, ma_method, price_field)",
            formulaSummary = "%K = 100 * (Close - Low_N) / (High_N - Low_N); %D = SMA(%K, Dperiod).",
            parameters = "K=5, D=3, slowing=3, MODE_SMA, STO_LOWHIGH",
            bufferIndices = "Buffer 0 = MAIN_LINE (%K), Buffer 1 = SIGNAL_LINE (%D)",
            copyBufferExample = "CopyBuffer(hStoch, 0, 0, 3, kBuf); CopyBuffer(hStoch, 1, 0, 3, dBuf);",
            multiTimeframeNotes = "Cocok mendeteksi kondisi jenuh di timeframe entry.",
            crossoverAndCandleNotes = "Oversold cross: k[1] > d[1] && k[2] <= d[2] && k[1] < 20.0."
        ),
        TechnicalIndicatorSpec(
            id = "bollinger",
            name = "Bollinger Bands",
            mql5Function = "iBands(_Symbol, tf, bands_period, bands_shift, deviation, applied_price)",
            formulaSummary = "Middle = SMA(N); Upper = Middle + dev*StdDev; Lower = Middle - dev*StdDev.",
            parameters = "bands_period=20, bands_shift=0, deviation=2.0, PRICE_CLOSE",
            bufferIndices = "Buffer 0 = BASE_LINE, Buffer 1 = UPPER_BAND, Buffer 2 = LOWER_BAND",
            copyBufferExample = "CopyBuffer(hBB, 1, 0, 3, upper); CopyBuffer(hBB, 2, 0, 3, lower);",
            multiTimeframeNotes = "Lebar (upper[1]-lower[1]) efektif mengukur squeeze volatilitas.",
            crossoverAndCandleNotes = "Pantulan Lower: rates[1].low <= lower[1] && rates[1].close > lower[1]."
        ),
        TechnicalIndicatorSpec(
            id = "atr",
            name = "ATR (Average True Range)",
            mql5Function = "iATR(_Symbol, tf, ma_period)",
            formulaSummary = "TR = max(High-Low, |High-PrevClose|, |Low-PrevClose|); ATR = MA(TR, N).",
            parameters = "ma_period=14",
            bufferIndices = "Buffer 0 = MAIN_LINE (dalam satuan harga)",
            copyBufferExample = "CopyBuffer(hAtr, 0, 0, 3, atrBuf); double slDist = atrBuf[1] * 1.5;",
            multiTimeframeNotes = "Selalu gunakan ATR untuk Dynamic Grid Distance dan Volatility Adaptive SL/TP.",
            crossoverAndCandleNotes = "Konversi ke points: atrBuf[1] / _Point."
        ),
        TechnicalIndicatorSpec(
            id = "adx",
            name = "ADX (Average Directional Index)",
            mql5Function = "iADX(_Symbol, tf, adx_period)",
            formulaSummary = "Mengukur kekuatan tren (0..100) beserta arah +DI dan -DI.",
            parameters = "adx_period=14",
            bufferIndices = "Buffer 0 = MAIN_LINE, Buffer 1 = PLUSDI_LINE, Buffer 2 = MINUSDI_LINE",
            copyBufferExample = "CopyBuffer(hAdx, 0, 0, 3, adxMain); CopyBuffer(hAdx, 1, 0, 3, plusDi); CopyBuffer(hAdx, 2, 0, 3, minusDi);",
            multiTimeframeNotes = "ADX > 25 menandakan trending; ADX < 20 menandakan ranging.",
            crossoverAndCandleNotes = "Tren Buy valid: adxMain[1] > 25 && plusDi[1] > minusDi[1]."
        ),
        TechnicalIndicatorSpec(
            id = "cci",
            name = "CCI (Commodity Channel Index)",
            mql5Function = "iCCI(_Symbol, tf, ma_period, applied_price)",
            formulaSummary = "CCI = (TypicalPrice - SMA(TP)) / (0.015 * MeanDeviation).",
            parameters = "ma_period=14, PRICE_TYPICAL",
            bufferIndices = "Buffer 0 = MAIN_LINE (-100..+100+)",
            copyBufferExample = "CopyBuffer(hCci, 0, 0, 3, cciBuf);",
            multiTimeframeNotes = "Level +100/-100 untuk momentum atau pembalikan.",
            crossoverAndCandleNotes = "Breakout momentum: cci[1] > 100 && cci[2] <= 100."
        ),
        TechnicalIndicatorSpec(
            id = "ichimoku",
            name = "Ichimoku Kinko Hyo",
            mql5Function = "iIchimoku(_Symbol, tf, tenkan_sen, kijun_sen, senkou_span_b)",
            formulaSummary = "Tenkan=(H9+L9)/2, Kijun=(H26+L26)/2, SpanA=(T+K)/2, SpanB=(H52+L52)/2.",
            parameters = "tenkan=9, kijun=26, senkou_b=52",
            bufferIndices = "0=TENKANSEN, 1=KIJUNSEN, 2=SENKOUSPANA, 3=SENKOUSPANB, 4=CHIKOUSPAN",
            copyBufferExample = "CopyBuffer(hIchi, 0, 0, 3, tenkan); CopyBuffer(hIchi, 1, 0, 3, kijun);",
            multiTimeframeNotes = "Kumo (SpanA & SpanB) memberi zona support/resistance dinamis.",
            crossoverAndCandleNotes = "TK Cross di atas Kumo: tenkan[1] > kijun[1] && price > MathMax(spanA[1], spanB[1])."
        ),
        TechnicalIndicatorSpec(
            id = "psar",
            name = "Parabolic SAR",
            mql5Function = "iSAR(_Symbol, tf, step, maximum)",
            formulaSummary = "SAR_{t+1} = SAR_t + AF * (EP - SAR_t).",
            parameters = "step=0.02, maximum=0.2",
            bufferIndices = "Buffer 0 = MAIN_LINE",
            copyBufferExample = "CopyBuffer(hSar, 0, 0, 3, sarBuf);",
            multiTimeframeNotes = "Sangat efektif sebagai trailing stop dinamis.",
            crossoverAndCandleNotes = "Flip Bullish: sar[1] < rates[1].low && sar[2] > rates[2].high."
        ),
        TechnicalIndicatorSpec(
            id = "alligator",
            name = "Bill Williams Alligator",
            mql5Function = "iAlligator(_Symbol, tf, jaw_period, jaw_shift, teeth_period, teeth_shift, lips_period, lips_shift, MODE_SMMA, PRICE_MEDIAN)",
            formulaSummary = "3 SMMA bergeser: Jaw(13,8), Teeth(8,5), Lips(5,3).",
            parameters = "jaw=13/8, teeth=8/5, lips=5/3",
            bufferIndices = "0=GATORJAW_LINE, 1=GATORTEETH_LINE, 2=GATORLIPS_LINE",
            copyBufferExample = "CopyBuffer(hAllig, 0, 0, 3, jaw); CopyBuffer(hAllig, 2, 0, 3, lips);",
            multiTimeframeNotes = "Mengidentifikasi fase tidur (sideways) vs makan (tren).",
            crossoverAndCandleNotes = "Bullish terurut: lips[1] > teeth[1] && teeth[1] > jaw[1]."
        ),
        TechnicalIndicatorSpec(
            id = "ao",
            name = "Awesome Oscillator (AO)",
            mql5Function = "iAO(_Symbol, tf)",
            formulaSummary = "AO = SMA(MedianPrice, 5) - SMA(MedianPrice, 34).",
            parameters = "Tanpa parameter tambahan (standar 5 & 34).",
            bufferIndices = "Buffer 0 = MAIN_LINE, Buffer 1 = Color Index (0=Green, 1=Red)",
            copyBufferExample = "CopyBuffer(hAo, 0, 0, 3, aoBuf);",
            multiTimeframeNotes = "Mengukur momentum pasar & sinyal Saucer / Zero-Line Cross.",
            crossoverAndCandleNotes = "Zero cross naik: ao[1] > 0.0 && ao[2] <= 0.0."
        ),
        TechnicalIndicatorSpec(
            id = "momentum",
            name = "Momentum",
            mql5Function = "iMomentum(_Symbol, tf, mom_period, applied_price)",
            formulaSummary = "Momentum = (Close_t / Close_{t-N}) * 100.",
            parameters = "mom_period=14, PRICE_CLOSE",
            bufferIndices = "Buffer 0 = MAIN_LINE (berpusat di 100.0)",
            copyBufferExample = "CopyBuffer(hMom, 0, 0, 3, momBuf);",
            multiTimeframeNotes = "Nilai > 100 menunjukkan dorongan naik, < 100 dorongan turun.",
            crossoverAndCandleNotes = "Cross 100: mom[1] > 100.0 && mom[2] <= 100.0."
        ),
        TechnicalIndicatorSpec(
            id = "wpr",
            name = "Williams %R",
            mql5Function = "iWPR(_Symbol, tf, calc_period)",
            formulaSummary = "%R = -100 * (High_N - Close) / (High_N - Low_N) (rentang -100..0).",
            parameters = "calc_period=14",
            bufferIndices = "Buffer 0 = MAIN_LINE (-100..0)",
            copyBufferExample = "CopyBuffer(hWpr, 0, 0, 3, wprBuf);",
            multiTimeframeNotes = "Overbought > -20, Oversold < -80.",
            crossoverAndCandleNotes = "Keluar oversold: wpr[1] > -80.0 && wpr[2] <= -80.0."
        ),
        TechnicalIndicatorSpec(
            id = "obv",
            name = "OBV (On Balance Volume)",
            mql5Function = "iOBV(_Symbol, tf, applied_volume)",
            formulaSummary = "Akumulasi volume bertanda sesuai arah close candle.",
            parameters = "applied_volume (VOLUME_TICK atau VOLUME_REAL)",
            bufferIndices = "Buffer 0 = MAIN_LINE",
            copyBufferExample = "CopyBuffer(hObv, 0, 0, 5, obvBuf);",
            multiTimeframeNotes = "Bandingkan kemiringan OBV dengan arah harga untuk konfirmasi.",
            crossoverAndCandleNotes = "Gunakan VOLUME_TICK untuk Forex CFD karena real volume sering 0."
        ),
        TechnicalIndicatorSpec(
            id = "mfi",
            name = "MFI (Money Flow Index)",
            mql5Function = "iMFI(_Symbol, tf, ma_period, applied_volume)",
            formulaSummary = "RSI berbobot volume menggunakan Typical Price * Volume.",
            parameters = "ma_period=14, VOLUME_TICK",
            bufferIndices = "Buffer 0 = MAIN_LINE (0..100)",
            copyBufferExample = "CopyBuffer(hMfi, 0, 0, 3, mfiBuf);",
            multiTimeframeNotes = "Overbought >= 80, Oversold <= 20.",
            crossoverAndCandleNotes = "Konfirmasi tekanan volume saat breakout."
        ),
        TechnicalIndicatorSpec(
            id = "fractals",
            name = "Fractals",
            mql5Function = "iFractals(_Symbol, tf)",
            formulaSummary = "Menandai puncak (Upper) atau lembah (Lower) 5-bar lokal.",
            parameters = "Tanpa parameter input.",
            bufferIndices = "Buffer 0 = UPPER_LINE, Buffer 1 = LOWER_LINE (EMPTY_VALUE jika bukan fractal)",
            copyBufferExample = "CopyBuffer(hFrac, 0, 0, 20, upFrac); // Cek val != EMPTY_VALUE && val != 0.0",
            multiTimeframeNotes = "Ideal untuk mendeteksi swing high/low Support-Resistance & SMC.",
            crossoverAndCandleNotes = "Fractal baru valid minimal pada shift >= 2 atau 3!"
        ),
        TechnicalIndicatorSpec(
            id = "envelopes",
            name = "Envelopes",
            mql5Function = "iEnvelopes(_Symbol, tf, ma_period, ma_shift, MODE_SMA, PRICE_CLOSE, deviation)",
            formulaSummary = "Upper = MA * (1 + dev/100); Lower = MA * (1 - dev/100).",
            parameters = "ma_period=14, deviation=0.10",
            bufferIndices = "Buffer 0 = UPPER_LINE, Buffer 1 = LOWER_LINE",
            copyBufferExample = "CopyBuffer(hEnv, 0, 0, 3, envUp); CopyBuffer(hEnv, 1, 0, 3, envLow);",
            multiTimeframeNotes = "Batas deviasi persentase statis di sekitar MA.",
            crossoverAndCandleNotes = "Mean reversion saat menyentuh batas luar."
        ),
        TechnicalIndicatorSpec(
            id = "vwap",
            name = "VWAP (Volume Weighted Average Price - Native Calc)",
            mql5Function = "Tidak ada fungsi bawaan iVWAP di MQL5 — WAJIB dihitung dari CopyRates intraday atau iCustom!",
            formulaSummary = "VWAP = Sum(TypicalPrice_i * TickVolume_i) / Sum(TickVolume_i) sejak awal hari.",
            parameters = "Reset harian pada awal sesi (00:00 server).",
            bufferIndices = "Variabel double hasil perhitungan loop intraday MqlRates.",
            copyBufferExample = "for(int i=0; i<barsToday; i++){ sumPV += ((r[i].high+r[i].low+r[i].close)/3.0)*r[i].tick_volume; sumV += r[i].tick_volume; }",
            multiTimeframeNotes = "PERINGATAN: Jangan pernah memanggil fungsi fiktif iVWAP(). Selalu hitung manual via CopyRates!",
            crossoverAndCandleNotes = "Harga di atas VWAP = bias bullish intraday."
        ),
        TechnicalIndicatorSpec(
            id = "custom",
            name = "Custom Indicators (iCustom)",
            mql5Function = "iCustom(_Symbol, tf, \"NamaIndikator\", param1, param2, ...)",
            formulaSummary = "Memuat file indikator .ex5 eksternal dari folder MQL5/Indicators.",
            parameters = "Sesuai urutan parameter input indikator target.",
            bufferIndices = "BufferIndex 0..N sesuai indeks Data Window di MT5.",
            copyBufferExample = "hCustom = iCustom(_Symbol, _Period, InpIndName, InpParam1); CopyBuffer(hCustom, InpBufferIdx, 0, 3, buf);",
            multiTimeframeNotes = "Selalu periksa hCustom != INVALID_HANDLE di OnInit() dan panggil IndicatorRelease(hCustom) di OnDeinit().",
            crossoverAndCandleNotes = "Pastikan file .ex5 tersedia di folder Indicators MT5 saat backtest/live."
        )
    )
}
