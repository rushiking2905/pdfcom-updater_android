package com.example.pdfscrollerandroid;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AdActivity extends AppCompatActivity {

    private WebView webView;
    private TextView countdownText;
    private int timeLeft = 30;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ad);

        // INIT views AFTER setContentView
        webView = findViewById(R.id.webViewAd);
        countdownText = findViewById(R.id.countdownText);

        // WebView settings
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadsImagesAutomatically(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();

                // Handle intent:// redirects (important for ads)
                if (url.startsWith("intent://")) {
                    try {
                        Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                        startActivity(intent);
                    } catch (Exception ignored) {}
                    return true;
                }

                // Handle Play Store links
                if (url.startsWith("market://") || url.contains("play.google.com")) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    return true;
                }

                return false; // load inside WebView
            }
        });

        // Load Ad URL
        webView.loadUrl("https://otieu.com/4/9673572");

        // 30 sec countdown (NO SKIP)
        new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                countdownText.setText("Please wait " + timeLeft + "s | App will start after advertisement");
                timeLeft--;
            }

            @Override
            public void onFinish() {
                startActivity(new Intent(AdActivity.this, MainActivity.class));
                finish();
            }
        }.start();
    }

    // Disable back button during ad
    @Override
    public void onBackPressed() {
        // DO NOTHING (ad cannot be skipped)
    }
}
