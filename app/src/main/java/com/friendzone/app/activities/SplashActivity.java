package com.friendzone.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

/** Ielādes ekrāns — pēc 1,2 s novirza uz MainActivity (pieslēgts) vai AuthActivity (nav pieslēgts). */
@AndroidEntryPoint
public class SplashActivity extends AppCompatActivity {

    @Inject FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Izkārtojums nav nepieciešams — tikai maršrutēšana pēc 1,2 s
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Pārbauda Firebase sesiju un novirza uz atbilstošo ekrānu
            Class<?> dest = (firebaseAuth.getCurrentUser() != null)
                    ? MainActivity.class : AuthActivity.class;
            startActivity(new Intent(this, dest));
            finish();
        }, 1200);
    }
}
