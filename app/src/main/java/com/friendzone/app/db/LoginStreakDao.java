package com.friendzone.app.db;
import androidx.room.*;
import io.reactivex.rxjava3.core.*;
/** Pieslēgšanās sēriju DAO — sērijas ieraksta saglabāšana un novērošana. */
@Dao public interface LoginStreakDao {
    @Insert(onConflict=OnConflictStrategy.REPLACE) Single<Long> upsert(LoginStreakEntity s);
    @Query("SELECT * FROM login_streaks WHERE userUid=:uid LIMIT 1") Maybe<LoginStreakEntity> get(String uid);
    @Query("SELECT * FROM login_streaks WHERE userUid=:uid LIMIT 1") Flowable<LoginStreakEntity> observe(String uid);
}
