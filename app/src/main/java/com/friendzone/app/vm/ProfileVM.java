package com.friendzone.app.vm;
import androidx.lifecycle.*; import com.friendzone.app.db.*;
import com.friendzone.app.models.FrameItem; import com.friendzone.app.repo.AuthRepo;
import com.friendzone.app.repo.LocationRepo; import com.friendzone.app.util.Bag;
import com.friendzone.app.util.Resource;
import com.google.firebase.auth.FirebaseAuth;
import java.util.*; import java.util.concurrent.TimeUnit;
import javax.inject.Inject;
import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Flowable; import io.reactivex.rxjava3.schedulers.Schedulers;

/** Profila ViewModel — lietotāja dati, sērija, sasniegumu skaits, rāmji un attāluma statistika. */
@HiltViewModel
public class ProfileVM extends ViewModel {
    private final AuthRepo authRepo; private final UserDao ud;
    private final ProfileFrameDao pfd; private final LoginStreakDao lsd;
    private final AchievementDao ad; private final FirebaseAuth auth;
    private final LocationRepo locRepo; private final Bag bag = new Bag();

    public final MutableLiveData<UserEntity> user = new MutableLiveData<>();
    public final MutableLiveData<LoginStreakEntity> streak = new MutableLiveData<>();
    public final MutableLiveData<Integer> achCount = new MutableLiveData<>(0);
    public final MutableLiveData<List<FrameItem>> frames = new MutableLiveData<>();
    // Attālums km: indekss 0=šodien, 1=nedēļa, 2=mēnesis
    public final MutableLiveData<double[]> distances = new MutableLiveData<>(new double[]{0,0,0});

    public final MutableLiveData<Boolean> syncLoading = new MutableLiveData<>(false);
    public final MutableLiveData<String> syncSuccess = new MutableLiveData<>();
    public final MutableLiveData<String> syncError = new MutableLiveData<>();

    @Inject public ProfileVM(AuthRepo authRepo, UserDao ud, ProfileFrameDao pfd,
                             LoginStreakDao lsd, AchievementDao ad, FirebaseAuth auth,
                             LocationRepo locRepo) {
        this.authRepo=authRepo; this.ud=ud; this.pfd=pfd;
        this.lsd=lsd; this.ad=ad; this.auth=auth; this.locRepo=locRepo;
        observe();
    }

    private void observe() {
        String uid = uid(); if (uid == null) return;
        bag.add(ud.observeByUid(uid).subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread()).subscribe(user::setValue, e->{}));
        bag.add(lsd.observe(uid).subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread()).subscribe(streak::setValue, e->{}));
        bag.add(ad.count(uid).subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread()).subscribe(achCount::setValue, e->{}));
        bag.add(Flowable.combineLatest(pfd.observeAll(), pfd.observeUnlockedIds(uid),
            ud.observeByUid(uid), (all, unlocked, u) -> {
                List<FrameItem> list = new ArrayList<>();
                for (ProfileFrameEntity f : all) {
                    FrameItem fi = new FrameItem(); fi.frame=f;
                    fi.isUnlocked=unlocked.contains(f.frameId);
                    fi.isActive=f.frameId.equals(u.activeFrameId); list.add(fi);
                } return list;
            }).subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread()).subscribe(frames::setValue, e->{}));
        loadDistances(uid);
    }

    public void loadDistances(String uid) {
        long now = System.currentTimeMillis();
        long startOfDay   = now - TimeUnit.HOURS.toMillis(24);
        long startOfWeek  = now - TimeUnit.DAYS.toMillis(7);
        long startOfMonth = now - TimeUnit.DAYS.toMillis(30);
        bag.add(locRepo.distanceKm(uid, startOfDay, now)
            .flatMap(d -> locRepo.distanceKm(uid, startOfWeek, now)
            .flatMap(w -> locRepo.distanceKm(uid, startOfMonth, now)
            .map(m -> new double[]{d, w, m})))
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(distances::setValue, e->{}));
    }

    public void setFrame(String fid) {
        String uid = uid(); if (uid==null) return;
        bag.add(ud.setActiveFrame(uid, fid, System.currentTimeMillis())
            .subscribeOn(Schedulers.io()).subscribe());
    }
    public void signOut() {
        String uid = uid();
        if (uid != null) ud.setOnlineStatus(uid, false, System.currentTimeMillis())
            .subscribeOn(Schedulers.io()).subscribe();
        authRepo.signOut();
    }
    public void syncProfile() {
        String uid = uid(); if (uid == null) return;
        syncLoading.setValue(true);
        bag.add(authRepo.syncFromFirestore(uid)
            .subscribe(res -> {
                syncLoading.setValue(false);
                if (res.isError()) syncError.setValue(res.message);
                else if (res.data != null) syncSuccess.setValue("Profils sinhronizēts! Loma: " + res.data.role);
            }, e -> {
                syncLoading.setValue(false);
                syncError.setValue(e.getMessage());
            }));
    }

    private String uid() { return auth.getCurrentUser()!=null ? auth.getCurrentUser().getUid() : null; }
    @Override protected void onCleared() { bag.clear(); super.onCleared(); }
}
