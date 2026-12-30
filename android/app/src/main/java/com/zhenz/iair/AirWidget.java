package com.zhenz.iair;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.webkit.CookieManager;
import android.widget.RemoteViews;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class AirWidget extends AppWidgetProvider {
    private static final String SERVER = "http://10.0.2.2:3000";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        String cookie = CookieManager.getInstance().getCookie(SERVER);
        PendingResult pending = goAsync();
        new Thread(() -> {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.air_widget);
            views.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(context, 0,
                    new Intent(context, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(SERVER + "/api/widget").openConnection();
                c.setConnectTimeout(4000);
                c.setReadTimeout(4000);
                if (cookie != null) c.setRequestProperty("Cookie", cookie);
                try (Scanner s = new Scanner(c.getInputStream(), "UTF-8").useDelimiter("\\A")) {
                    JSONObject j = new JSONObject(s.next());
                    views.setTextViewText(R.id.city, j.getString("name"));
                    views.setTextViewText(R.id.aqi, j.getString("aqi"));
                    views.setTextViewText(R.id.label, j.getString("label"));
                    views.setTextViewText(R.id.pm25, j.getString("pm25"));
                    views.setTextViewText(R.id.weather, j.getString("weather"));
                    views.setInt(R.id.top, "setBackgroundColor", Color.parseColor(j.getString("color")));
                }
            } catch (Exception e) {
                views.setTextViewText(R.id.city, "Open iAir to load");
            }
            manager.updateAppWidget(ids, views);
            pending.finish();
        }).start();
    }
}