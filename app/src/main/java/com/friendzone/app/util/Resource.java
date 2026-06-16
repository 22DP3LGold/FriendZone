package com.friendzone.app.util;
import androidx.annotation.*;
/**
 * Sealed stāvokļa apvalks ViewModel → UI datu plūsmām.
 * Katrs stāvoklis: SUCCESS (dati), ERROR (ziņojums), LOADING (nav datu).
 */
public class Resource<T> {
    public enum Status { SUCCESS, ERROR, LOADING }
    @NonNull  public final Status status;
    @Nullable public final T      data;
    @Nullable public final String message;
    private Resource(@NonNull Status s,@Nullable T d,@Nullable String m){status=s;data=d;message=m;}
    /** Izveido veiksmīgu resursu ar datiem. */
    public static <T> Resource<T> success(@NonNull T d){return new Resource<>(Status.SUCCESS,d,null);}
    /** Izveido kļūdas resursu ar ziņojumu. */
    public static <T> Resource<T> error(@NonNull String m){return new Resource<>(Status.ERROR,null,m);}
    /** Izveido ielādes stāvokļa resursu. */
    public static <T> Resource<T> loading(){return new Resource<>(Status.LOADING,null,null);}
    public boolean isSuccess(){return status==Status.SUCCESS;}
    public boolean isError(){return status==Status.ERROR;}
    public boolean isLoading(){return status==Status.LOADING;}
}
