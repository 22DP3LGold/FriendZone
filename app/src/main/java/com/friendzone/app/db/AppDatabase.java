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
/** Room datubāzes vientons — satur visus DAO un izsauc Seeder.seed() pirmajā izveidē. */
public abstract class AppDatabase extends RoomDatabase {

    // Abstraktās DAO metodes — Room ģenerē implementāciju automātiski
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

    /** Kopīgs IO pavediens baseins DB operācijām — 4 paralēli pavedieni. */
    public static final ExecutorService IO = Executors.newFixedThreadPool(4);

    private static volatile AppDatabase INSTANCE;

    /** Atgriež vienotoni, izveido to ar dubultu bloķēšanu, ja nepieciešams. */
    public static AppDatabase get(Context ctx) {
        if (INSTANCE == null) synchronized (AppDatabase.class) {
            if (INSTANCE == null) {
                INSTANCE = Room.databaseBuilder(ctx.getApplicationContext(),
                        AppDatabase.class, "friendzone.db")
                    .addCallback(new Callback() {
                        @Override public void onCreate(@NonNull SupportSQLiteDatabase db) {
                            seedIfEmpty();
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build();
            }
        }
        return INSTANCE;
    }

    private static void seedIfEmpty() {
        IO.execute(() -> {
            try {
                // Pārbauda vai datubāze ir tukša (nav lietotāju)
                Integer count = INSTANCE.userDao().count().blockingGet();
                if (count != null && count == 0) {
                    android.util.Log.d("AppDatabase", "Database empty, starting Seeder...");
                    Seeder.seed(INSTANCE);
                    android.util.Log.d("AppDatabase", "Seeding complete!");
                }
            } catch (Exception e) {
                android.util.Log.e("AppDatabase", "Seeding failed", e);
            }
        });
    }
}
