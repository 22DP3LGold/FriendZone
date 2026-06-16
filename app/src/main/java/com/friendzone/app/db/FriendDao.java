package com.friendzone.app.db;
import androidx.room.*;
import java.util.List;
import io.reactivex.rxjava3.core.*;
/** Draugu datu piekļuves objekts — draudzības pieprasījumu un atrašanās vietas koplietošanas vaicājumi. */
@Dao public interface FriendDao {
    @Insert(onConflict=OnConflictStrategy.REPLACE) Completable upsert(FriendEntity f);
    @Delete Completable delete(FriendEntity f);
    @Query("SELECT * FROM friends WHERE (requesterUid=:uid OR addresseeUid=:uid) AND status='accepted'") Flowable<List<FriendEntity>> observeFriends(String uid);
    @Query("SELECT * FROM friends WHERE addresseeUid=:uid AND status='pending'") Flowable<List<FriendEntity>> observeIncoming(String uid);
    @Query("SELECT * FROM friends WHERE requesterUid=:uid AND status='pending'") Flowable<List<FriendEntity>> observeOutgoing(String uid);
    @Query("SELECT * FROM friends WHERE (requesterUid=:me AND addresseeUid=:other) OR (requesterUid=:other AND addresseeUid=:me) LIMIT 1") Maybe<FriendEntity> getRelationship(String me,String other);
    @Query("UPDATE friends SET status='accepted',updatedAt=:now WHERE requesterUid=:req AND addresseeUid=:addr") Completable accept(String req,String addr,long now);
    @Query("UPDATE friends SET status='blocked',updatedAt=:now WHERE requesterUid=:blocker AND addresseeUid=:blocked") Completable block(String blocker,String blocked,long now);
    @Query("DELETE FROM friends WHERE (requesterUid=:a AND addresseeUid=:b) OR (requesterUid=:b AND addresseeUid=:a)") Completable remove(String a,String b);
    @Query("SELECT COUNT(*) FROM friends WHERE (requesterUid=:uid OR addresseeUid=:uid) AND status='accepted'") Single<Integer> friendCount(String uid);
    @Query("SELECT CASE WHEN requesterUid=:uid THEN addresseeUid ELSE requesterUid END FROM friends WHERE (requesterUid=:uid OR addresseeUid=:uid) AND status='accepted' AND locationSharedByRequester=1 AND locationSharedByAddressee=1") Single<List<String>> locationSharingFriendUids(String uid);
    @Query("SELECT CASE WHEN requesterUid=:uid THEN addresseeUid ELSE requesterUid END FROM friends WHERE (requesterUid=:uid OR addresseeUid=:uid) AND status='accepted'") Single<List<String>> allFriendUids(String uid);
}
