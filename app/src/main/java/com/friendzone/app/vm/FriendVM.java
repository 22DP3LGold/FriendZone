package com.friendzone.app.vm;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.friendzone.app.db.FriendDao;
import com.friendzone.app.db.FriendEntity;
import com.friendzone.app.db.UserDao;
import com.friendzone.app.db.UserEntity;
import com.friendzone.app.repo.AchRepo;
import com.friendzone.app.repo.LocationRepo;
import com.friendzone.app.util.Bag;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

@HiltViewModel
public class FriendVM extends ViewModel {

    private final FriendDao    fd;
    private final UserDao      ud;
    private final LocationRepo lr;
    private final AchRepo      ar;
    private final FirebaseAuth auth;
    private final Bag          bag = new Bag();

    private final MutableLiveData<List<UserEntity>>   _friends  = new MutableLiveData<>();
    public  final LiveData<List<UserEntity>>            friends   = _friends;

    private final MutableLiveData<List<FriendEntity>> _requests = new MutableLiveData<>();
    public  final LiveData<List<FriendEntity>>         requests  = _requests;

    private final MutableLiveData<List<UserEntity>>   _search   = new MutableLiveData<>();
    public  final LiveData<List<UserEntity>>            search    = _search;

    private final MutableLiveData<String>             _msg      = new MutableLiveData<>();
    public  final LiveData<String>                     msg       = _msg;

    @Inject
    public FriendVM(FriendDao fd, UserDao ud, LocationRepo lr, AchRepo ar, FirebaseAuth auth) {
        this.fd = fd; this.ud = ud; this.lr = lr; this.ar = ar; this.auth = auth;
        observe();
    }

    private void observe() {
        String uid = uid();
        if (uid == null) return;

        // Observe friends list — resolve each FriendEntity to a UserEntity
        bag.add(fd.observeFriends(uid)
            .subscribeOn(Schedulers.io())
            .flatMap(list -> {
                if (list.isEmpty()) return Flowable.just(new ArrayList<UserEntity>());
                List<Single<UserEntity>> tasks = new ArrayList<>();
                for (FriendEntity f : list) {
                    String friendUid = f.requesterUid.equals(uid) ? f.addresseeUid : f.requesterUid;
                    tasks.add(ud.getByUid(friendUid).toSingle());
                }
                return Single.zip(tasks, objs -> {
                    List<UserEntity> result = new ArrayList<>();
                    for (Object o : objs) result.add((UserEntity) o);
                    return result;
                }).toFlowable();
            })
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(_friends::setValue, e -> {}));

        bag.add(fd.observeIncoming(uid)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(_requests::setValue, e -> {}));
    }

    public void search(String query) {
        String uid = uid();
        bag.add(ud.search(query)
            .subscribeOn(Schedulers.io())
            .map(list -> {
                List<UserEntity> filtered = new ArrayList<>();
                for (UserEntity u : list) {
                    if (!u.firebaseUid.equals(uid)) filtered.add(u);
                }
                return filtered;
            })
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(_search::setValue, e -> {}));
    }

    public void sendRequest(String targetUid) {
        String uid = uid();
        if (uid == null) return;
        bag.add(fd.getRelationship(uid, targetUid)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                existing -> _msg.setValue("accepted".equals(existing.status) ? "Already friends!" : "Request already exists"),
                err -> {
                    // No relationship exists — create request
                    FriendEntity f = new FriendEntity();
                    f.requesterUid = uid;
                    f.addresseeUid = targetUid;
                    bag.add(fd.upsert(f)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(() -> _msg.setValue("Request sent!"), e -> {}));
                }
            ));
    }

    public void accept(String requesterUid) {
        String uid = uid();
        if (uid == null) return;
        // Accept and create the reverse row so both sides see each other
        Completable acceptAndReverse = fd.accept(requesterUid, uid, System.currentTimeMillis())
            .andThen(Completable.fromAction(() -> {
                FriendEntity reverse = new FriendEntity();
                reverse.requesterUid = uid;
                reverse.addresseeUid = requesterUid;
                reverse.status = "accepted";
                fd.upsert(reverse).subscribeOn(Schedulers.io()).subscribe();
            }));
        bag.add(acceptAndReverse
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(() -> {
                _msg.setValue("Accepted!");
                bag.add(ar.check(uid, "friend_count", null).subscribeOn(Schedulers.io()).subscribe());
            }, e -> {}));
    }

    public void decline(String requesterUid) {
        String uid = uid();
        if (uid == null) return;
        FriendEntity f = new FriendEntity();
        f.requesterUid = requesterUid;
        f.addresseeUid = uid;
        f.status = "declined";
        bag.add(fd.upsert(f)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(() -> _msg.setValue("Declined"), e -> {}));
    }

    public void remove(String friendUid) {
        String uid = uid();
        if (uid == null) return;
        bag.add(fd.remove(uid, friendUid)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(() -> _msg.setValue("Removed"), e -> {}));
    }

    public void toggleLocation(String friendUid, boolean enabled) {
        String uid = uid();
        if (uid != null) lr.setWithFriend(uid, friendUid, enabled);
    }

    public void clearMsg() { _msg.setValue(null); }

    private String uid() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    @Override protected void onCleared() { bag.clear(); super.onCleared(); }
}
