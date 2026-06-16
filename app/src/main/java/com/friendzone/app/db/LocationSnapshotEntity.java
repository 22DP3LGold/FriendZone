package com.friendzone.app.db;
import androidx.room.*;
/** TABULA: location_snapshots — atrašanās vietas momentuzņēmumi; tiek dzēsti pēc 24 stundām. */
@Entity(tableName="location_snapshots",foreignKeys=@ForeignKey(entity=UserEntity.class,parentColumns="firebaseUid",childColumns="userUid",onDelete=ForeignKey.CASCADE),indices={@Index("userUid"),@Index(value={"userUid","recordedAt"})})
public class LocationSnapshotEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String userUid;
    public double latitude, longitude;
    public float  accuracy;
    public Double altitude;
    public Float  speedMs;
    public long   recordedAt=System.currentTimeMillis();
}
