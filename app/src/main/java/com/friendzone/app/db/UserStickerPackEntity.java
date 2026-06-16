package com.friendzone.app.db;
import androidx.annotation.NonNull;
import androidx.room.*;
/** TABULA: user_sticker_packs — kuri uzlīmju komplekti ir atbloķēti kuram lietotājam. */
@Entity(tableName="user_sticker_packs",primaryKeys={"userUid","packId"},foreignKeys={@ForeignKey(entity=UserEntity.class,parentColumns="firebaseUid",childColumns="userUid",onDelete=ForeignKey.CASCADE),@ForeignKey(entity=StickerPackEntity.class,parentColumns="packId",childColumns="packId",onDelete=ForeignKey.CASCADE)},indices={@Index("userUid"),@Index("packId")})
public class UserStickerPackEntity {
    @NonNull
    public String userUid;
    @NonNull
    public String packId;
    public long   unlockedAt=System.currentTimeMillis();
}
