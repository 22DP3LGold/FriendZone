package com.friendzone.app.repo;
import java.util.*;

import com.friendzone.app.db.*;
import com.friendzone.app.util.Resource;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.*;

import java.util.concurrent.TimeUnit;

import javax.inject.Inject;
import javax.inject.Singleton;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

@Singleton
public class AuthRepo {
    private final FirebaseAuth      auth;
    private final FirebaseFirestore db;
    private final UserDao           userDao;
    private final LoginStreakDao     streakDao;

    @Inject
    public AuthRepo(FirebaseAuth auth, FirebaseFirestore db, UserDao userDao, LoginStreakDao streakDao){
        this.auth=auth; this.db=db; this.userDao=userDao; this.streakDao=streakDao;
    }

    public FirebaseUser current(){return auth.getCurrentUser();}
    public void signOut(){auth.signOut();}

    public Single<Resource<UserEntity>> googleSignIn(GoogleSignInAccount acct){
        return Single.<Resource<UserEntity>>create(em->{
            AuthCredential cred=GoogleAuthProvider.getCredential(acct.getIdToken(),null);
            auth.signInWithCredential(cred)
                .addOnSuccessListener(res->{
                    FirebaseUser u=res.getUser(); if(u==null){em.onSuccess(Resource.error("Auth failed"));return;}
                    boolean isNew=res.getAdditionalUserInfo()!=null&&Boolean.TRUE.equals(res.getAdditionalUserInfo().isNewUser());
                    if(isNew) saveNew(u.getUid(),u.getEmail()!=null?u.getEmail():"",u.getDisplayName()!=null?u.getDisplayName():"Player",u.getPhotoUrl()!=null?u.getPhotoUrl().toString():null,"google",genUsername(u.getDisplayName()),em);
                    else syncFromFirestore(u.getUid(),em);
                })
                .addOnFailureListener(e->em.onSuccess(Resource.error(e.getMessage()!=null?e.getMessage():"Sign-in failed")));
        }).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread());
    }

    public Single<Resource<UserEntity>> emailRegister(String email,String pw,String username,String name){
        return Single.<Resource<UserEntity>>create(em->{
            userDao.getByUsername(username).subscribeOn(Schedulers.io()).subscribe(
                ex->em.onSuccess(Resource.error("Username taken")),
                err->auth.createUserWithEmailAndPassword(email,pw)
                    .addOnSuccessListener(res->{FirebaseUser u=res.getUser();if(u==null){em.onSuccess(Resource.error("Failed"));return;}saveNew(u.getUid(),email,name,null,"email",username,em);})
                    .addOnFailureListener(e->em.onSuccess(Resource.error(e.getMessage()!=null?e.getMessage():"Registration failed"))));
        }).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread());
    }

    public Single<Resource<UserEntity>> emailSignIn(String email,String pw){
        return Single.<Resource<UserEntity>>create(em->
            auth.signInWithEmailAndPassword(email,pw)
                .addOnSuccessListener(res->{FirebaseUser u=res.getUser();if(u==null){em.onSuccess(Resource.error("Failed"));return;}syncFromFirestore(u.getUid(),em);})
                .addOnFailureListener(e->em.onSuccess(Resource.error("Invalid email or password")))
        ).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread());
    }

    public Single<Resource<Void>> resetPassword(String email){
        return Single.<Resource<Void>>create(em->
            auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(v->em.onSuccess(Resource.success(null)))
                .addOnFailureListener(e->em.onSuccess(Resource.error(e.getMessage()!=null?e.getMessage():"Failed")))
        ).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread());
    }

    private void saveNew(String uid,String email,String name,String photo,String provider,String username,io.reactivex.rxjava3.core.SingleEmitter<Resource<UserEntity>> em){
        UserEntity u=new UserEntity();u.firebaseUid=uid;u.email=email;u.displayName=name;u.photoUrl=photo;u.authProvider=provider;u.username=username;
        userDao.upsert(u).subscribeOn(Schedulers.io()).subscribe(id->{
            Map<String,Object> map=new HashMap<>();map.put("firebaseUid",uid);map.put("username",username);map.put("email",email);map.put("displayName",name);map.put("role","user");map.put("totalPoints",0);map.put("createdAt",System.currentTimeMillis());
            db.collection("users").document(uid).set(map);
            afterLogin(uid); em.onSuccess(Resource.success(u));
        },e->em.onSuccess(Resource.error("Save failed")));
    }

    private void syncFromFirestore(String uid,io.reactivex.rxjava3.core.SingleEmitter<Resource<UserEntity>> em){
        db.collection("users").document(uid).get()
            .addOnSuccessListener(doc->{
                if(!doc.exists()){em.onSuccess(Resource.error("User not found"));return;}
                UserEntity u=new UserEntity();
                u.firebaseUid=uid;u.username=doc.getString("username")!=null?doc.getString("username"):"";
                u.email=doc.getString("email")!=null?doc.getString("email"):"";u.displayName=doc.getString("displayName")!=null?doc.getString("displayName"):"";
                u.photoUrl=doc.getString("photoUrl");u.role=doc.getString("role")!=null?doc.getString("role"):"user";
                u.totalPoints=doc.getLong("totalPoints")!=null?doc.getLong("totalPoints").intValue():0;
                u.isBanned=Boolean.TRUE.equals(doc.getBoolean("isBanned"));u.banReason=doc.getString("banReason");
                if(u.isBanned){auth.signOut();em.onSuccess(Resource.error("Account suspended: "+u.banReason));return;}
                userDao.upsert(u).subscribeOn(Schedulers.io()).subscribe();
                afterLogin(uid); em.onSuccess(Resource.success(u));
            })
            .addOnFailureListener(e->userDao.getByUid(uid).subscribeOn(Schedulers.io()).subscribe(u->em.onSuccess(Resource.success(u)),err->em.onSuccess(Resource.error("Not found"))));
    }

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
