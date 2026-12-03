package com.example.course2tp.ui.common;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.course2tp.App;
import com.example.course2tp.R;
import com.example.course2tp.core.Extras;
import com.example.course2tp.data.model.PracticalWork;
import com.example.course2tp.ui.student.WorkspaceActivity;

public final class CorrectionNotifier {
    private CorrectionNotifier() { }

    @SuppressLint("MissingPermission")
    public static void show(Context context, PracticalWork work) {
        if (work == null) return;
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(context,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        Intent intent = new Intent(context, WorkspaceActivity.class);
        intent.putExtra(Extras.WORK_ID, work.id);
        PendingIntent pending = PendingIntent.getActivity(context, (int) work.id, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        Notification notification = new NotificationCompat.Builder(context,
                App.CHANNEL_CORRECTIONS)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(context.getString(R.string.notif_title))
                .setContentText(context.getString(R.string.notif_text, work.title))
                .setContentIntent(pending)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build();
        NotificationManagerCompat.from(context).notify((int) work.id, notification);
    }
}