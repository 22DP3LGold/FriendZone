package com.friendzone.app.vm;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.friendzone.app.db.UserEntity;
import com.friendzone.app.repo.AuthRepo;
import com.friendzone.app.util.Bag;
import com.friendzone.app.util.Resource;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;

/** Autentifikācijas ViewModel — apstrādā pierakstīšanos, reģistrāciju un paroles atjaunošanu. */
@HiltViewModel
public class AuthVM extends ViewModel {

    private final AuthRepo repo;
    private final Bag bag = new Bag();

    private final MutableLiveData<Resource<UserEntity>> _state = new MutableLiveData<>();
    public  final LiveData<Resource<UserEntity>>         state  = _state;

    @Inject
    public AuthVM(AuthRepo repo) { this.repo = repo; }

    public void googleSignIn(GoogleSignInAccount account) {
        _state.setValue(Resource.loading());
        bag.add(repo.googleSignIn(account)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(_state::setValue,
                        e -> _state.setValue(Resource.error(e.getMessage() != null ? e.getMessage() : "Kļūda"))));
    }

    public void login(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) { _state.setValue(Resource.error("Aizpildi visus laukus")); return; }
        _state.setValue(Resource.loading());
        bag.add(repo.emailSignIn(email, password)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(_state::setValue,
                        e -> _state.setValue(Resource.error(e.getMessage() != null ? e.getMessage() : "Kļūda"))));
    }

    public void register(String email, String password, String username, String displayName) {
        if (email.isEmpty() || password.isEmpty() || username.isEmpty() || displayName.isEmpty()) {
            _state.setValue(Resource.error("Aizpildi visus laukus")); return;
        }
        if (password.length() < 6) { _state.setValue(Resource.error("Parole — min. 6 rakstzīmes")); return; }
        if (!username.matches("^[a-zA-Z0-9_]{3,20}$")) {
            _state.setValue(Resource.error("Lietotājvārds: 3–20 rakstzīmes, tikai burti/cipari/_")); return;
        }
        _state.setValue(Resource.loading());
        bag.add(repo.emailRegister(email, password, username, displayName)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(_state::setValue,
                        e -> _state.setValue(Resource.error(e.getMessage() != null ? e.getMessage() : "Kļūda"))));
    }

    public void resetPassword(String email) {
        if (!email.isEmpty()) bag.add(repo.resetPassword(email).subscribe(r -> {}, e -> {}));
    }

    @Override protected void onCleared() { bag.clear(); super.onCleared(); }
}
