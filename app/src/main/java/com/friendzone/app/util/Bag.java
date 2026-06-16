package com.friendzone.app.util;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
/** Plāns CompositeDisposable apvalks — ViewModel lietošanai RxJava abonementa pārvaldībai. */
public class Bag {
    private final CompositeDisposable cd=new CompositeDisposable();
    /** Pievieno jaunu abonementa izpildītāju kopai. */
    public void add(Disposable d){cd.add(d);}
    /** Atceļ visus abonementa izpildītājus, bet atstāj maisu lietojamu. */
    public void clear(){cd.clear();}
    /** Pilnīgi iznīcina maisu — pēc šī izsaukuma tas nav izmantojams. */
    public void dispose(){cd.dispose();}
}
