package com.diario.campanha;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.os.PowerManager;
import android.view.Gravity;
import android.view.View;
import android.view.MotionEvent;
import android.webkit.WebView;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;
import java.util.Random;

public class DragonService extends Service {
  WindowManager wm;
  WebView dragon;
  int gen;
  String cur;
  long since = System.currentTimeMillis();
  float dens;
  WindowManager.LayoutParams lp;
  ValueAnimator anim;
  final Handler h = new Handler(Looper.getMainLooper());
  final Random rnd = new Random();
  int sw, sh, size;
  boolean running;

  @Override public IBinder onBind(Intent i) { return null; }

  @Override public int onStartCommand(Intent i, int flags, int id) {
    if (i != null && "STOP".equals(i.getAction())) { stopSelf(); return START_NOT_STICKY; }
    goForeground();
    if (!running) { running = true; spawn(); }
    return START_STICKY;
  }

  void goForeground() {
    NotificationManager nm = getSystemService(NotificationManager.class);
    nm.createNotificationChannel(new NotificationChannel("dragao", "Tip", NotificationManager.IMPORTANCE_MIN));
    PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
    PendingIntent stop = PendingIntent.getService(this, 1, new Intent(this, DragonService.class).setAction("STOP"), PendingIntent.FLAG_IMMUTABLE);
    Notification n = new Notification.Builder(this, "dragao")
      .setSmallIcon(android.R.drawable.ic_menu_info_details)
      .setContentTitle("Tip está de guarda")
      .setContentText("Toque para abrir o diário")
      .setContentIntent(open)
      .addAction(new Notification.Action.Builder(0, "Dispensar o Tip", stop).build())
      .build();
    if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
    else startForeground(1, n);
  }

  static final java.util.List<String> BR = java.util.Arrays.asList("com.android.chrome", "org.mozilla.firefox", "org.mozilla.firefox_beta", "com.sec.android.app.sbrowser", "com.opera.browser", "com.opera.mini.native", "com.microsoft.emmx", "com.brave.browser", "com.duckduckgo.mobile.android", "com.google.android.apps.chrome", "com.kiwibrowser.browser", "com.vivaldi.browser", "com.mi.globalbrowser", "com.android.browser");

  void js(String c) { if (dragon != null) dragon.evaluateJavascript(c, null); }

  boolean fg() {
    try {
      UsageStatsManager u = (UsageStatsManager) getSystemService(USAGE_STATS_SERVICE);
      long n = System.currentTimeMillis();
      UsageEvents e = u.queryEvents(since, n);
      UsageEvents.Event ev = new UsageEvents.Event();
      while (e.hasNextEvent()) {
        e.getNextEvent(ev);
        if (ev.getEventType() == UsageEvents.Event.ACTIVITY_RESUMED) cur = ev.getPackageName();
        else if (ev.getEventType() == UsageEvents.Event.ACTIVITY_PAUSED && ev.getPackageName().equals(cur)) cur = null;
      }
      since = n;
    } catch (Exception ex) { }
    return cur != null && BR.contains(cur);
  }

  static DragonService inst;
  static final int HIDE = 0, ROAM = 1, CORNER = 2;
  int mode = ROAM, bigW;
  long onSince, lastSay;
  final Runnable chk = () -> check();

  int mode() { return MainActivity.visible ? HIDE : (fg() ? CORNER : ROAM); }

  void spawn() {
    dens = getResources().getDisplayMetrics().density;
    sw = getResources().getDisplayMetrics().widthPixels;
    sh = getResources().getDisplayMetrics().heightPixels;
    size = (int) (100 * dens);
    bigW = (int) (220 * dens);
    wm = (WindowManager) getSystemService(WINDOW_SERVICE);
    dragon = new WebView(this);
    dragon.getSettings().setJavaScriptEnabled(true);
    dragon.setBackgroundColor(Color.TRANSPARENT);
    dragon.setVerticalScrollBarEnabled(false);
    dragon.loadUrl("file:///android_asset/dragon.html");
    dragon.setOnTouchListener((v, ev) -> {
      if (ev.getAction() == MotionEvent.ACTION_UP) startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
      return true;
    });
    lp = new WindowManager.LayoutParams(size, size,
      WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
      WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
      PixelFormat.TRANSLUCENT);
    lp.gravity = Gravity.TOP | Gravity.START;
    lp.x = sw / 2;
    lp.y = sh / 2;
    wm.addView(dragon, lp);
    inst = this;
    mode = mode();
    apply();
    h.postDelayed(tick, 1000);
  }

