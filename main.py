from fastapi import FastAPI, HTTPException, Query
from fastapi.middleware.cors import CORSMiddleware
from .engine import PAIRS, build_signal

app = FastAPI(title="OTC SIGNAL PRO API", version="1.0.0",
              description="Demo technical-indicator API; not connected to Quotex.")
app.add_middleware(CORSMiddleware, allow_origins=["*"], allow_methods=["GET"],
                   allow_headers=["*"])

@app.get("/health")
def health():
    return {"status": "ok", "mode": "DEMO"}

@app.get("/api/v1/pairs")
def pairs():
    return {"pairs": PAIRS}

@app.get("/api/v1/signal")
def signal(pair: str = "EUR/USD_OTC",
           timeframe: str = Query("1m", pattern="^(1m|5m)$")):
    if pair not in PAIRS:
        raise HTTPException(status_code=400, detail="Unsupported pair")
    return build_signal(pair, timeframe)
