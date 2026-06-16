package com.friendzone.app.vm;
import androidx.lifecycle.*;
import com.friendzone.app.db.*;
import com.friendzone.app.repo.AdminRepo; import com.friendzone.app.repo.GameRepo;
import com.friendzone.app.util.Bag;
import com.google.firebase.auth.FirebaseAuth;
import java.util.*; import javax.inject.Inject;
import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.schedulers.Schedulers;

/** Administratora ViewModel — pārbauda tiesības, ielādē lietotājus/spēles/žurnālus, CSV eksports. */
@HiltViewModel
public class AdminVM extends ViewModel {
    private final AdminRepo adminRepo; private final GameRepo gameRepo;
    private final AchievementDao ad; private final ProfileFrameDao pfd;
    private final FirebaseAuth auth; private final com.friendzone.app.repo.AuthRepo authRepo;
    private final Bag bag = new Bag();

    public final MutableLiveData<Boolean> isAdmin = new MutableLiveData<>();
    public final MutableLiveData<List<UserEntity>> users = new MutableLiveData<>();
    public final MutableLiveData<List<GameEntity>> games = new MutableLiveData<>();
    public final MutableLiveData<List<AdminLogEntity>> logs = new MutableLiveData<>();
    public final MutableLiveData<List<String>> achKeys = new MutableLiveData<>();
    public final MutableLiveData<List<String>> frameIds = new MutableLiveData<>();
    public final MutableLiveData<String> stats = new MutableLiveData<>();
    // Diagrammas dati: [kopāLietotāji, tiešsaistē, bloķēti]
    public final MutableLiveData<int[]> chartData = new MutableLiveData<>(new int[]{0,0,0,0});
    // Aktivizētājs CSV eksportam — satur CSV virkni, ko saglabā fails
    public final MutableLiveData<String> csvExportData = new MutableLiveData<>();

    @Inject public AdminVM(AdminRepo adminRepo, GameRepo gameRepo,
                           AchievementDao ad, ProfileFrameDao pfd,
                           FirebaseAuth auth, com.friendzone.app.repo.AuthRepo authRepo) {
        this.adminRepo=adminRepo; this.gameRepo=gameRepo;
        this.ad=ad; this.pfd=pfd; this.auth=auth; this.authRepo = authRepo;
        checkAdmin();
    }

    private void checkAdmin() {
        String uid = adminUid();
        if (uid.isEmpty()) {
            isAdmin.setValue(false);
            return;
        }
        // Vispirms sinhronizē ar Firestore, lai vietējā loma būtu aktuāla
        bag.add(authRepo.syncFromFirestore(uid)
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(res -> {
                // Pēc sinhronizācijas pārbauda lokālo DB (kas tagad ir atjaunināta)
                bag.add(adminRepo.isAdmin(uid)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(ok -> {
                        isAdmin.setValue(ok);
                        if (ok) loadAll();
                    }, e -> isAdmin.setValue(false)));
            }, e -> {
                // Sinhronizācijas kļūda — mēģina lokālo DB kā rezervi
                bag.add(adminRepo.isAdmin(uid)
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(ok -> {
                        isAdmin.setValue(ok);
                        if (ok) loadAll();
                    }, e2 -> isAdmin.setValue(false)));
            }));
    }

