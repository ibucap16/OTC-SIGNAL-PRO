package com.otcsignalpro;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    // Android emulator host alias. For a phone, replace with your computer's LAN IP.
    private static final String BASE_URL = "http://10.0.2.2:8000/";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private Spinner pairSpinner, timeframeSpinner;
    private TextView direction, details, status;
    private final int gold = Color.rgb(201,164,92);

    private GradientDrawable panel(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(24); d.setStroke(1, Color.rgb(48,57,67));
        return d;
    }
    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private Spinner spinner(String[] items) {
        Spinner s = new Spinner(this);
        s.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, items));
        s.setBackground(panel(Color.rgb(24,32,42)));
        return s;
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.rgb(9,13,18));
        getWindow().setNavigationBarColor(Color.rgb(9,13,18));
        LinearLayout page = new LinearLayout(this); page.setOrientation(1);
        page.setPadding(22,28,22,24); page.setBackgroundColor(Color.rgb(9,13,18));
        ScrollView scroll = new ScrollView(this); scroll.addView(page); setContentView(scroll);

        page.addView(label("◈  OTC SIGNAL PRO", 24, gold, true));
        TextView sub = label("MARKET INSIGHT  •  DEMO MODE", 11, Color.LTGRAY, true);
        sub.setPadding(2,8,0,22); page.addView(sub);

        LinearLayout selectors = new LinearLayout(this);
        pairSpinner = spinner(new String[]{"EUR/USD_OTC","GBP/USD_OTC","USD/JPY_OTC","AUD/USD_OTC","USD/CAD_OTC","EUR/GBP_OTC"});
        timeframeSpinner = spinner(new String[]{"1m","5m"});
        selectors.addView(pairSpinner, new LinearLayout.LayoutParams(0,54,1.7f));
        LinearLayout.LayoutParams timeParams = new LinearLayout.LayoutParams(0,54,1f);
        timeParams.leftMargin=10; selectors.addView(timeframeSpinner,timeParams); page.addView(selectors);

        LinearLayout card = new LinearLayout(this); card.setOrientation(1); card.setPadding(22,22,22,22);
        card.setBackground(panel(Color.rgb(17,24,32)));
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1,-2);
        cardParams.topMargin=22; page.addView(card,cardParams);
        card.addView(label("CURRENT SIGNAL",12,Color.LTGRAY,true));
        direction = label("WAITING…",36,gold,true); direction.setPadding(0,18,0,8); card.addView(direction);
        details = label("Choose a pair and generate a demo signal.",14,Color.WHITE,false); card.addView(details);
        status = label("Connecting to demo engine…",11,Color.LTGRAY,false);
        status.setPadding(0,18,0,0); card.addView(status);

        Button generate = new Button(this); generate.setText("GENERATE SIGNAL");
        generate.setTextColor(Color.rgb(9,13,18)); generate.setBackground(panel(gold));
        LinearLayout.LayoutParams btn = new LinearLayout.LayoutParams(-1,58);
        btn.topMargin=18; page.addView(generate,btn); generate.setOnClickListener(v -> loadSignal());

        TextView how = label("HOW IT WORKS",13,gold,true); how.setPadding(2,28,0,8); page.addView(how);
        page.addView(label("Example rule engine: EMA 9 / EMA 21 crossover with an RSI filter. Synthetic demo prices are used until a permitted live-data provider is connected.",14,Color.LTGRAY,false));
        TextView risk = label("RISK NOTICE",13,gold,true); risk.setPadding(2,24,0,8); page.addView(risk);
        page.addView(label("Predictions are not guarantees or financial advice. This independent app is not affiliated with Quotex and does not place trades. Demo prices are not live OTC prices.",13,Color.LTGRAY,false));
        loadSignal();
    }
    private void loadSignal() {
        status.setText("Fetching signal…");
        String pair = pairSpinner.getSelectedItem().toString();
        String tf = timeframeSpinner.getSelectedItem().toString();
        executor.execute(() -> {
            HttpURLConnection c = null;
            try {
                c = (HttpURLConnection)new URL(BASE_URL+"api/v1/signal?pair="+pair+"&timeframe="+tf).openConnection();
                c.setConnectTimeout(5000); c.setReadTimeout(5000);
                Scanner sc = new Scanner(c.getInputStream()).useDelimiter("\\A");
                JSONObject data = new JSONObject(sc.hasNext()?sc.next():"{}");
                runOnUiThread(() -> {
                    String d = data.optString("direction","WAIT");
                    direction.setText(d);
                    direction.setTextColor("BUY".equals(d)?Color.rgb(57,211,139):("SELL".equals(d)?Color.rgb(255,99,99):gold));
                    details.setText(pair+"  •  "+tf+"\nStrength: "+data.optInt("strength")+"%   RSI: "+data.optDouble("rsi")+"\n\n"+data.optString("explanation"));
                    status.setText("Source: "+data.optString("source")+"\\n"+data.optString("generated_at"));
                });
            } catch(Exception e) {
                runOnUiThread(() -> status.setText("Backend unavailable. Start FastAPI and verify BASE_URL."));
            } finally { if(c!=null)c.disconnect(); }
        });
    }
    @Override protected void onDestroy() { super.onDestroy(); executor.shutdownNow(); }
}
