# OTC SIGNAL PRO
Java Android frontend + Python FastAPI backend starter.

**Important:** This is an independent demo, not an official Quotex app. The backend generates synthetic sample prices, not live Quotex OTC prices. Signals are educational rule-based examples, not guaranteed predictions or financial advice. It does not place trades.

## Backend
Requires Python 3.10+.
```bash
cd backend
python -m venv .venv
# Windows: .venv\\Scripts\\activate
# macOS/Linux: source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8000
```
API docs: http://127.0.0.1:8000/docs

## Android APK
Open `android/` in Android Studio (JDK 17, Android SDK 35), wait for Gradle sync, then Build > Build Bundle(s) / APK(s) > Build APK(s). Debug APK: `android/app/build/outputs/apk/debug/app-debug.apk`.

The emulator uses `http://10.0.2.2:8000/`. For a physical phone, change BASE_URL in MainActivity.java to your computer's LAN IP (for example `http://192.168.1.20:8000/`) and keep both devices on the same Wi-Fi.

For production, use HTTPS, authentication, restricted CORS, secure secrets, rate limiting, and a licensed market-data provider. Replace the synthetic demo feed in `backend/app/engine.py` only with a documented provider API that permits your use. Test on historical data and paper-trade before relying on any signal.
