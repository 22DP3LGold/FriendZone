package com.friendzone.app.db;
import androidx.room.*;
import java.util.List;
import io.reactivex.rxjava3.core.*;
/** Atrašanās vietas DAO — momentuzņēmumu ievietošana, meklēšana un novecojušo ierakstu tīrīšana. */
@Dao public interface LocationDao {
    @Insert Single<Long> insert(LocationSnapshotEntity s);
    @Query("SELECT * FROM location_snapshots WHERE userUid=:uid ORDER BY recordedAt DESC LIMIT 1")
    Maybe<LocationSnapshotEntity> getLatest(String uid);
    @Query("SELECT * FROM location_snapshots WHERE userUid IN (:uids) AND recordedAt>:since ORDER BY recordedAt DESC")
    Single<List<LocationSnapshotEntity>> getRecent(List<String> uids, long since);
    @Query("SELECT * FROM location_snapshots WHERE userUid=:uid AND recordedAt>=:from AND recordedAt<=:to ORDER BY recordedAt ASC")
    Single<List<LocationSnapshotEntity>> getRange(String uid, long from, long to);
    @Query("DELETE FROM location_snapshots WHERE recordedAt<:cutoff")
    Completable prune(long cutoff);
}
