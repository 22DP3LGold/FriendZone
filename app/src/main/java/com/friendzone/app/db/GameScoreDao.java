package com.friendzone.app.db;
import androidx.room.*;
import java.util.List;
import io.reactivex.rxjava3.core.*;
/** Spēles rezultātu DAO — personīgo rekordu pārvaldība un rezultātu tabulas vaicājumi. */
@Dao public interface GameScoreDao {
    @Query("SELECT * FROM game_scores ORDER BY playedAt DESC") Single<List<GameScoreEntity>> getAll();
    @Insert Single<Long> insert(GameScoreEntity s);
    @Query("SELECT * FROM game_scores WHERE userUid=:uid ORDER BY playedAt DESC") Flowable<List<GameScoreEntity>> observeUserScores(String uid);
    @Query("SELECT * FROM game_scores WHERE userUid=:uid AND gameKey=:key ORDER BY score DESC LIMIT 1") Maybe<GameScoreEntity> getPersonalBest(String uid,String key);
    @Query("SELECT gs.* FROM game_scores gs INNER JOIN (SELECT userUid,MAX(score) AS m FROM game_scores WHERE gameKey=:key GROUP BY userUid) b ON gs.userUid=b.userUid AND gs.score=b.m AND gs.gameKey=:key ORDER BY gs.score DESC LIMIT :lim") Flowable<List<GameScoreEntity>> observeLeaderboard(String key,int lim);
    @Query("SELECT gs.* FROM game_scores gs INNER JOIN (SELECT userUid,MAX(score) AS m FROM game_scores WHERE gameKey=:key AND userUid IN (:uids) GROUP BY userUid) b ON gs.userUid=b.userUid AND gs.score=b.m AND gs.gameKey=:key ORDER BY gs.score DESC") Single<List<GameScoreEntity>> friendLeaderboard(String key,List<String> uids);
    @Query("SELECT COUNT(*) FROM game_scores WHERE userUid=:uid AND gameKey=:key") Single<Integer> playCount(String uid,String key);
    @Query("SELECT COUNT(*) FROM game_scores WHERE userUid=:uid") Single<Integer> totalPlayed(String uid);
    @Query("SELECT SUM(pointsEarned) FROM game_scores WHERE userUid=:uid") Maybe<Integer> totalPoints(String uid);
    @Query("DELETE FROM game_scores WHERE id=:id") Completable deleteScore(long id);
}
