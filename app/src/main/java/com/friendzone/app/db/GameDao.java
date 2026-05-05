package com.friendzone.app.db;
import androidx.room.*;
import java.util.List;
import io.reactivex.rxjava3.core.*;
@Dao public interface GameDao {
    @Insert(onConflict=OnConflictStrategy.REPLACE) Completable upsert(GameEntity g);
    @Query("SELECT * FROM games ORDER BY sortOrder ASC") Flowable<List<GameEntity>> observeAll();
    @Query("SELECT * FROM games WHERE gameKey=:key LIMIT 1") Maybe<GameEntity> getByKey(String key);
    @Query("UPDATE games SET status=:status WHERE gameKey=:key") Completable updateStatus(String key,String status);
}
