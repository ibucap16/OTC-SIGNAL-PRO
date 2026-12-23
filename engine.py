import random
from datetime import datetime, timezone

PAIRS = ["EUR/USD_OTC", "GBP/USD_OTC", "USD/JPY_OTC",
         "AUD/USD_OTC", "USD/CAD_OTC", "EUR/GBP_OTC"]

def ema(values, period):
    alpha = 2 / (period + 1)
    out = [values[0]]
    for x in values[1:]:
        out.append(alpha * x + (1-alpha) * out[-1])
    return out

def rsi(values, period=14):
    changes = [values[i] - values[i-1] for i in range(1, len(values))]
    gains = [max(x, 0) for x in changes]
    losses = [max(-x, 0) for x in changes]
    avg_gain = sum(gains[-period:]) / period
    avg_loss = sum(losses[-period:]) / period
    if avg_loss == 0:
        return 100.0
    rs = avg_gain / avg_loss
    return 100 - 100/(1+rs)

def demo_candles(pair, count=80):
    # Synthetic prices for UI testing only; not real market data.
    seed = sum(map(ord, pair)) + int(datetime.now(timezone.utc).timestamp() // 60)
    rng = random.Random(seed)
    price = 150.0 if "JPY" in pair else 1.08
    drift = rng.uniform(-0.00003, 0.00003) * price
    closes = []
    for _ in range(count):
        price += drift + rng.uniform(-0.00035, 0.00035) * price
        closes.append(price)
    return closes

def build_signal(pair, timeframe):
    closes = demo_candles(pair)
    fast, slow = ema(closes, 9), ema(closes, 21)
    current_rsi = rsi(closes)
    direction, reason = "WAIT", "No clear EMA and RSI confirmation."
    if fast[-1] > slow[-1] and 48 <= current_rsi <= 68:
        direction, reason = "BUY", "EMA 9 above EMA 21 with RSI momentum confirmation."
    elif fast[-1] < slow[-1] and 32 <= current_rsi <= 52:
        direction, reason = "SELL", "EMA 9 below EMA 21 with RSI momentum confirmation."
    strength = min(95, max(50, int(55 + abs(current_rsi-50)*0.5)))
    if direction == "WAIT":
        strength = min(strength, 60)
    return {
        "pair": pair, "timeframe": timeframe, "direction": direction,
        "strength": strength, "rsi": round(current_rsi, 2),
        "ema_fast": round(fast[-1], 6), "ema_slow": round(slow[-1], 6),
        "generated_at": datetime.now(timezone.utc).isoformat(),
        "source": "SYNTHETIC_DEMO_DATA", "explanation": reason,
        "disclaimer": "Demo only; not live OTC data, financial advice, or a guarantee."
    }
