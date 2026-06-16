package com.friendzone.app.db;
import androidx.room.*; 
/** TABULA: users — katrs reģistrētais lietotājs; firebaseUid, username un email ir unikāli. */
@Entity(tableName="users",indices={@Index(value={"firebaseUid"},unique=true),@Index(value={"username"},unique=true),@Index(value={"email"},unique=true)})
public class UserEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String  firebaseUid, username, email, displayName, photoUrl;
    public String  authProvider="email", role="user", bio, activeFrameId, banReason;
    public int     totalPoints=0, level=1;   // punkti un aprēķinātais līmenis
    public boolean locationSharingEnabled=false, isOnline=false, isBanned=false, notificationsEnabled=true, friendRequestsEnabled=true;
    public Long    lastLocationUpdatedAt, bannedUntil; // NULL = nav ierobežojuma
    public long    lastSeenAt=System.currentTimeMillis(), createdAt=System.currentTimeMillis(), updatedAt=System.currentTimeMillis();
}
