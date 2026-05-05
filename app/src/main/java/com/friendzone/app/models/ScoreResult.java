package com.friendzone.app.models;
import java.util.*;
public class ScoreResult {
    public int score, pointsEarned;
    public boolean isNewPersonalBest, isNewAllTimeBest;
    public List<String> newAchievements=new ArrayList<>(); // titles
    public List<String> newFrames=new ArrayList<>();       // frame IDs
}
