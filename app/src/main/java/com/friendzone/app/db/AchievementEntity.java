package com.friendzone.app.db;
import androidx.room.*;
/** TABLE: achievements */
@Entity(tableName="achievements", indices = {@Index(value = {"achievementKey"}, unique = true)})
public class AchievementEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String  achievementKey, title, description, iconResName, category, triggerType, triggerGameKey, rewardType="badge", rewardId;
    public int     triggerValue=0, rewardPoints=0, sortOrder=0;
    public boolean isSecret=false;
}
