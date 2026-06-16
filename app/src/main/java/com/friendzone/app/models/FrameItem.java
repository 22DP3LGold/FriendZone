package com.friendzone.app.models;
import com.friendzone.app.db.ProfileFrameEntity;
/** Rāmja UI modelis — apvieno ProfileFrameEntity ar lietotāja atbloķēšanas un aktīvā stāvokli. */
public class FrameItem {
    public ProfileFrameEntity frame;      // rāmja definīcija no DB
    public boolean isUnlocked;            // vai lietotājs ir atbloķējis šo rāmi
    public boolean isActive;              // vai šis rāmis pašlaik ir izvēlēts kā aktīvais
}
