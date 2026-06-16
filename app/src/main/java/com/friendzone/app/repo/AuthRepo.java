package com.friendzone.app.repo;
import android.util.Log;

import java.util.*;

import com.friendzone.app.db.*;
import com.friendzone.app.util.Resource;
import java.util.concurrent.atomic.AtomicBoolean;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.*;

import java.util.concurrent.TimeUnit;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

/** Autentifikācijas repozitorijs — Google/e-pasta pierakstīšanās, reģistrācija, Firestore sinhronizācija. */
@Singleton
public class AuthRepo {
    private final FirebaseAuth      auth;
    private final FirebaseFirestore db;
    private final UserDao           userDao;
    private final LoginStreakDao    streakDao;
    private final AppDatabase       appDb;
    // Nodrošina, ka seedAdminData tiek izsaukts tikai vienu reizi sesijā
    private final AtomicBoolean adminSeeded = new AtomicBoolean(false);

    @Inject
    public AuthRepo(FirebaseAuth auth, FirebaseFirestore db, UserDao userDao, LoginStreakDao streakDao, AppDatabase appDb){
        this.auth=auth; this.db=db; this.userDao=userDao; this.streakDao=streakDao; this.appDb=appDb;
    }

    /** Atgriež pašlaik pieslēgto Firebase lietotāju vai null. */
    public FirebaseUser current(){return auth.getCurrentUser();}
    /** Izrakstās no Firebase autentifikācijas. */
    public void signOut(){auth.signOut();}

