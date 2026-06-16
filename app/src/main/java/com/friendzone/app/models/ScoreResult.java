package com.friendzone.app.models;
import java.util.*;
/** Spēles sesijas rezultāts — atgriežas no GameRepo.submit() ar visiem iegūtajiem bonusiem. */
public class ScoreResult {
    public int  score, pointsEarned;             // iegūtie punkti šajā sesijā
    public boolean isNewPersonalBest, isNewAllTimeBest;
    public List<String> newAchievements=new ArrayList<>(); // jaunu sasniegumu virsraksti
    public List<String> newFrames=new ArrayList<>();       // jaunatbloķēto rāmju ID saraksts
}
