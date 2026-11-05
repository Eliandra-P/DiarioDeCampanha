package com.diario.campanha;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

public class BootReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent i) {
    if (Settings.canDrawOverlays(c)) c.startForegroundService(new Intent(c, DragonService.class));
  }
}
