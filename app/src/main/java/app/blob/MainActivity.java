package app.blob;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.InputStream;
import java.util.Scanner;

public class MainActivity extends Activity {
    private ValueCallback<Uri[]> secim;

    @Override
    protected void onActivityResult(int istek, int sonuc, Intent veri) {
        if (istek == 1 && secim != null) {
            secim.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(sonuc, veri));
            secim = null;
        }
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        WebView web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(new Simge(), "Simge");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl()));
                return true;
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> geri, FileChooserParams p) {
                if (secim != null) secim.onReceiveValue(null);
                secim = geri;
                try {
                    startActivityForResult(p.createIntent(), 1);
                } catch (Exception e) {
                    secim = null;
                    return false;
                }
                return true;
            }
        });
        setContentView(web);
        try (InputStream in = getAssets().open("index.html")) {
            String html = new Scanner(in, "UTF-8").useDelimiter("\\A").next();
            web.loadDataWithBaseURL("https://blob.app/", html, "text/html", "UTF-8", null);
        } catch (Exception e) {
            web.loadData("Blob acilamadi", "text/plain", "UTF-8");
        }
    }

    class Simge {
        @JavascriptInterface
        public void sec(int secilen) {
            if (secilen < 0 || secilen > 2) return;
            set(secilen, PackageManager.COMPONENT_ENABLED_STATE_ENABLED);
            for (int i = 0; i < 3; i++) {
                if (i != secilen) set(i, PackageManager.COMPONENT_ENABLED_STATE_DISABLED);
            }
        }

        private void set(int i, int durum) {
            getPackageManager().setComponentEnabledSetting(
                new ComponentName(MainActivity.this, "app.blob.L" + i), durum, PackageManager.DONT_KILL_APP);
        }
    }
}
