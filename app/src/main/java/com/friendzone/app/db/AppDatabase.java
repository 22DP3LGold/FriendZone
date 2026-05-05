package com.friendzone.app.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
    entities = {
        UserEntity.class, FriendEntity.class, GameEntity.class, GameScoreEntity.class,
        AchievementEntity.class, UserAchievementEntity.class,
        StickerPackEntity.class, StickerEntity.class, UserStickerPackEntity.class, SentStickerEntity.class,
        ProfileFrameEntity.class, UserProfileFrameEntity.class,
        LocationSnapshotEntity.class, NotificationEntity.class, AdminLogEntity.class, LoginStreakEntity.class
    },
    version = 1,
    exportSchema = true
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract UserDao         userDao();
    public abstract FriendDao       friendDao();
    public abstract GameDao         gameDao();
    public abstract GameScoreDao    gameScoreDao();
    public abstract AchievementDao  achievementDao();
    public abstract StickerDao      stickerDao();
    public abstract ProfileFrameDao profileFrameDao();
    public abstract LocationDao     locationDao();
    public abstract NotificationDao notificationDao();
    public abstract AdminLogDao     adminLogDao();
    public abstract LoginStreakDao  loginStreakDao();

    public static final ExecutorService IO = Executors.newFixedThreadPool(4);

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase get(Context ctx) {
        if (INSTANCE == null) synchronized (AppDatabase.class) {
            if (INSTANCE == null) {
                INSTANCE = Room.databaseBuilder(ctx.getApplicationContext(),
                        AppDatabase.class, "friendzone.db")
                    .addCallback(new Callback() {
                        @Override public void onCreate(@NonNull SupportSQLiteDatabase db) {
                            IO.execute(() -> Seeder.seed(INSTANCE));
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build();
            }
        }
        return INSTANCE;
    }
}
