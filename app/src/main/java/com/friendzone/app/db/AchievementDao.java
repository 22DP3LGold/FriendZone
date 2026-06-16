package com.friendzone.app.db;
import androidx.room.*;
import java.util.List;
import io.reactivex.rxjava3.core.*;
/** Sasniegumu DAO — sasniegumu definīciju un lietotāja atbloķēto sasniegumu pārvaldība. */
@Dao public interface AchievementDao {
    @Insert(onConflict=OnConflictStrategy.IGNORE) Completable upsert(AchievementEntity a);
    @Query("UPDATE achievements SET title=:t,description=:d WHERE achievementKey=:k") Completable updateMeta(String k,String t,String d);
    @Insert(onConflict=OnConflictStrategy.IGNORE) Single<Long> unlock(UserAchievementEntity ua);
    @Insert(onConflict=OnConflictStrategy.IGNORE) Single<Long> adminGrant(UserAchievementEntity ua);
    @Query("SELECT * FROM achievements ORDER BY category ASC,sortOrder ASC") Flowable<List<AchievementEntity>> observeAll();
    @Query("SELECT * FROM achievements WHERE achievementKey=:key LIMIT 1") Maybe<AchievementEntity> getByKey(String key);
    @Query("SELECT achievementKey FROM user_achievements WHERE userUid=:uid") Flowable<List<String>> observeUnlockedKeys(String uid);
    @Query("SELECT * FROM user_achievements WHERE userUid=:uid ORDER BY unlockedAt DESC") Flowable<List<UserAchievementEntity>> observeUserAchs(String uid);
    @Query("SELECT * FROM user_achievements WHERE userUid=:uid AND achievementKey=:key LIMIT 1") Maybe<UserAchievementEntity> getUserAch(String uid,String key);
    @Query("UPDATE user_achievements SET rewardClaimed=1 WHERE userUid=:uid AND achievementKey=:key") Completable markClaimed(String uid,String key);
    @Query("SELECT COUNT(*) FROM user_achievements WHERE userUid=:uid") Single<Integer> count(String uid);
    @Query("SELECT * FROM achievements WHERE triggerType=:type AND (triggerGameKey=:gk OR triggerGameKey IS NULL)") Single<List<AchievementEntity>> forTrigger(String type,String gk);
    @Query("SELECT achievementKey FROM achievements") Single<List<String>> allKeys();
}
