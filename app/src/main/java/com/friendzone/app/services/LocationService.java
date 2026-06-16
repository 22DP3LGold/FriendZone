package com.friendzone.app.services;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.friendzone.app.R;
import com.friendzone.app.repo.LocationRepo;
import com.google.firebase.auth.FirebaseAuth;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

/** Priekšplāna pakalpojums — atjaunina atrašanās vietu ik pēc 30 sekundēm un saglabā DB un Firestore. */
@AndroidEntryPoint
public class LocationService extends Service {

    public static final String ACTION_START = "ACTION_START_LOCATION";
    public static final String ACTION_STOP  = "ACTION_STOP_LOCATION";

    private static final String CHANNEL_ID     = "location_channel";
    private static final int    NOTIFICATION_ID = 1001;

    @Inject LocationRepo   locationRepo;
    @Inject FirebaseAuth   firebaseAuth;

    private final CompositeDisposable disposables = new CompositeDisposable();

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // STOP darbība apstādina pakalpojumu, visas pārējās to palaiž
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopSelf();
        } else {
            startTracking();
        }
        return START_STICKY; // sistēma restartē pakalpojumu, ja tas tiek nogalināts
    }

    @SuppressLint("MissingPermission")
    private void startTracking() {
        createNotificationChannel();
        startForeground(NOTIFICATION_ID, buildNotification());

        String uid = firebaseAuth.getCurrentUser() != null
                ? firebaseAuth.getCurrentUser().getUid() : null;
        // Ja nav pieslēgts lietotājs, pakalpojums ir bezjēdzīgs — apstājamies
        if (uid == null) { stopSelf(); return; }

        // Abonē GPS atjauninājumus ik pēc 30 sekundēm
        disposables.add(
            locationRepo.updates(30_000L)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    loc -> locationRepo.save(uid, loc),
                    Throwable::printStackTrace
                )
        );
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "Atrašanās vietas koplietošana", NotificationManager.IMPORTANCE_LOW);
        channel.setDescription("Koplieto tavu atrašanās vietu ar draugiem");
        getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    private Notification buildNotification() {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("FriendZone")
                .setContentText("Koplieto tavu atrašanās vietu ar draugiem")
                .setSmallIcon(R.drawable.ic_location_pin)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOngoing(true)
                .build();
    }

    @Override
    public void onDestroy() { super.onDestroy(); disposables.clear(); }

    @Nullable @Override
    public IBinder onBind(Intent intent) { return null; }
}
