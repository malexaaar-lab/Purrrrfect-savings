package ph.purrfect.savings;

import android.Manifest;
import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.content.pm.PackageManager;
import android.view.View;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView webView;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(android.graphics.Color.rgb(247,243,251));
        getWindow().setNavigationBarColor(android.graphics.Color.rgb(247,243,251));
        if (Build.VERSION.SDK_INT >= 23) getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        webView = new WebView(this);
        webView.setBackgroundColor(android.graphics.Color.rgb(247,243,251));
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new ReminderBridge(this), "AndroidReminder");
        setContentView(webView);
        webView.loadUrl("file:///android_asset/index.html");
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 71);
        }
    }
    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
    public static class ReminderBridge {
        private final MainActivity activity;
        ReminderBridge(MainActivity a) { activity = a; }
        @JavascriptInterface public boolean scheduleDaily(String time) {
            String[] parts = time.split(":");
            if (parts.length != 2) return false;
            try {
                int h = Integer.parseInt(parts[0]), m = Integer.parseInt(parts[1]);
                if (h < 0 || h > 23 || m < 0 || m > 59) return false;
                ReminderScheduler.schedule(activity, h, m);
                return true;
            } catch (Exception e) { return false; }
        }
        @JavascriptInterface public void cancelDaily() { ReminderScheduler.cancel(activity); }
    }
}
