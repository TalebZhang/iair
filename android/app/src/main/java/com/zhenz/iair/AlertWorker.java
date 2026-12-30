package com.zhenz.iair;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.webkit.CookieManager;
import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import org.json.JSONArray;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

public class AlertWorker extends Worker {
    private static final String SERVER = "http://10.0.2.2:3000";

    public AlertWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        NotificationManagerCompat manager = NotificationManagerCompat.from(context);
        String cookie = CookieManager.getInstance().getCookie(SERVER);
        if (cookie == null || !manager.areNotificationsEnabled()) return Result.success();
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(SERVER + "/api/my-alerts").openConnection();
            c.setRequestProperty("Cookie", cookie);
            c.setConnectTimeout(15000);
            c.setReadTimeout(30000);
            if (c.getResponseCode() == 401) return Result.success();

            JSONArray alerts;
            try (Scanner s = new Scanner(c.getInputStream(), "UTF-8").useDelimiter("\\A")) {
                alerts = new JSONArray(s.next());
            }
            if (Build.VERSION.SDK_INT >= 26) {
                context.getSystemService(NotificationManager.class).createNotificationChannel(
                        new NotificationChannel("air", "Air alerts", NotificationManager.IMPORTANCE_HIGH));
            }
            SharedPreferences prefs = context.getSharedPreferences("air", Context.MODE_PRIVATE);
            Set<String> before = prefs.getStringSet("over", new HashSet<>());
            Set<String> now = new HashSet<>();
            PendingIntent open = PendingIntent.getActivity(context, 1,
                    new Intent(context, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);

            for (int i = 0; i < alerts.length(); i++) {
                JSONObject a = alerts.getJSONObject(i);
                String id = a.getString("id");
                now.add(id);
                if (before.contains(id)) continue; // already notified
                manager.notify(id.hashCode(), new NotificationCompat.Builder(context, "air")
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(a.getString("title"))
                        .setContentText(a.getString("body"))
                        .setContentIntent(open)
                        .setAutoCancel(true)
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .build());
            }
            prefs.edit().putStringSet("over", now).apply();
            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }
}