package com.friendzone.app.db;
import androidx.annotation.NonNull;
import androidx.room.*;
/** TABULA: user_achievements — saistīšanas tabula — kuri sasniegumi ir atbloķēti kuram lietotājam. */
@Entity(tableName="user_achievements",primaryKeys={"userUid","achievementKey"},foreignKeys={@ForeignKey(entity=UserEntity.class,parentColumns="firebaseUid",childColumns="userUid",onDelete=ForeignKey.CASCADE),@ForeignKey(entity=AchievementEntity.class,parentColumns="achievementKey",childColumns="achievementKey",onDelete=ForeignKey.CASCADE)},indices={@Index("userUid"),@Index("achievementKey")})
public class UserAchievementEntity {
    @NonNull
    public String  userUid;
    @NonNull
    public String achievementKey;
    public long    unlockedAt=System.currentTimeMillis();
    public boolean rewardClaimed=false;
}
