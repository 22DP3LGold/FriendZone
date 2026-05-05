package com.friendzone.app.db;
import androidx.room.*;
/** TABLE: login_streaks */
@Entity(tableName="login_streaks",foreignKeys=@ForeignKey(entity=UserEntity.class,parentColumns="firebaseUid",childColumns="userUid",onDelete=ForeignKey.CASCADE),indices=@Index(value="userUid",unique=true))
public class LoginStreakEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String userUid;
    public int    currentStreak=1, longestStreak=1;
    public long   lastLoginDate=System.currentTimeMillis();
}
