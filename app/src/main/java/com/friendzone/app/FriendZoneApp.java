package com.friendzone.app;

import android.app.Application;
import android.content.SharedPreferences;
import com.friendzone.app.db.AppDatabase;
import com.friendzone.app.db.Seeder;
import com.google.firebase.FirebaseApp;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;

import dagger.hilt.android.HiltAndroidApp;

/** Lietojumprogrammas ieejas punkts — Hilt iespējo atkarību ievadīšanu visā projektā. */
@HiltAndroidApp
public class FriendZoneApp extends android.app.Application {

    // Palielini šo skaitli, lai nākamajā palaišanā atjaunotu katalogu (spēles, sasniegumi, uzlīmes, rāmji)
    private static final int CATALOG_VERSION = 4;

    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseApp.initializeApp(this);
        FirebaseAppCheck firebaseAppCheck = FirebaseAppCheck.getInstance();
        firebaseAppCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance());
        refreshCatalogIfNeeded();
    }

    private void refreshCatalogIfNeeded() {
        SharedPreferences prefs = getSharedPreferences("friendzone_prefs", MODE_PRIVATE);
        int seenVersion = prefs.getInt("catalog_version", 0);
        if (seenVersion >= CATALOG_VERSION) return;
        AppDatabase.IO.execute(() -> {
            try {
                Seeder.refreshCatalog(AppDatabase.get(this));
                prefs.edit().putInt("catalog_version", CATALOG_VERSION).apply();
            } catch (Exception e) {
                android.util.Log.e("FriendZoneApp", "Catalog refresh failed", e);
            }
        });
    }
}
