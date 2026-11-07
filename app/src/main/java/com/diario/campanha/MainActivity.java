package com.diario.campanha;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.AppOpsManager;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Toast;
import java.io.OutputStream;

public class MainActivity extends Activity {
  static boolean askedOverlay = false, askedUsage = false, visible = false;
  WebView web;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    web = new WebView(this);
    setContentView(web);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onJsAlert(WebView v, String u, String m, JsResult r) {
        new AlertDialog.Builder(MainActivity.this).setMessage(m)
          .setPositiveButton("OK", (d, w) -> r.confirm())
          .setOnCancelListener(d -> r.confirm()).show();
        return true;
      }
    });
    web.addJavascriptInterface(new Object() {
      @JavascriptInterface public void setName(String n) { getSharedPreferences("d", 0).edit().putString("nome", n).apply(); }
      @JavascriptInterface public void saveCsv(String name, String text) {
        try {
          ContentValues cv = new ContentValues();
          cv.put(MediaStore.Downloads.DISPLAY_NAME, name);
          cv.put(MediaStore.Downloads.MIME_TYPE, "text/csv");
          cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
          Uri u = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
          OutputStream o = getContentResolver().openOutputStream(u);
          o.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
          o.write(text.getBytes("UTF-8"));
          o.close();
          runOnUiThread(() -> Toast.makeText(MainActivity.this, "Salvo na pasta Downloads", Toast.LENGTH_LONG).show());
        } catch (Exception e) {
          runOnUiThread(() -> Toast.makeText(MainActivity.this, "Erro ao salvar: " + e.getMessage(), Toast.LENGTH_LONG).show());
        }
      }
    }, "Android");
    web.loadUrl("file:///android_asset/index.html");
    if (Build.VERSION.SDK_INT >= 33)
      requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
  }

  @Override protected void onPause() { visible = false; if (DragonService.inst != null) DragonService.inst.h.post(DragonService.inst.chk); super.onPause(); }

  @Override protected void onResume() {
    super.onResume();
    visible = true;
    if (DragonService.inst != null) DragonService.inst.h.post(DragonService.inst.chk);
    if (Settings.canDrawOverlays(this)) {
      startForegroundService(new Intent(this, DragonService.class));
      AppOpsManager ao = (AppOpsManager) getSystemService(APP_OPS_SERVICE);
      boolean ok = ao.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), getPackageName()) == AppOpsManager.MODE_ALLOWED;
      if (!ok && !askedUsage) { askedUsage = true; startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)); }
    } else if (!askedOverlay) {
      askedOverlay = true;
      startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
    }
  }
}
