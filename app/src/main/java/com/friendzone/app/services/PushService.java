package com.friendzone.app.services;

import androidx.annotation.NonNull;

import com.friendzone.app.db.NotificationDao;
import com.friendzone.app.db.NotificationEntity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;
import io.reactivex.rxjava3.schedulers.Schedulers;

@AndroidEntryPoint
public class PushService extends FirebaseMessagingService {

    @Inject NotificationDao notificationDao;
    @Inject FirebaseAuth    firebaseAuth;

    @Override
    public void onNewToken(@NonNull String token) {
        // TODO: send token to Firestore for targeted push delivery
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        String uid = firebaseAuth.getCurrentUser() != null
                ? firebaseAuth.getCurrentUser().getUid() : null;
        if (uid == null) return;

        Map<String, String> data = message.getData();
        String title = message.getNotification() != null
                ? message.getNotification().getTitle() : data.get("title");
        String body  = message.getNotification() != null
                ? message.getNotification().getBody()  : data.get("body");
        if (title == null || body == null) return;

        NotificationEntity n = new NotificationEntity();
        n.recipientUid = uid;
        n.type         = data.containsKey("type") ? data.get("type") : "system";
        n.title        = title;
        n.body         = body;
        n.deepLinkData = data.containsKey("deepLink") ? data.get("deepLink") : null;

        notificationDao.insert(n).subscribeOn(Schedulers.io()).subscribe();
    }
}