  void go(int x1, int y1, long dur, int arc, Runnable end) {
    if (anim != null) { anim.removeAllListeners(); anim.cancel(); }
    final int x0 = lp.x, y0 = lp.y;
    js("D.dir=" + (x1 < x0 ? -1 : 1));
    anim = ValueAnimator.ofFloat(0f, 1f);
    anim.setDuration(dur);
    anim.setInterpolator(new AccelerateDecelerateInterpolator());
    anim.addUpdateListener(a -> {
      float t = (float) a.getAnimatedValue();
      lp.x = (int) (x0 + (x1 - x0) * t);
      lp.y = (int) (y0 + (y1 - y0) * t - arc * 4 * t * (1 - t));
      if (running) wm.updateViewLayout(dragon, lp);
    });
    anim.addListener(new AnimatorListenerAdapter() {
      @Override public void onAnimationEnd(Animator a) { if (end != null) end.run(); }
    });
    anim.start();
  }

  void roam(int g) {
    if (!running || mode != ROAM || g != gen) return;
    Runnable next = () -> h.postDelayed(() -> roam(g), 200);
    int b = rnd.nextInt(3);
    int tx = rnd.nextInt(Math.max(1, sw - bigW)), ty = (int) (sh * 0.08) + rnd.nextInt((int) (sh * 0.7));
    if (b == 0) { js("D.pose='float'"); go(tx, ty, 5000 + rnd.nextInt(3000), 0, next); }
    else if (b == 1) { js("D.pose='jump'"); hop(g, 3 + rnd.nextInt(4), next); }
    else { js("D.pose='sharp'"); h.postDelayed(next, 5000 + rnd.nextInt(3000)); }
  }

  void hop(int g, int n, Runnable end) {
    if (!running || mode != ROAM || g != gen) return;
    if (n == 0) { end.run(); return; }
    int dx = (rnd.nextBoolean() ? 1 : -1) * (int) ((60 + rnd.nextInt(90)) * dens);
    int x1 = Math.max(0, Math.min(sw - bigW, lp.x + dx));
    int y1 = Math.max(0, Math.min(sh - size, lp.y + (int) ((rnd.nextInt(60) - 30) * dens)));
    go(x1, y1, 650, (int) (70 * dens), () -> h.postDelayed(() -> hop(g, n - 1, end), 120));
  }

  void apply() {
    gen++;
    final int g = gen;
    if (mode == HIDE) { dragon.setVisibility(View.GONE); return; }
    dragon.setVisibility(View.VISIBLE);
    if (mode == CORNER) { js("D.pose='float'"); go(0, (int) (28 * dens), 1200, 0, () -> js("D.dir=1;D.pose='sharp'")); }
    else roam(g);
  }

  void speak() {
    if (mode == HIDE || dragon == null) return;
    String n = getSharedPreferences("d", 0).getString("nome", "amiga");
    String[] p = {"%s, já faz 20 minutos de tela! Que tal descansar os olhos um pouquinho?", "Ei, %s! Levanta, estica as pernas e bebe uma água. Eu espero aqui!", "%s, o mundo lá fora também tem aventuras. Respira fundo!", "Já são 20 minutos, %s! O Tip está de olho em você, amiga.", "Hora de piscar, %s! Seus olhos agradecem.", "%s, que tal uma pausa? Eu afio a faca enquanto isso!"};
    lp.width = bigW;
    wm.updateViewLayout(dragon, lp);
    js("D.say(" + org.json.JSONObject.quote(String.format(p[rnd.nextInt(p.length)], n)) + ")");
    h.postDelayed(() -> { lp.width = size; js("D.say('')"); if (running) wm.updateViewLayout(dragon, lp); }, 7000);
  }

  void check() {
    if (!running) return;
    int m = mode();
    if (m != mode) { mode = m; apply(); }
    PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
    long n = System.currentTimeMillis();
    if (pm.isInteractive()) {
      if (onSince == 0) { onSince = n; lastSay = n; }
      else if (n - lastSay >= 20 * 60000L) { lastSay = n; speak(); }
    } else onSince = 0;
  }

  final Runnable tick = new Runnable() {
    public void run() { if (!running) return; check(); h.postDelayed(this, 1000); }
  };

  @Override public void onDestroy() {
    running = false;
    inst = null;
    if (anim != null) anim.cancel();
    h.removeCallbacksAndMessages(null);
    try { if (dragon != null) wm.removeView(dragon); } catch (Exception e) { }
    super.onDestroy();
  }
}
