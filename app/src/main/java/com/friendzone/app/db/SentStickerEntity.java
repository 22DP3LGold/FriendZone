package com.friendzone.app.db;
import androidx.room.*;
/** TABLE: sent_stickers */
@Entity(tableName="sent_stickers",indices={@Index("senderUid"),@Index("receiverUid")})
public class SentStickerEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String stickerId, senderUid, receiverUid, message;
    public long   sentAt=System.currentTimeMillis();
}
