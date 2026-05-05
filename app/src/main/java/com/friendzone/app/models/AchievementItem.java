package com.friendzone.app.models;
import com.friendzone.app.db.AchievementEntity;
public class AchievementItem {
    public AchievementEntity achievement;
    public boolean isUnlocked, rewardClaimed;
    public long    unlockedAt;
}
