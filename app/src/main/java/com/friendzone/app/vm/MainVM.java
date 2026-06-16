package com.friendzone.app.vm;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.friendzone.app.db.NotificationDao;
import com.friendzone.app.db.UserDao;
import com.friendzone.app.util.Bag;
import com.google.firebase.auth.FirebaseAuth;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.schedulers.Schedulers;

/** Galvenās aktivitātes ViewModel — novēro neizlasīto paziņojumu skaitu un admina statusu. */
@HiltViewModel
public class MainVM extends ViewModel {

    private final FirebaseAuth    auth;
    private final UserDao         ud;
    private final NotificationDao nd;
    private final Bag             bag = new Bag();

    private final MutableLiveData<Integer> _unread  = new MutableLiveData<>(0);
    public  final LiveData<Integer>         unread   = _unread;

    private final MutableLiveData<Boolean> _isAdmin = new MutableLiveData<>(false);
    public  final LiveData<Boolean>         isAdmin  = _isAdmin;

    @Inject
    public MainVM(FirebaseAuth auth, UserDao ud, NotificationDao nd) {
        this.auth = auth; this.ud = ud; this.nd = nd;
        init();
    }

    private void init() {
        String uid = uid();
        if (uid == null) return;
        bag.add(nd.unreadCount(uid)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(_unread::setValue, e -> {}));
        bag.add(ud.observeByUid(uid)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(u -> _isAdmin.setValue(u != null && u.role != null && (u.role.equalsIgnoreCase("admin") || u.role.equalsIgnoreCase("moderator"))),
                           e -> {}));
    }

    private String uid() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    @Override protected void onCleared() { bag.clear(); super.onCleared(); }
}
