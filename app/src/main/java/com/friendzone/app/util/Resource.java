package com.friendzone.app.util;
import androidx.annotation.*;
public class Resource<T> {
    public enum Status { SUCCESS, ERROR, LOADING }
    @NonNull  public final Status status;
    @Nullable public final T      data;
    @Nullable public final String message;
    private Resource(@NonNull Status s,@Nullable T d,@Nullable String m){status=s;data=d;message=m;}
    public static <T> Resource<T> success(@NonNull T d){return new Resource<>(Status.SUCCESS,d,null);}
    public static <T> Resource<T> error(@NonNull String m){return new Resource<>(Status.ERROR,null,m);}
    public static <T> Resource<T> loading(){return new Resource<>(Status.LOADING,null,null);}
    public boolean isSuccess(){return status==Status.SUCCESS;}
    public boolean isError(){return status==Status.ERROR;}
    public boolean isLoading(){return status==Status.LOADING;}
}
