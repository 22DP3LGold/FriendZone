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

@HiltViewModel
public class AdminVM extends ViewModel {
    private final AdminRepo adminRepo; private final GameRepo gameRepo;
    private final AchievementDao ad; private final ProfileFrameDao pfd;
    private final FirebaseAuth auth; 
    private final Bag bag = new Bag();

    public final MutableLiveData<Boolean> isAdmin = new MutableLiveData<>(false);
    public final MutableLiveData<List<UserEntity>> users = new MutableLiveData<>();
    public final MutableLiveData<List<GameEntity>> games = new MutableLiveData<>();
    public final MutableLiveData<List<AdminLogEntity>> logs = new MutableLiveData<>();
    public final MutableLiveData<List<String>> achKeys = new MutableLiveData<>();
    public final MutableLiveData<List<String>> frameIds = new MutableLiveData<>();
    public final MutableLiveData<String> stats = new MutableLiveData<>();
    // Chart data: [totalUsers, onlineUsers, bannedUsers, gamesPlayed]
    public final MutableLiveData<int[]> chartData = new MutableLiveData<>(new int[]{0,0,0,0});
    // trigger for CSV export (carries the CSV string)
    public final MutableLiveData<String> csvExportData = new MutableLiveData<>();

    @Inject public AdminVM(AdminRepo adminRepo, GameRepo gameRepo,
                           AchievementDao ad, ProfileFrameDao pfd,
                           FirebaseAuth auth) {
        this.adminRepo=adminRepo; this.gameRepo=gameRepo;
        this.ad=ad; this.pfd=pfd; this.auth=auth;
        checkAdmin();
    }

    private void checkAdmin() {
        String uid = adminUid();
        bag.add(adminRepo.isAdmin(uid).observeOn(AndroidSchedulers.mainThread())
            .subscribe(ok -> { isAdmin.setValue(ok); if (ok) loadAll(); }, e->{}));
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
        long cutoff = now - 5 * 60 * 1000L; // online = active in last 5 min
        int online = 0, banned = 0;
        for (UserEntity u : list) {
            if (u.isBanned) banned++;
            if (u.lastLocationUpdatedAt != null && u.lastLocationUpdatedAt > cutoff) online++;
        }
        chartData.setValue(new int[]{total, online, banned});
    }

    public void refreshUsers() { loadAll(); }

    /** Build CSV of all users and post to csvExportData observer. */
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

    /** Build CSV of game scores and post to csvExportData observer. */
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
