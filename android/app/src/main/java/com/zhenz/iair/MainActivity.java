package com.zhenz.iair;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.webkit.CookieManager;
import com.getcapacitor.BridgeActivity;
import android.os.Build;
import android.os.Bundle;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import java.util.concurrent.TimeUnit;
public class MainActivity extends BridgeActivity {

    @Override
public void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    if (Build.VERSION.SDK_INT >= 33) {
        requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    }
    WorkManager.getInstance(this).enqueueUniquePeriodicWork("air-alerts",
            ExistingPeriodicWorkPolicy.KEEP,
            new PeriodicWorkRequest.Builder(AlertWorker.class, 15, TimeUnit.MINUTES).build());
}
    // Refresh the widget when you leave the app
    @Override
    public void onStop() {
        super.onStop();
        CookieManager.getInstance().flush();
        int[] ids = AppWidgetManager.getInstance(this)
                .getAppWidgetIds(new ComponentName(this, AirWidget.class));
        sendBroadcast(new Intent(this, AirWidget.class)
                .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids));
    }
}