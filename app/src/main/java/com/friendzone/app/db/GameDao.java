package com.friendzone.app.db;
import androidx.room.*;
import java.util.List;
import io.reactivex.rxjava3.core.*;
/** Spēļu datu piekļuves objekts — spēļu saraksta novērošana un statusa atjaunināšana. */
@Dao public interface GameDao {
    @Insert(onConflict=OnConflictStrategy.IGNORE) Completable upsert(GameEntity g);
    @Query("UPDATE games SET title=:t,description=:d,status=:s WHERE gameKey=:k") Completable updateMeta(String k,String t,String d,String s);
    @Query("SELECT * FROM games ORDER BY sortOrder ASC") Flowable<List<GameEntity>> observeAll();
    @Query("SELECT * FROM games WHERE gameKey=:key LIMIT 1") Maybe<GameEntity> getByKey(String key);
    @Query("UPDATE games SET status=:status WHERE gameKey=:key") Completable updateStatus(String key,String status);
}
