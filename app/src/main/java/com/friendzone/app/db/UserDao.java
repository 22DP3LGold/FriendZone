package com.friendzone.app.db;
import androidx.room.*;
import java.util.List;
import io.reactivex.rxjava3.core.*;
/** Lietotāju datu piekļuves objekts — CRUD un meklēšanas operācijas lietotāju tabulai. */
@Dao public interface UserDao {
    @Insert(onConflict=OnConflictStrategy.REPLACE) Single<Long> upsert(UserEntity u);
    // Maybe — ja lietotājs nav atrasts, pabeigšana bez vērtības
    @Query("SELECT * FROM users WHERE firebaseUid=:uid") Maybe<UserEntity> getByUid(String uid);
    // Flowable — emitē katrreiz, kad lietotāja rinda tiek atjaunināta
    @Query("SELECT * FROM users WHERE firebaseUid=:uid") Flowable<UserEntity> observeByUid(String uid);
    @Query("SELECT * FROM users WHERE username=:u LIMIT 1") Maybe<UserEntity> getByUsername(String u);
    @Query("SELECT * FROM users WHERE email=:e LIMIT 1") Maybe<UserEntity> getByEmail(String e);
    @Query("SELECT * FROM users WHERE username LIKE '%'||:q||'%' OR displayName LIKE '%'||:q||'%' LIMIT 30") Single<List<UserEntity>> search(String q);
    @Query("UPDATE users SET totalPoints=totalPoints+:pts,updatedAt=:now WHERE firebaseUid=:uid") Completable addPoints(String uid,int pts,long now);
    @Query("UPDATE users SET level=:lv,updatedAt=:now WHERE firebaseUid=:uid") Completable updateLevel(String uid,int lv,long now);
    @Query("UPDATE users SET locationSharingEnabled=:e,updatedAt=:now WHERE firebaseUid=:uid") Completable setLocationSharing(String uid,boolean e,long now);
    @Query("UPDATE users SET lastLocationUpdatedAt=:ts,updatedAt=:ts WHERE firebaseUid=:uid") Completable updateLocationTs(String uid,long ts);
    @Query("UPDATE users SET isOnline=:on,lastSeenAt=:ts WHERE firebaseUid=:uid") Completable setOnlineStatus(String uid,boolean on,long ts);
    @Query("UPDATE users SET activeFrameId=:fid,updatedAt=:now WHERE firebaseUid=:uid") Completable setActiveFrame(String uid,String fid,long now);
    @Query("UPDATE users SET isBanned=1,banReason=:r,bannedUntil=:u,updatedAt=:now WHERE firebaseUid=:uid") Completable banUser(String uid,String r,Long u,long now);
    @Query("UPDATE users SET isBanned=0,banReason=NULL,bannedUntil=NULL,updatedAt=:now WHERE firebaseUid=:uid") Completable unbanUser(String uid,long now);
    @Query("UPDATE users SET role=:role,updatedAt=:now WHERE firebaseUid=:uid") Completable updateRole(String uid,String role,long now);
    @Query("SELECT * FROM users WHERE isBanned=0 ORDER BY totalPoints DESC LIMIT :n") Flowable<List<UserEntity>> observeLeaderboard(int n);
    @Query("SELECT * FROM users WHERE isBanned=1") Flowable<List<UserEntity>> observeBanned();
    @Query("SELECT * FROM users WHERE role='admin'") Single<List<UserEntity>> getAdmins();
    @Query("SELECT * FROM users ORDER BY totalPoints DESC") Flowable<List<UserEntity>> getAllUsers();
    @Query("SELECT COUNT(*) FROM users") Single<Integer> count();
}
