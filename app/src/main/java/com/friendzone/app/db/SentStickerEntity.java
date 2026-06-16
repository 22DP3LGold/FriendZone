package com.friendzone.app.db;
import androidx.room.*;
/** TABULA: sent_stickers — nosūtītās uzlīmes starp draugiem; izmanto sasniegumu pārbaudei. */
@Entity(tableName="sent_stickers",indices={@Index("senderUid"),@Index("receiverUid")})
public class SentStickerEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String stickerId, senderUid, receiverUid, message;
    public long   sentAt=System.currentTimeMillis();
}
