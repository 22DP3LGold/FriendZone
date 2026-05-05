package com.friendzone.app.db;
import androidx.room.*;
/** TABLE: admin_logs */
@Entity(tableName="admin_logs",indices={@Index("adminUid"),@Index("targetUid"),@Index("actionType")})
public class AdminLogEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String adminUid, targetUid, actionType, description, metadata;
    public long   performedAt=System.currentTimeMillis();
}
