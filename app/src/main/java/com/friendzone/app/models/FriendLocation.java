package com.friendzone.app.models;
/** Drauga atrašanās vietas momentuzņēmums — izmanto kartes marķieru attēlošanai. */
public class FriendLocation {
    public String uid, displayName, username, photoUrl;
    public String frameId;   // aktīvā rāmja ID — nosaka marķiera krāsu kartē
    public double latitude, longitude;
    public float  accuracy;  // GPS precizitāte metros
    public long   updatedAt; // pēdējās atjaunināšanas laika zīmogs
}
