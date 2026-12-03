package com.example.course2tp;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.util.Log;

import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;

public class App extends Application {

    public static final String CHANNEL_CORRECTIONS = "corrections";
    public static volatile boolean pdfBoxReady = false;

    @Override
    public void onCreate() {
        super.onCreate();
        initPdfBox();
        createNotificationChannel();
    }

    private void initPdfBox() {
        try {
            PDFBoxResourceLoader.init(getApplicationContext());
            pdfBoxReady = true;
        } catch (Throwable t) {
            Log.e("App", "PDFBox failed to initialise", t);
        }
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_CORRECTIONS,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(getString(R.string.notif_channel_desc));
        getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }
}