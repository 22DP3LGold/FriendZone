package com.friendzone.app.db;
import androidx.annotation.NonNull;
import androidx.room.*;
/** TABULA: user_profile_frames — kuri rāmji ir atbloķēti kuram lietotājam un ar kādu iemeslu. */
@Entity(tableName="user_profile_frames",primaryKeys={"userUid","frameId"},foreignKeys={@ForeignKey(entity=UserEntity.class,parentColumns="firebaseUid",childColumns="userUid",onDelete=ForeignKey.CASCADE),@ForeignKey(entity=ProfileFrameEntity.class,parentColumns="frameId",childColumns="frameId",onDelete=ForeignKey.CASCADE)},indices={@Index("userUid"),@Index("frameId")})
public class UserProfileFrameEntity {
    @NonNull
    public String userUid;
    @NonNull
    public String frameId;
    public String unlockReason;
    public long   unlockedAt=System.currentTimeMillis();
}
