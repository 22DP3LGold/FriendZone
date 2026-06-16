package com.friendzone.app.db;
import androidx.annotation.NonNull;
import androidx.room.*;
/** TABULA: sticker_packs — uzlīmju komplekta metadati; atbloķēšanas nosacījums norādīts ar unlockType. */
@Entity(tableName="sticker_packs")
public class StickerPackEntity {
    @PrimaryKey @NonNull public String packId;
    public String title, description, coverResName, unlockType="default", requiredAchievementKey;
    public int    sortOrder=0;
    public long   createdAt=System.currentTimeMillis();

    public StickerPackEntity() {
        packId = "";
    }
}
