package com.friendzone.app.db;
import androidx.room.*;
import java.util.List;
import io.reactivex.rxjava3.core.*;
/** Paziņojumu DAO — paziņojumu ievietošana, novērošana un neizlasīto skaita skaitīšana. */
@Dao public interface NotificationDao {
    @Insert Single<Long> insert(NotificationEntity n);
    @Query("SELECT * FROM notifications WHERE recipientUid=:uid ORDER BY createdAt DESC LIMIT :lim") Flowable<List<NotificationEntity>> observe(String uid,int lim);
    @Query("SELECT COUNT(*) FROM notifications WHERE recipientUid=:uid AND isRead=0") Flowable<Integer> unreadCount(String uid);
    @Query("UPDATE notifications SET isRead=1 WHERE id=:id") Completable markRead(long id);
    @Query("UPDATE notifications SET isRead=1 WHERE recipientUid=:uid") Completable markAllRead(String uid);
    @Query("DELETE FROM notifications WHERE recipientUid=:uid AND createdAt<:cutoff") Completable prune(String uid,long cutoff);
}
