package com.young.wordquest;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.util.Locale;

public class MainActivity extends Activity {
    private WebView webView;
    private TextToSpeech tts;
    private volatile boolean ttsReady = false;

    public class TtsBridge {
        @JavascriptInterface
        public void speak(String text) {
            if (ttsReady && tts != null && text != null && !text.isEmpty()) {
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "wordquest");
            }
        }

        @JavascriptInterface
        public void stop() {
            if (tts != null) {
                try { tts.stop(); } catch (Exception ignored) {}
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS && tts != null) {
                int result = tts.setLanguage(Locale.US);
                ttsReady = result != TextToSpeech.LANG_MISSING_DATA
                        && result != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        webView.addJavascriptInterface(new TtsBridge(), "AndroidTTS");
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                // Android WebView has no speechSynthesis; polyfill it via native TTS.
                String js = "(function(){"
                        + "if(!('speechSynthesis' in window) || !window.speechSynthesis"
                        + " || typeof window.speechSynthesis.speak !== 'function'){"
                        + "window.speechSynthesis={"
                        + "speak:function(u){try{AndroidTTS.speak(u&&u.text?u.text:String(u));}catch(e){}},"
                        + "cancel:function(){try{AndroidTTS.stop();}catch(e){}},"
                        + "pause:function(){},resume:function(){},"
                        + "getVoices:function(){return[];},"
                        + "speaking:false,pending:false,paused:false};"
                        + "if(typeof SpeechSynthesisUtterance==='undefined'){"
                        + "window.SpeechSynthesisUtterance=function(t){this.text=t||'';};}"
                        + "}})();";
                view.evaluateJavascript(js, null);
            }
        });

        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            try { tts.stop(); tts.shutdown(); } catch (Exception ignored) {}
            tts = null;
        }
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
