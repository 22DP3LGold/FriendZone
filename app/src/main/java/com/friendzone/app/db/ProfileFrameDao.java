package com.friendzone.app.db;
import androidx.room.*;
import java.util.List;
import io.reactivex.rxjava3.core.*;
/** Profila rāmju DAO — rāmju definīciju un atbloķēto rāmju pārvaldība. */
@Dao public interface ProfileFrameDao {
    @Insert(onConflict=OnConflictStrategy.IGNORE) Single<Long> upsert(ProfileFrameEntity f);
    @Insert(onConflict=OnConflictStrategy.IGNORE) Single<Long> unlock(UserProfileFrameEntity uf);
    @Query("SELECT * FROM profile_frames ORDER BY sortOrder ASC") Flowable<List<ProfileFrameEntity>> observeAll();
    @Query("SELECT frameId FROM user_profile_frames WHERE userUid=:uid") Flowable<List<String>> observeUnlockedIds(String uid);
    @Query("SELECT frameId FROM profile_frames") Single<List<String>> allIds();
}
