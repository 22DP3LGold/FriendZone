package com.friendzone.app.vm;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.friendzone.app.db.UserDao;
import com.friendzone.app.models.FriendLocation;
import com.friendzone.app.repo.LocationRepo;
import com.friendzone.app.util.Bag;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.schedulers.Schedulers;

/** Kartes ViewModel — draugu atrašanās vietas ielāde un atrašanās vietas koplietošanas stāvoklis. */
@HiltViewModel
public class MapVM extends ViewModel {

    private final LocationRepo lr;
    private final UserDao      ud;
    private final FirebaseAuth auth;
    private final Bag          bag = new Bag();

    private final MutableLiveData<List<FriendLocation>> _locs    = new MutableLiveData<>();
    public  final LiveData<List<FriendLocation>>         locs     = _locs;

    private final MutableLiveData<Boolean>              _sharing = new MutableLiveData<>(false);
    public  final LiveData<Boolean>                      sharing  = _sharing;

    @Inject
    public MapVM(LocationRepo lr, UserDao ud, FirebaseAuth auth) {
        this.lr = lr; this.ud = ud; this.auth = auth;
        loadSharing();
    }

    public void loadFriendLocs() {
        String uid = uid();
        if (uid == null) return;
        bag.add(lr.friendLocations(uid)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(_locs::setValue, e -> {}));
    }

    public void setSharing(boolean enabled) {
        String uid = uid();
        if (uid == null) return;
        lr.setGlobal(uid, enabled);
        _sharing.setValue(enabled);
    }

    private void loadSharing() {
        String uid = uid();
        if (uid == null) return;
        bag.add(ud.getByUid(uid)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(u -> _sharing.setValue(u.locationSharingEnabled), e -> {}));
    }

    private String uid() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    @Override protected void onCleared() { bag.clear(); super.onCleared(); }
}
