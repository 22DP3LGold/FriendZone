package com.friendzone.app.db;
import androidx.room.*;
/** TABULA: games — spēles definīcija; statuss: "available"|"coming_soon"|"disabled". */
@Entity(tableName="games", indices = {@Index(value = {"gameKey"}, unique = true)})
public class GameEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String gameKey, title, description, iconResName, bannerResName;
    public String status="available";
    public int    maxPointsPerSession=100, achievementUnlockScore=50, sortOrder=0;
    public float  hardModeMultiplier=1.5f;
    public long   createdAt=System.currentTimeMillis();
}
