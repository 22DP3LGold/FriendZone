package com.friendzone.app.db;
import androidx.room.*;
/** TABULA: game_scores — katra spēles sesijas rezultāts; saistīts ar lietotāju un spēli. */
@Entity(tableName="game_scores",
    foreignKeys={
        @ForeignKey(entity=UserEntity.class,parentColumns="firebaseUid",childColumns="userUid",onDelete=ForeignKey.CASCADE),
        @ForeignKey(entity=GameEntity.class,parentColumns="gameKey",childColumns="gameKey",onDelete=ForeignKey.CASCADE)},
    indices={@Index("userUid"),@Index("gameKey"),
             @Index(value={"userUid","gameKey"}),@Index(value={"gameKey","score"})})
public class GameScoreEntity {
    @PrimaryKey(autoGenerate=true) public long    id;
    public String  userUid;
    public String  gameKey;
    public int     score;
    public int     pointsEarned;
    public long    duration;
    public String  difficulty       = "normal";
    public boolean isNewPersonalBest = false;
    public boolean isNewAllTimeBest  = false;
    public long    playedAt          = System.currentTimeMillis();
}
