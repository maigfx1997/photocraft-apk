package ai.storyteller.photocraft.android;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.ViewGroup;
import android.webkit.*;
import android.widget.Toast;
import java.io.*;

public class MainActivity extends Activity {
    static final String HOST = "appassets.androidplatform.net";
    WebView web; ValueCallback<Uri[]> chooser; OutputStream saveOut;

    // Saves blob/data downloads (exported images) to the Downloads folder.
    static final String HOOK =
      "(function(){if(window.__pcHook)return;window.__pcHook=1;"
      + "var orig=HTMLAnchorElement.prototype.click;"
      + "async function send(a){try{var r=await fetch(a.href);var b=await r.blob();var n=a.download||'photocraft.png';"
      + "AndroidBridge.begin(n,b.type||'application/octet-stream');var S=786432;"
      + "for(var o=0;o<b.size;o+=S){var buf=await b.slice(o,o+S).arrayBuffer();var u=new Uint8Array(buf);var s='';"
      + "for(var i=0;i<u.length;i+=8192){s+=String.fromCharCode.apply(null,u.subarray(i,i+8192));}"
      + "AndroidBridge.chunk(btoa(s));}AndroidBridge.end();}catch(e){AndroidBridge.fail(String(e));}}"
      + "HTMLAnchorElement.prototype.click=function(){if(this.hasAttribute('download')&&/^(blob:|data:)/.test(this.href)){send(this);return;}return orig.apply(this,arguments);};"
      + "})();";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT < 29 && checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != 0)
            requestPermissions(new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
        web = new WebView(this);
        web.setFitsSystemWindows(true);
        setContentView(web, new ViewGroup.LayoutParams(-1, -1));
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false);
        web.addJavascriptInterface(new Bridge(), "AndroidBridge");
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (!HOST.equals(u.getHost())) return null;
                String p = u.getPath();
                if (p == null || p.equals("/") || p.isEmpty()) p = "/index.html";
                p = p.substring(1);
                if (p.startsWith("assets/")) p = p.substring(7);
                if (p.startsWith("www/")) p = p.substring(4);
                if (p.contains("..")) return notFound();
                try {
                    InputStream in = getAssets().open("www/" + p);
                    WebResourceResponse res = new WebResourceResponse(mime(p), p.endsWith(".wasm") ? null : "utf-8", in);
                    java.util.HashMap<String, String> h = new java.util.HashMap<>();
                    h.put("Cache-Control", "no-cache");
                    h.put("Access-Control-Allow-Origin", "*");
                    res.setResponseHeaders(h);
                    return res;
                } catch (IOException e) { return notFound(); }
            }
            @Override public void onPageStarted(WebView v, String url, android.graphics.Bitmap f) { v.evaluateJavascript(HOOK, null); }
            @Override public void onPageFinished(WebView v, String url) { v.evaluateJavascript(HOOK, null); }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (chooser != null) chooser.onReceiveValue(null);
                chooser = cb;
                try { startActivityForResult(p.createIntent(), 77); } catch (Exception e) { chooser = null; return false; }
                return true;
            }
        });
        web.loadUrl("https://" + HOST + "/index.html");
    }

    static String mime(String p) {
        if (p.endsWith(".html")) return "text/html";
        if (p.endsWith(".js")) return "text/javascript";
        if (p.endsWith(".wasm")) return "application/wasm";
        if (p.endsWith(".css")) return "text/css";
        if (p.endsWith(".json")) return "application/json";
        if (p.endsWith(".png")) return "image/png";
        if (p.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    WebResourceResponse notFound() {
        WebResourceResponse r = new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
        r.setStatusCodeAndReasonPhrase(404, "Not Found");
        return r;
    }

    @Override protected void onActivityResult(int req, int res, Intent d) {
        if (req == 77 && chooser != null) {
            Uri[] r = null;
            if (res == RESULT_OK && d != null) r = WebChromeClient.FileChooserParams.parseResult(res, d);
            chooser.onReceiveValue(r); chooser = null;
        }
    }

    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }

    class Bridge {
        @JavascriptInterface public void begin(String name, String mime) {
            try {
                name = name.replaceAll("[\\\\/:*?\"<>|]", "_");
                if (Build.VERSION.SDK_INT >= 29) {
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.Downloads.DISPLAY_NAME, name); cv.put(MediaStore.Downloads.MIME_TYPE, mime);
                    cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                    Uri su = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                    saveOut = getContentResolver().openOutputStream(su);
                } else {
                    File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS); dir.mkdirs();
                    saveOut = new FileOutputStream(new File(dir, name));
                }
                final String n = name;
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Saving " + n + "...", Toast.LENGTH_SHORT).show());
            } catch (Exception e) { fail(e.toString()); }
        }
        @JavascriptInterface public void chunk(String b64) {
            try { if (saveOut != null) saveOut.write(Base64.decode(b64, Base64.DEFAULT)); } catch (Exception e) { fail(e.toString()); }
        }
        @JavascriptInterface public void end() {
            try { if (saveOut != null) { saveOut.close(); saveOut = null; } } catch (Exception e) {}
            runOnUiThread(() -> Toast.makeText(MainActivity.this, "Saved to Downloads", Toast.LENGTH_LONG).show());
        }
        @JavascriptInterface public void fail(String m) {
            try { if (saveOut != null) saveOut.close(); } catch (Exception e) {}
            saveOut = null;
            runOnUiThread(() -> Toast.makeText(MainActivity.this, "Save failed: " + m, Toast.LENGTH_LONG).show());
        }
    }
}
