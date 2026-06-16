package com.friendzone.app.db;
import androidx.room.*;
/** TABULA: notifications — lietotājam saņemti paziņojumi (sasniegumi, draugu pieprasījumi, admin ziņas). */
@Entity(tableName="notifications",foreignKeys=@ForeignKey(entity=UserEntity.class,parentColumns="firebaseUid",childColumns="recipientUid",onDelete=ForeignKey.CASCADE),indices={@Index("recipientUid"),@Index(value={"recipientUid","isRead"})})
public class NotificationEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String  recipientUid, senderUid, type, title, body, deepLinkData;
    public boolean isRead=false;
    public long    createdAt=System.currentTimeMillis();
}
