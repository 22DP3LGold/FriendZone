package com.friendzone.app.vm;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.friendzone.app.db.FriendDao;
import com.friendzone.app.db.FriendEntity;
import com.friendzone.app.db.UserDao;
import com.friendzone.app.db.UserEntity;
import com.friendzone.app.repo.AchRepo;
import com.friendzone.app.repo.AuthRepo;
import com.friendzone.app.repo.LocationRepo;
import com.friendzone.app.util.Bag;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

/** Draugu ViewModel — draugu saraksts, pieprasījumi, meklēšana un atrašanās vietas koplietošana. */
@HiltViewModel
public class FriendVM extends ViewModel {

    private final FriendDao    fd;
    private final UserDao      ud;
    private final LocationRepo lr;
    private final AchRepo      ar;
    private final AuthRepo     authRepo;
    private final FirebaseFirestore db;
    private final FirebaseAuth auth;
    private final Bag          bag = new Bag();
    private com.google.firebase.firestore.ListenerRegistration friendshipListener;

    private final MutableLiveData<List<UserEntity>>   _friends  = new MutableLiveData<>();
    public  final LiveData<List<UserEntity>>            friends   = _friends;

    private final MutableLiveData<List<UserEntity>>   _incomingUsers = new MutableLiveData<>();
    public  final LiveData<List<UserEntity>>            incomingUsers  = _incomingUsers;

    private final MutableLiveData<List<UserEntity>>   _search   = new MutableLiveData<>();
    public  final LiveData<List<UserEntity>>            search    = _search;

    private final MutableLiveData<String>             _msg      = new MutableLiveData<>();
    public  final LiveData<String>                     msg       = _msg;

    @Inject
    public FriendVM(FriendDao fd, UserDao ud, LocationRepo lr, AchRepo ar, AuthRepo authRepo, FirebaseFirestore db, FirebaseAuth auth) {
        this.fd = fd; this.ud = ud; this.lr = lr; this.ar = ar; this.authRepo = authRepo; this.db = db; this.auth = auth;
        observe();
    }

