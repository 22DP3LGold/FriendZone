package com.friendzone.app.models;
/** Viena atmiņas kārts spēlē — glabā emocijzīmi un pašreizējo apvērsuma/atbilstības stāvokli. */
public class MemoryCard {
    public int     id;              // unikālais kartes indekss tabulā
    public String  emoji;           // attēlotā emocijzīme (redzama, kad kārts ir apvērsta)
    public boolean isFlipped=false; // true, ja kārts ir apvērsta un redzama
    public boolean isMatched=false; // true, ja kārts jau ir savārota ar pāri
}