    private void loadAll() {
        bag.add(adminRepo.allUsers().subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread()).subscribe(list -> {
                users.setValue(list);
                refreshChartData(list);
            }, e->{}));
        bag.add(adminRepo.logs().subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread()).subscribe(logs::setValue, e->{}));
        bag.add(gameRepo.observeAll().subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread()).subscribe(games::setValue, e->{}));
        bag.add(adminRepo.userCount().subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(n -> stats.setValue("Kopā lietotāji: " + n), e->{}));
        bag.add(ad.allKeys().subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread()).subscribe(achKeys::setValue, e->{}));
        bag.add(pfd.allIds().subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread()).subscribe(frameIds::setValue, e->{}));
    }

    private void refreshChartData(List<UserEntity> list) {
        int total = list.size();
        long now = System.currentTimeMillis();
        long cutoff = now - 5 * 60 * 1000L; // tiešsaistē = aktīvs pēdējās 5 minūtēs
        int online = 0, banned = 0;
        for (UserEntity u : list) {
            if (u.isBanned) banned++;
            if (u.lastLocationUpdatedAt != null && u.lastLocationUpdatedAt > cutoff) online++;
        }
        chartData.setValue(new int[]{total, online, banned});
    }

    public void refreshUsers() { loadAll(); }

    /** Izveido CSV virkni ar visiem lietotājiem un nosūta csvExportData novērotājam. */
    public void exportUsersCsv() {
        bag.add(adminRepo.allUsers().subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread()).subscribe(list -> {
                StringBuilder sb = new StringBuilder("firebaseUid,username,email,role,totalPoints,level,isBanned\n");
                for (UserEntity u : list) {
                    sb.append(csv(u.firebaseUid)).append(',')
                      .append(csv(u.username)).append(',')
                      .append(csv(u.email)).append(',')
                      .append(csv(u.role)).append(',')
                      .append(u.totalPoints).append(',')
                      .append(u.level).append(',')
                      .append(u.isBanned).append('\n');
                }
                csvExportData.setValue(sb.toString());
            }, e->{}));
    }

    /** Izveido CSV virkni ar spēļu rezultātiem un nosūta csvExportData novērotājam. */
    public void exportScoresCsv() {
        bag.add(adminRepo.allScores().subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread()).subscribe(list -> {
                StringBuilder sb = new StringBuilder("id,userUid,gameKey,score,pointsEarned,difficulty,playedAt\n");
                for (GameScoreEntity g : list) {
                    sb.append(g.id).append(',')
                      .append(csv(g.userUid)).append(',')
                      .append(csv(g.gameKey)).append(',')
                      .append(g.score).append(',')
                      .append(g.pointsEarned).append(',')
                      .append(csv(g.difficulty)).append(',')
                      .append(g.playedAt).append('\n');
                }
                csvExportData.setValue(sb.toString());
            }, e->{}));
    }

    private String csv(String s) { return s == null ? "" : "\"" + s.replace("\"","\"\"") + "\""; }

    public void ban(String uid, String reason, Integer hours)   { bag.add(adminRepo.ban(adminUid(),uid,reason,hours).subscribeOn(Schedulers.io()).subscribe()); }
    public void unban(String uid)                               { bag.add(adminRepo.unban(adminUid(),uid).subscribeOn(Schedulers.io()).subscribe()); }
    public void promote(String uid)                             { bag.add(adminRepo.promote(adminUid(),uid).subscribeOn(Schedulers.io()).subscribe()); }
    public void adjustPoints(String uid, int delta)             { bag.add(adminRepo.adjustPoints(adminUid(),uid,delta).subscribeOn(Schedulers.io()).subscribe()); }
    public void grantAch(String uid, String key)                { bag.add(adminRepo.grantAch(adminUid(),uid,key).subscribeOn(Schedulers.io()).subscribe()); }
    public void grantFrame(String uid, String frameId)          { bag.add(adminRepo.grantFrame(adminUid(),uid,frameId).subscribeOn(Schedulers.io()).subscribe()); }
    public void setGameStatus(String key, String status)        { bag.add(adminRepo.setGameStatus(adminUid(),key,status).subscribeOn(Schedulers.io()).subscribe()); }
    public void broadcast(String title, String body, List<String> uids) { bag.add(adminRepo.broadcast(adminUid(),title,body,uids).subscribeOn(Schedulers.io()).subscribe()); }

    private String adminUid() { return auth.getCurrentUser()!=null ? auth.getCurrentUser().getUid() : ""; }
    @Override protected void onCleared() { bag.clear(); super.onCleared(); }
}
