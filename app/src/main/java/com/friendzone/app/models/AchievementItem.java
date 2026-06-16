package com.friendzone.app.models;
import com.friendzone.app.db.AchievementEntity;
/** Sasnieguma UI modelis — apvieno AchievementEntity ar lietotāja atbloķēšanas stāvokli. */
public class AchievementItem {
    public AchievementEntity achievement;  // sasnieguma definīcija no DB
    public boolean isUnlocked;             // vai lietotājs ir atbloķējis šo sasniegumu
    public boolean rewardClaimed;          // vai atlīdzība jau ir saņemta
    public long    unlockedAt;             // atbloķēšanas laika zīmogs (ms)
}
