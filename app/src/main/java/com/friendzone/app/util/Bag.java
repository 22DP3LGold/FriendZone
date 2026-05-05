package com.friendzone.app.util;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
/** Thin wrapper around CompositeDisposable for ViewModel use. */
public class Bag {
    private final CompositeDisposable cd=new CompositeDisposable();
    public void add(Disposable d){cd.add(d);}
    public void clear(){cd.clear();}
    public void dispose(){cd.dispose();}
}
