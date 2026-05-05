package com.friendzone.app.db;
import androidx.room.*;
import java.util.List;
import io.reactivex.rxjava3.core.*;
@Dao public interface AdminLogDao {
    @Insert Single<Long> insert(AdminLogEntity l);
    @Query("SELECT * FROM admin_logs ORDER BY performedAt DESC LIMIT :lim") Flowable<List<AdminLogEntity>> observeRecent(int lim);
    @Query("SELECT * FROM admin_logs WHERE targetUid=:uid ORDER BY performedAt DESC") Flowable<List<AdminLogEntity>> observeForUser(String uid);
}