    private void observe() {
        String uid = uid();
        if (uid == null) return;

        // Listen for incoming and updated friend relationships in Firestore
        friendshipListener = db.collection("friendships")
            .whereArrayContains("uids", uid)
            .addSnapshotListener((snapshots, e) -> {
                if (e != null) {
                    Log.e("FriendVM", "SnapshotListener error", e);
                    return;
                }
                if (snapshots == null) {
                    Log.w("FriendVM", "Snapshots are null");
                    return;
                }
                Log.d("FriendVM", "Received " + snapshots.getDocumentChanges().size() + " document changes");
                for (DocumentChange dc : snapshots.getDocumentChanges()) {
                    String rUid = dc.getDocument().getString("requesterUid");
                    String aUid = dc.getDocument().getString("addresseeUid");
                    if (rUid == null || aUid == null) continue;

                    if (dc.getType() == DocumentChange.Type.ADDED || dc.getType() == DocumentChange.Type.MODIFIED) {
                        String status = dc.getDocument().getString("status");
                        if (status == null) continue;

                        FriendEntity f = new FriendEntity();
                        f.requesterUid = rUid;
                        f.addresseeUid = aUid;
                        f.status = status;
                        f.locationSharedByRequester = Boolean.TRUE.equals(dc.getDocument().getBoolean("locationSharedByRequester"));
                        f.locationSharedByAddressee = Boolean.TRUE.equals(dc.getDocument().getBoolean("locationSharedByAddressee"));
                        f.updatedAt = System.currentTimeMillis();

                        String otherUid = rUid.equals(uid) ? aUid : rUid;
                        // First ensure the other user exists in local DB, then upsert friendship
                        bag.add(authRepo.syncFromFirestore(otherUid)
                            .subscribeOn(Schedulers.io())
                            .subscribe(res -> {
                                fd.upsert(f).subscribeOn(Schedulers.io()).subscribe();
                            }, err -> {}));
                    } else if (dc.getType() == DocumentChange.Type.REMOVED) {
                        fd.remove(rUid, aUid).subscribeOn(Schedulers.io()).subscribe();
                    }
                }
            });

        // Novēro draugu sarakstu — pārvērš katru FriendEntity par UserEntity, lai iegūtu displeja datus
        bag.add(fd.observeFriends(uid)
            .subscribeOn(Schedulers.io())
            .flatMap(list -> {
                if (list.isEmpty()) return Flowable.just(new ArrayList<UserEntity>());
                List<Single<UserEntity>> tasks = new ArrayList<>();
                for (FriendEntity f : list) {
                    String friendUid = f.requesterUid.equals(uid) ? f.addresseeUid : f.requesterUid;
                    // defaultIfEmpty novērš NoSuchElementException, ja draugs nav lokālajā DB
                    UserEntity placeholder = new UserEntity();
                    placeholder.firebaseUid = friendUid;
                    placeholder.displayName = "Unknown";
                    placeholder.username    = friendUid;
                    tasks.add(ud.getByUid(friendUid).switchIfEmpty(Single.just(placeholder)));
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
            .flatMap(list -> {
                if (list.isEmpty()) return Flowable.just(new ArrayList<UserEntity>());
                List<Single<UserEntity>> tasks = new ArrayList<>();
                for (FriendEntity f : list) {
                    tasks.add(ud.getByUid(f.requesterUid).switchIfEmpty(Single.fromCallable(() -> {
                        // If not in local DB, we might need to sync it later, but for now placeholder
                        UserEntity u = new UserEntity(); u.firebaseUid = f.requesterUid; u.displayName = "Pending..."; return u;
                    })));
                }
                return Single.zip(tasks, objs -> {
                    List<UserEntity> result = new ArrayList<>();
                    for (Object o : objs) result.add((UserEntity) o);
                    return result;
                }).toFlowable();
            })
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(_incomingUsers::setValue, e -> {}));
    }

    public void search(String query) {
        String uid = uid();
        // First search locally
        bag.add(ud.search(query)
            .subscribeOn(Schedulers.io())
            .flatMap(list -> {
                if (!list.isEmpty()) return Single.just(list);
                // If local search is empty, search Firestore
                return Single.create(em -> {
                    db.collection("users")
                        .whereGreaterThanOrEqualTo("username", query)
                        .whereLessThanOrEqualTo("username", query + "\uf8ff")
                        .limit(10)
                        .get()
                        .addOnSuccessListener(docs -> {
                            Log.d("FriendVM", "Search success: found " + docs.size() + " users");
                            List<UserEntity> remote = new ArrayList<>();
                            for (com.google.firebase.firestore.DocumentSnapshot doc : docs) {
                                UserEntity u = new UserEntity();
                                u.firebaseUid = doc.getId();
                                u.username = doc.getString("username");
                                u.displayName = doc.getString("displayName");
                                u.photoUrl = doc.getString("photoUrl");
                                u.activeFrameId = doc.getString("activeFrameId");
                                remote.add(u);
                            }
                            em.onSuccess(remote);
                        })
                        .addOnFailureListener(e -> {
                            Log.e("FriendVM", "Search FAILED", e);
                            em.onSuccess(new ArrayList<>());
                        });
                });
            })
            .map(list -> {
                List<UserEntity> filtered = new ArrayList<>();
                for (UserEntity u : (List<UserEntity>)list) {
                    if (!u.firebaseUid.equals(uid)) filtered.add(u);
                }
                return filtered;
            })
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(_search::setValue, e -> {}));
    }

    public void sendRequest(String targetUid) {
        String uid = uid();
        if (uid == null || uid.equals(targetUid)) return;
        
        Log.d("FriendVM", "Attempting to send friend request to: " + targetUid);
        bag.add(fd.getRelationship(uid, targetUid)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                existing -> {
                    Log.d("FriendVM", "Relationship already exists: " + existing.status);
                    _msg.setValue("accepted".equals(existing.status) ? "Jau esat draugi!" : "Pieprasījums jau pastāv");
                },
                err -> {
                    Log.e("FriendVM", "Error checking relationship", err);
                    _msg.setValue("Datubāzes kļūda");
                },
                () -> {
                    // This is called when NO relationship exists (Maybe completes empty)
                    Log.d("FriendVM", "No existing relationship found, proceeding to sync and send");
                    performSendRequest(uid, targetUid);
                }
            ));
    }

    private void performSendRequest(String uid, String targetUid) {
        // Sync target user info first to ensure it's in local DB
        bag.add(authRepo.syncFromFirestore(targetUid)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(res -> {
                if (!res.isSuccess()) {
                    Log.e("FriendVM", "Sync failed for target user: " + targetUid + " - " + res.message);
                    _msg.setValue("Lietotājs nav atrasts");
                    return;
                }
                Map<String, Object> map = new HashMap<>();
                List<String> participants = new ArrayList<>();
                participants.add(uid);
                participants.add(targetUid);
                
                map.put("uids", participants);
                map.put("requesterUid", uid);
                map.put("addresseeUid", targetUid);
                map.put("status", "pending");
                map.put("locationSharedByRequester", false);
                map.put("locationSharedByAddressee", false);
                map.put("createdAt", System.currentTimeMillis());
                map.put("updatedAt", System.currentTimeMillis());

                db.collection("friendships")
                    .document(uid + "_" + targetUid)
                    .set(map)
                    .addOnSuccessListener(v -> {
                        Log.d("FriendVM", "Request sent successfully to Firestore: " + targetUid);
                        _msg.setValue("Pieprasījums nosūtīts!");
                    })
                    .addOnFailureListener(e -> {
                        Log.e("FriendVM", "FAILED to send request to Firestore", e);
                        _msg.setValue("Neizdevās nosūtīt: " + e.getMessage());
                    });
            }, e -> {
                Log.e("FriendVM", "Sync exception for user: " + targetUid, e);
                _msg.setValue("Lietotājs nav atrasts");
            }));
    }

    public void accept(String requesterUid) {
        String uid = uid();
        if (uid == null) return;

        db.collection("friendships").document(requesterUid + "_" + uid)
            .update("status", "accepted", "updatedAt", System.currentTimeMillis())
            .addOnSuccessListener(v -> {
                _msg.setValue("Pieņemts!");
                bag.add(ar.check(uid, "friend_count", null).subscribeOn(Schedulers.io()).subscribe());
            });
    }

    public void decline(String requesterUid) {
        String uid = uid();
        if (uid == null) return;
        db.collection("friendships").document(requesterUid + "_" + uid).delete();
    }

    public void remove(String friendUid) {
        String uid = uid();
        if (uid == null) return;
        // Delete either possible document ID
        db.collection("friendships").document(uid + "_" + friendUid).delete();
        db.collection("friendships").document(friendUid + "_" + uid).delete();
    }

    public void toggleLocation(String friendUid, boolean enabled) {
        String uid = uid();
        if (uid != null) lr.setWithFriend(uid, friendUid, enabled);
    }

    public void clearMsg() { _msg.setValue(null); }

    private String uid() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    @Override protected void onCleared() {
        if (friendshipListener != null) friendshipListener.remove();
        bag.clear();
        super.onCleared();
    }
}
