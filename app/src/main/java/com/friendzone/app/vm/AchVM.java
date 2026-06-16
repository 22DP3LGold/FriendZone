package com.friendzone.app.vm;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.friendzone.app.db.AchievementEntity;
import com.friendzone.app.db.UserAchievementEntity;
import com.friendzone.app.models.AchievementItem;
import com.friendzone.app.repo.AchRepo;
import com.friendzone.app.util.Bag;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.schedulers.Schedulers;

/** Sasniegumu ViewModel — apvieno sasniegumu definīcijas ar lietotāja atbloķēšanas stāvokli. */
@HiltViewModel
public class AchVM extends ViewModel {

    private final AchRepo      repo;
    private final FirebaseAuth auth;
    private final Bag          bag = new Bag();

    private final MutableLiveData<List<AchievementItem>> _items = new MutableLiveData<>();
    public  final LiveData<List<AchievementItem>>         items  = _items;

    @Inject
    public AchVM(AchRepo repo, FirebaseAuth auth) {
        this.repo = repo; this.auth = auth;
        observe();
    }

    private void observe() {
        String uid = uid();
        if (uid == null) return;
        bag.add(Flowable.combineLatest(
                repo.observeAll(),
                repo.observeUserAchs(uid),
                (all, userAchs) -> {
                    Map<String, UserAchievementEntity> map = new HashMap<>();
                    for (UserAchievementEntity ua : userAchs) map.put(ua.achievementKey, ua);

                    List<AchievementItem> list = new ArrayList<>();
                    for (AchievementEntity a : all) {
                        UserAchievementEntity ua = map.get(a.achievementKey);
                        boolean unlocked = ua != null;
                        if (a.isSecret && !unlocked) continue; // slēpj slepenos sasniegumus līdz atbloķēšanai
                        AchievementItem item = new AchievementItem();
                        item.achievement   = a;
                        item.isUnlocked    = unlocked;
                        item.unlockedAt    = ua != null ? ua.unlockedAt : 0;
                        item.rewardClaimed = ua != null && ua.rewardClaimed;
                        list.add(item);
                    }
                    list.sort((x, y) -> {
                        if (x.isUnlocked != y.isUnlocked) return x.isUnlocked ? -1 : 1;
                        return Integer.compare(x.achievement.sortOrder, y.achievement.sortOrder);
                    });
                    return list;
                })
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(_items::setValue, e -> {}));
    }

    public void claimReward(String achievementKey) {
        String uid = uid();
        if (uid != null)
            bag.add(repo.claimReward(uid, achievementKey).subscribeOn(Schedulers.io()).subscribe());
    }

    private String uid() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    @Override protected void onCleared() { bag.clear(); super.onCleared(); }
}