    public Single<Resource<UserEntity>> googleSignIn(GoogleSignInAccount acct){
        return Single.<Resource<UserEntity>>create(em->{
            AuthCredential cred=GoogleAuthProvider.getCredential(acct.getIdToken(),null);
            auth.signInWithCredential(cred)
                .addOnSuccessListener(res->{
                    FirebaseUser u=res.getUser(); if(u==null){em.onSuccess(Resource.error("Autentifikācija neizdevās"));return;}
                    boolean isNew=res.getAdditionalUserInfo()!=null&&Boolean.TRUE.equals(res.getAdditionalUserInfo().isNewUser());
                    if(isNew) saveNew(u.getUid(),u.getEmail()!=null?u.getEmail():"",u.getDisplayName()!=null?u.getDisplayName():"Spēlētājs",u.getPhotoUrl()!=null?u.getPhotoUrl().toString():null,"google",genUsername(u.getDisplayName()),em);
                    else syncFromFirestore(u.getUid(),em);
                })
                .addOnFailureListener(e->em.onSuccess(Resource.error(e.getMessage()!=null?e.getMessage():"Pierakstīšanās neizdevās")));
        }).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread());
    }

    public Single<Resource<UserEntity>> emailRegister(String email,String pw,String username,String name){
        return Single.<Resource<UserEntity>>create(em->{
            userDao.getByUsername(username).subscribeOn(Schedulers.io()).subscribe(
                ex->em.onSuccess(Resource.error("Lietotājvārds jau aizņemts")),
                err->em.onSuccess(Resource.error("Datubāzes kļūda")),
                ()->auth.createUserWithEmailAndPassword(email,pw)
                    .addOnSuccessListener(res->{FirebaseUser u=res.getUser();if(u==null){em.onSuccess(Resource.error("Kļūda"));return;}saveNew(u.getUid(),email,name,null,"email",username,em);})
                    .addOnFailureListener(e->em.onSuccess(Resource.error(e.getMessage()!=null?e.getMessage():"Reģistrācija neizdevās"))));
        }).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread());
    }

    public Single<Resource<UserEntity>> emailSignIn(String email,String pw){
        return Single.<Resource<UserEntity>>create(em->
            auth.signInWithEmailAndPassword(email,pw)
                .addOnSuccessListener(res->{FirebaseUser u=res.getUser();if(u==null){em.onSuccess(Resource.error("Kļūda"));return;}syncFromFirestore(u.getUid(),em);})
                .addOnFailureListener(e->em.onSuccess(Resource.error("Nepareizs e-pasts vai parole")))
        ).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread());
    }

    public Single<Resource<Void>> resetPassword(String email){
        return Single.<Resource<Void>>create(em->
            auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(v->em.onSuccess(Resource.success(null)))
                .addOnFailureListener(e->em.onSuccess(Resource.error(e.getMessage()!=null?e.getMessage():"Kļūda")))
        ).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread());
    }

    private void saveNew(String uid,String email,String name,String photo,String provider,String username,io.reactivex.rxjava3.core.SingleEmitter<Resource<UserEntity>> em){
        boolean isAdmin = Seeder.ADMIN_EMAIL.equalsIgnoreCase(email);
        String role = isAdmin ? "admin" : "user";
        UserEntity u=new UserEntity();u.firebaseUid=uid;u.email=email;u.displayName=name;u.photoUrl=photo;u.authProvider=provider;u.username=username;u.role=role;
        userDao.upsert(u).subscribeOn(Schedulers.io()).subscribe(id->{
            Map<String,Object> map=new HashMap<>();map.put("firebaseUid",uid);map.put("username",username);map.put("email",email);map.put("displayName",name);map.put("role",role);map.put("totalPoints",0);map.put("createdAt",System.currentTimeMillis());
            if (photo != null) map.put("photoUrl", photo);
            db.collection("users").document(uid).set(map);
            afterLogin(uid);
            if (isAdmin) seedAdminInBackground(uid);
            em.onSuccess(Resource.success(u));
        },e->em.onSuccess(Resource.error("Saglabāšana neizdevās")));
    }

    public Single<Resource<UserEntity>> syncFromFirestore(String uid){
        return Single.<Resource<UserEntity>>create(em->{
            Log.d("AuthRepo", "Syncing user from Firestore: " + uid);
            db.collection("users").document(uid).get()
                .addOnSuccessListener(doc->{
                    if(!doc.exists()){
                        // Firestore dokumenta nav — izveido no Firebase Auth datiem (isNew bija neprecīzs)
                        FirebaseUser fu=auth.getCurrentUser();
                        if(fu!=null && uid.equals(fu.getUid())){
                            saveNew(uid,fu.getEmail()!=null?fu.getEmail():"",
                                fu.getDisplayName()!=null?fu.getDisplayName():"Spēlētājs",
                                fu.getPhotoUrl()!=null?fu.getPhotoUrl().toString():null,
                                "google",genUsername(fu.getDisplayName()),em);
                        } else {
                            em.onSuccess(Resource.error("Lietotājs nav atrasts"));
                        }
                        return;
                    }
                    UserEntity u=new UserEntity();
                    u.firebaseUid=uid;u.username=doc.getString("username")!=null?doc.getString("username"):"";
                    u.email=doc.getString("email")!=null?doc.getString("email"):"";u.displayName=doc.getString("displayName")!=null?doc.getString("displayName"):"";
                    u.photoUrl=doc.getString("photoUrl");
                    // Rezerves variants tikai pašreizējam lietotājam — draugu sinhronizācijai netiek piemērots
                    if (u.photoUrl==null && uid.equals(auth.getUid())
                            && auth.getCurrentUser()!=null && auth.getCurrentUser().getPhotoUrl()!=null)
                        u.photoUrl=auth.getCurrentUser().getPhotoUrl().toString();
                    u.role=doc.getString("role")!=null?doc.getString("role"):"user";
                    u.totalPoints=doc.getLong("totalPoints")!=null?doc.getLong("totalPoints").intValue():0;
                    u.isBanned=Boolean.TRUE.equals(doc.getBoolean("isBanned"));u.banReason=doc.getString("banReason");
                    if(u.isBanned){auth.signOut();em.onSuccess(Resource.error("Account suspended: "+u.banReason));return;}
                    // Ja administrators — pārraksta lomu un sēklo datus lokāli
                    if (Seeder.ADMIN_EMAIL.equalsIgnoreCase(u.email)) {
                        u.role = "admin";
                        // Nodrošina admina lomu arī Firestore
                        db.collection("users").document(uid).update("role", "admin");
                    }
                    userDao.upsert(u).subscribeOn(Schedulers.io()).subscribe(id -> {
                        Log.d("AuthRepo", "Successfully synced and saved user locally: " + uid);
                        if (uid.equals(auth.getUid())) {
                            afterLogin(uid);
                            if (Seeder.ADMIN_EMAIL.equalsIgnoreCase(u.email)) seedAdminInBackground(uid);
                        }
                        em.onSuccess(Resource.success(u));
                    }, err -> {
                        Log.e("AuthRepo", "Failed to save synced user to local DB: " + uid, err);
                        em.onSuccess(Resource.error("Sinhronizācija neizdevās"));
                    });
                })
                .addOnFailureListener(e-> {
                    Log.e("AuthRepo", "Firestore GET failed for user: " + uid, e);
                    // Mēģina Room kešu; ja tukšs — izveido no Firebase Auth datiem
                    userDao.getByUid(uid).subscribeOn(Schedulers.io()).subscribe(
                        u  -> em.onSuccess(Resource.success(u)),
                        err-> em.onSuccess(Resource.error("Nav atrasts")),
                        ()-> {
                            FirebaseUser fu=auth.getCurrentUser();
                            if(fu!=null && uid.equals(fu.getUid()))
                                saveNew(uid,fu.getEmail()!=null?fu.getEmail():"",
                                    fu.getDisplayName()!=null?fu.getDisplayName():"Spēlētājs",
                                    fu.getPhotoUrl()!=null?fu.getPhotoUrl().toString():null,
                                    "google",genUsername(fu.getDisplayName()),em);
                            else
                                em.onSuccess(Resource.error("Nav atrasts"));
                        });
                });
        }).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread());
    }

    private void syncFromFirestore(String uid,io.reactivex.rxjava3.core.SingleEmitter<Resource<UserEntity>> em){
        syncFromFirestore(uid).subscribe(res -> em.onSuccess(res), err -> em.onSuccess(Resource.error(err.getMessage())));
    }

    /** Fona pavedienā izpilda admina datu sēklu — draugi, rāmji, rezultāti u.c. */
    private void seedAdminInBackground(String uid) {
        if (!adminSeeded.compareAndSet(false, true)) return; // tikai vienreiz sesijā
        AppDatabase.IO.execute(() -> {
            try {
                Log.d("AuthRepo", "Seeding admin data for: " + uid);
                Seeder.seedAdminData(appDb, uid);
                Log.d("AuthRepo", "Admin seed complete.");
            } catch (Exception e) {
                Log.e("AuthRepo", "Admin seed failed", e);
                adminSeeded.set(false); // atļauj mēģināt vēlreiz nākamajā pierakstīšanās reizē
            }
        });
    }

    /** Pēc veiksmīgas pierakstīšanās: iestata tiešsaistes statusu un atjaunina pieslēgšanās sēriju. */
    private void afterLogin(String uid){
        userDao.setOnlineStatus(uid,true,System.currentTimeMillis()).subscribeOn(Schedulers.io()).subscribe();
        streakDao.get(uid).subscribeOn(Schedulers.io()).subscribe(s->{
            long now=System.currentTimeMillis(),days=(now-s.lastLoginDate)/TimeUnit.DAYS.toMillis(1);
            s.currentStreak=days<1?s.currentStreak:days==1?s.currentStreak+1:1;
            s.longestStreak=Math.max(s.longestStreak,s.currentStreak);s.lastLoginDate=now;
            streakDao.upsert(s).subscribeOn(Schedulers.io()).subscribe();
        },err->{LoginStreakEntity ns=new LoginStreakEntity();ns.userUid=uid;streakDao.upsert(ns).subscribeOn(Schedulers.io()).subscribe();});
    }

    private String genUsername(String name){
        String base=(name==null?"":name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]",""));
        if(base.length()>12)base=base.substring(0,12);if(base.isEmpty())base="user";
        return base+(1000+new Random().nextInt(8999));
    }
}
