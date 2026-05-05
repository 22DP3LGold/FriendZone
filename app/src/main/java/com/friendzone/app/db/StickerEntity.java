package com.friendzone.app.db;
import androidx.annotation.NonNull;
import androidx.room.*;
/** TABLE: stickers */
@Entity(tableName="stickers",foreignKeys=@ForeignKey(entity=StickerPackEntity.class,parentColumns="packId",childColumns="packId",onDelete=ForeignKey.CASCADE),indices=@Index("packId"))
public class StickerEntity {
    @PrimaryKey @NonNull public String stickerId;
    public String  packId, name, resName;
    public boolean isAnimated=false;
    public int     sortOrder=0;
}
