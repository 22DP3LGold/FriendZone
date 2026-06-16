package com.friendzone.app.db;
import androidx.room.*;
/** TABULA: admin_logs — administratora veikto darbību žurnāls (bloķēšana, punktu korekcija u.c.). */
@Entity(tableName="admin_logs",indices={@Index("adminUid"),@Index("targetUid"),@Index("actionType")})
public class AdminLogEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String adminUid, targetUid, actionType, description, metadata;
    public long   performedAt=System.currentTimeMillis();
}
