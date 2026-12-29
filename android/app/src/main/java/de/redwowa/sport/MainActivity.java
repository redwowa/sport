package de.redwowa.sport;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.util.Locale;

// Спорт: zeigt die App von GitHub Pages im Vollbild. Neue Versionen kommen automatisch über die Webseite.
public class MainActivity extends Activity {
    static final String HOST = "redwowa.github.io";
    static final String URL = "https://redwowa.github.io/sport/";
    WebView web;
    TextToSpeech tts;
    volatile boolean ttsReady = false;
    volatile String pending = null;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setTextZoom(100);
        s.setSupportZoom(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        web.addJavascriptInterface(new Bridge(), "AndroidApp");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (HOST.equals(u.getHost())) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception e) { }
                return true;
            }
        });
        tts = new TextToSpeech(this, st -> {
            if (st == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.GERMANY); ttsReady = true;
                String p = pending; pending = null;
                if (p != null) tts.speak(p, TextToSpeech.QUEUE_ADD, null, "sport0");
            }
        });
        setContentView(web);
        if (b == null || web.restoreState(b) == null) web.loadUrl(URL);
    }

    @Override protected void onSaveInstanceState(Bundle o) { super.onSaveInstanceState(o); web.saveState(o); }

    // Zurück-Taste: erst innerhalb der App zurück, auf der Startansicht App verlassen
    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }

    @Override protected void onDestroy() { if (tts != null) tts.shutdown(); if (web != null) web.destroy(); super.onDestroy(); }

    class Bridge {
        @JavascriptInterface public void speak(String text, String lang, float rate) {
            if (text == null) return;
            if (!ttsReady) { pending = text; return; }
            try { tts.setLanguage(Locale.forLanguageTag(lang == null || lang.isEmpty() ? "de-DE" : lang)); } catch (Exception e) { }
            tts.setSpeechRate(rate > 0 ? rate : 1f);
            tts.speak(text, TextToSpeech.QUEUE_ADD, null, "sport" + System.nanoTime());
        }
        @JavascriptInterface public void stopSpeak() { if (ttsReady) tts.stop(); }
        @JavascriptInterface public void keepAwake(final boolean on) {
            runOnUiThread(() -> {
                if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            });
        }
    }
}
