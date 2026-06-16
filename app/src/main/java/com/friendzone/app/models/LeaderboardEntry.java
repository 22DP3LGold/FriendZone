package com.friendzone.app.models;
/** Viena rindas ieraksts rezultātu tabulā — apvieno spēlētāja datus ar viņa rezultātu. */
public class LeaderboardEntry {
    public int    rank, score;        // vieta un punkti tabulas rindā
    public String userUid, displayName, username, photoUrl, activeFrameId;
    public boolean isCurrentUser;     // true, ja šis ieraksts attiecas uz pieslēgto lietotāju
}
