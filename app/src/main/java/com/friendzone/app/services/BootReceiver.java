package com.friendzone.app.services;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.google.firebase.auth.FirebaseAuth;

/** Sāknēšanās uztvērējs — restartē atrašanās vietas pakalpojumu pēc ierīces atsāknēšanas,
 *  ja lietotājs iepriekš bija pieslēdzies. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        // Palaist pakalpojumu tikai ja ir pieslēgts lietotājs
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())
                && FirebaseAuth.getInstance().getCurrentUser() != null) {
            Intent serviceIntent = new Intent(context, LocationService.class);
            serviceIntent.setAction(LocationService.ACTION_START);
            context.startForegroundService(serviceIntent);
        }
    }
}
