package com.friendzone.app.db;
import androidx.annotation.NonNull;
import androidx.room.*;
/** TABULA: friends — draudzības saite starp diviem lietotājiem; statuss: "pending"|"accepted"|"blocked"|"declined". */
@Entity(tableName="friends",primaryKeys={"requesterUid","addresseeUid"},foreignKeys={@ForeignKey(entity=UserEntity.class,parentColumns="firebaseUid",childColumns="requesterUid",onDelete=ForeignKey.CASCADE),@ForeignKey(entity=UserEntity.class,parentColumns="firebaseUid",childColumns="addresseeUid",onDelete=ForeignKey.CASCADE)},indices={@Index("requesterUid"),@Index("addresseeUid"),@Index(value={"requesterUid","status"}),@Index(value={"addresseeUid","status"})})
public class FriendEntity {
    @NonNull
    public String  requesterUid;
    @NonNull
    public String addresseeUid;
    public String nicknameByRequester;
    public String  status="pending";
    public boolean locationSharedByRequester=false, locationSharedByAddressee=false;
    public long    createdAt=System.currentTimeMillis(), updatedAt=System.currentTimeMillis();
}
