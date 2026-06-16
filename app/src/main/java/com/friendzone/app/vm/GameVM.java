package com.friendzone.app.vm;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.friendzone.app.db.GameEntity;
import com.friendzone.app.models.LeaderboardEntry;
import com.friendzone.app.models.ScoreResult;
import com.friendzone.app.repo.GameRepo;
import com.friendzone.app.util.Bag;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.schedulers.Schedulers;

/** Spēļu ViewModel — spēļu saraksts, rezultātu iesniegšana un rezultātu tabula. */
@HiltViewModel
public class GameVM extends ViewModel {

    private final GameRepo     repo;
    private final FirebaseAuth auth;
    private final Bag          bag = new Bag();

    private final MutableLiveData<List<GameEntity>>      _games       = new MutableLiveData<>();
    public  final LiveData<List<GameEntity>>              games        = _games;

    private final MutableLiveData<ScoreResult>           _result      = new MutableLiveData<>();
    public  final LiveData<ScoreResult>                   result       = _result;

    private final MutableLiveData<List<LeaderboardEntry>> _friendBoard = new MutableLiveData<>();
    public  final LiveData<List<LeaderboardEntry>>         friendBoard  = _friendBoard;

    private final MutableLiveData<String>                _error       = new MutableLiveData<>();
    public  final LiveData<String>                        error        = _error;

    @Inject
    public GameVM(GameRepo repo, FirebaseAuth auth) {
        this.repo = repo; this.auth = auth;
        bag.add(repo.observeAll()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(_games::setValue, e -> _error.setValue(e.getMessage())));
    }

    public void submit(String key, int score, long ms) { submit(key, score, ms, "normal"); }

    public void submit(String key, int score, long ms, String difficulty) {
        String uid = uid();
        if (uid == null) { _error.setValue("Nav pieslēgts"); return; }
        bag.add(repo.submit(uid, key, score, ms, difficulty)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(_result::setValue, e -> _error.setValue(e.getMessage())));
    }

    public void loadFriendBoard(String key) {
        String uid = uid();
        if (uid == null) return;
        bag.add(repo.friendLeaderboard(uid, key)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(_friendBoard::setValue, e -> _error.setValue(e.getMessage())));
    }

    public LiveData<List<LeaderboardEntry>> leaderboard(String key) {
        MutableLiveData<List<LeaderboardEntry>> ld = new MutableLiveData<>();
        String uid = uid();
        bag.add(repo.observeLeaderboardEntries(key, uid != null ? uid : "")
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(ld::setValue, e -> {}));
        return ld;
    }

    public void clearResult() { _result.setValue(null); }

    private String uid() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    @Override protected void onCleared() { bag.clear(); super.onCleared(); }
}
