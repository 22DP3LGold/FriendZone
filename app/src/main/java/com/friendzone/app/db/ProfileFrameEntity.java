package com.friendzone.app.db;
import androidx.annotation.NonNull;
import androidx.room.*;
/** TABULA: profile_frames — profila rāmja definīcija; retums: "common"|"rare"|"epic"|"legendary". */
@Entity(tableName="profile_frames")
public class ProfileFrameEntity {
    @PrimaryKey @NonNull public String frameId;
    public String  title, description, resName, rarity="common", unlockType, requiredAchievementKey, requiredGameKey;
    public Integer requiredScore;
    public boolean isAnimated=false;
    public int     sortOrder=0;
}
