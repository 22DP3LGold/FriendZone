package com.friendzone.app.db;
import androidx.room.*;
import java.util.List;
import io.reactivex.rxjava3.core.*;
/** Uzlīmju DAO — komplektu, atsevišķo uzlīmju un nosūtīšanas statistikas pārvaldība. */
@Dao public interface StickerDao {
    @Insert(onConflict=OnConflictStrategy.IGNORE) Completable upsertPack(StickerPackEntity p);
    @Insert(onConflict=OnConflictStrategy.REPLACE) Completable upsertSticker(StickerEntity s);
    @Insert(onConflict=OnConflictStrategy.IGNORE) Single<Long> unlockPack(UserStickerPackEntity usp);
    @Insert Single<Long> recordSent(SentStickerEntity sent);
    @Query("SELECT * FROM sticker_packs ORDER BY sortOrder ASC") Flowable<List<StickerPackEntity>> observePacks();
    @Query("SELECT * FROM stickers WHERE packId=:packId ORDER BY sortOrder ASC") Flowable<List<StickerEntity>> observeStickers(String packId);
    @Query("SELECT packId FROM user_sticker_packs WHERE userUid=:uid") Flowable<List<String>> observeUnlockedPackIds(String uid);
    @Query("SELECT COUNT(*) FROM sent_stickers WHERE senderUid=:uid") Single<Integer> sentCount(String uid);
}
