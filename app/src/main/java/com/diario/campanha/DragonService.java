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
import android.view.Gravity;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;
import java.util.Random;

public class DragonService extends Service {
  WindowManager wm;
  TextView dragon;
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
    nm.createNotificationChannel(new NotificationChannel("dragao", "Dragão Dimi", NotificationManager.IMPORTANCE_MIN));
    PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
    PendingIntent stop = PendingIntent.getService(this, 1, new Intent(this, DragonService.class).setAction("STOP"), PendingIntent.FLAG_IMMUTABLE);
    Notification n = new Notification.Builder(this, "dragao")
      .setSmallIcon(android.R.drawable.ic_menu_info_details)
      .setContentTitle("Dimi está de guarda")
      .setContentText("Toque para abrir o diário")
      .setContentIntent(open)
      .addAction(new Notification.Action.Builder(0, "Dispensar dragão", stop).build())
      .build();
    if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
    else startForeground(1, n);
  }

  void spawn() {
    float d = getResources().getDisplayMetrics().density;
    sw = getResources().getDisplayMetrics().widthPixels;
    sh = getResources().getDisplayMetrics().heightPixels;
    size = (int) (72 * d);
    wm = (WindowManager) getSystemService(WINDOW_SERVICE);
    dragon = new TextView(this);
    dragon.setText("🐉");
    dragon.setTextSize(48);
    dragon.setShadowLayer(8, 0, 4, Color.BLACK);
    dragon.setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
    lp = new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
      WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
      WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
      PixelFormat.TRANSLUCENT);
    lp.gravity = Gravity.TOP | Gravity.START;
    lp.x = sw / 2;
    lp.y = sh / 2;
    wm.addView(dragon, lp);
    fly();
  }

  void fly() {
    if (!running) return;
    final int x0 = lp.x, y0 = lp.y;
    final int x1 = rnd.nextInt(Math.max(1, sw - size));
    final int y1 = (int) (sh * 0.1) + rnd.nextInt((int) (sh * 0.7));
    anim = ValueAnimator.ofFloat(0f, 1f);
    anim.setDuration(3000 + rnd.nextInt(4000));
    anim.setInterpolator(new AccelerateDecelerateInterpolator());
    anim.addUpdateListener(a -> {
      if (!running) return;
      float t = (float) a.getAnimatedValue();
      double wave = Math.sin(t * Math.PI * 10);
      lp.x = (int) (x0 + (x1 - x0) * t);
      lp.y = (int) (y0 + (y1 - y0) * t + wave * 18);
      dragon.setRotation((float) (wave * 8));
      wm.updateViewLayout(dragon, lp);
    });
    anim.addListener(new AnimatorListenerAdapter() {
      @Override public void onAnimationEnd(Animator a) { h.postDelayed(() -> fly(), 500 + rnd.nextInt(2000)); }
    });
    anim.start();
  }

  @Override public void onDestroy() {
    running = false;
    if (anim != null) anim.cancel();
    h.removeCallbacksAndMessages(null);
    try { if (dragon != null) wm.removeView(dragon); } catch (Exception e) { }
    super.onDestroy();
  }
}
