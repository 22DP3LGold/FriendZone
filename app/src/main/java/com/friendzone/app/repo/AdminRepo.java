package com.friendzone.app.repo;
import com.friendzone.app.db.*;
import java.util.List;
import javax.inject.*;
import io.reactivex.rxjava3.core.*;
import io.reactivex.rxjava3.schedulers.Schedulers;
/** Administratora repozitorijs — lietotāju pārvaldība, spēļu statusa maiņa un apraides ziņas. */
@Singleton
public class AdminRepo {
    private final UserDao ud; private final GameDao gd; private final ProfileFrameDao pfd;
    private final AchRepo achRepo; private final NotificationDao nd; private final AdminLogDao ald;
    private final GameScoreDao gsd;
    @Inject public AdminRepo(UserDao ud,GameDao gd,ProfileFrameDao pfd,AchRepo achRepo,NotificationDao nd,AdminLogDao ald,GameScoreDao gsd){this.ud=ud;this.gd=gd;this.pfd=pfd;this.achRepo=achRepo;this.nd=nd;this.ald=ald;this.gsd=gsd;}

    public Single<String> getRole(String uid){
        return ud.getByUid(uid)
                .subscribeOn(Schedulers.io())
                .map(u -> u.role != null ? u.role.toLowerCase() : "user")
                .defaultIfEmpty("user");
    }

    public Single<Boolean> isAdmin(String uid){
        return getRole(uid).map(role -> "admin".equals(role) || "moderator".equals(role));
    }
    public Flowable<List<UserEntity>> allUsers(){return ud.getAllUsers();}
    public Flowable<List<AdminLogEntity>> logs(){return ald.observeRecent(200);}

    public Completable ban(String admin,String uid,String reason,Integer hours){Long until=hours!=null?System.currentTimeMillis()+hours*3_600_000L:null;return ud.banUser(uid,reason,until,System.currentTimeMillis()).subscribeOn(Schedulers.io()).andThen(log(admin,uid,"ban_user","Banned: "+reason));}
    public Completable unban(String admin,String uid){return ud.unbanUser(uid,System.currentTimeMillis()).subscribeOn(Schedulers.io()).andThen(log(admin,uid,"unban_user","Unbanned"));}
    public Completable promote(String admin,String uid){return ud.updateRole(uid,"moderator",System.currentTimeMillis()).subscribeOn(Schedulers.io()).andThen(log(admin,uid,"promote_moderator","Promoted"));}
    public Completable adjustPoints(String admin,String uid,int delta){return ud.addPoints(uid,delta,System.currentTimeMillis()).subscribeOn(Schedulers.io()).andThen(log(admin,uid,"adjust_points","Points "+delta));}
    public Completable setGameStatus(String admin,String key,String status){return gd.updateStatus(key,status).subscribeOn(Schedulers.io()).andThen(log(admin,null,"game_status","Game "+key+" → "+status));}
    public Single<Boolean> grantAch(String admin,String uid,String key){return achRepo.adminGrant(uid,key).subscribeOn(Schedulers.io()).doOnSuccess(ok->log(admin,uid,"grant_achievement",key).subscribeOn(Schedulers.io()).subscribe());}
    public Completable grantFrame(String admin,String uid,String frameId){UserProfileFrameEntity uf=new UserProfileFrameEntity();uf.userUid=uid;uf.frameId=frameId;uf.unlockReason="admin_grant";return pfd.unlock(uf).subscribeOn(Schedulers.io()).ignoreElement().andThen(log(admin,uid,"grant_frame",frameId));}
    public Completable broadcast(String admin,String title,String body,List<String> uids){return Completable.fromAction(()->{for(String u:uids){NotificationEntity n=new NotificationEntity();n.recipientUid=u;n.senderUid=admin;n.type="admin_message";n.title=title;n.body=body;nd.insert(n).subscribeOn(Schedulers.io()).subscribe();}}).subscribeOn(Schedulers.io()).andThen(log(admin,null,"broadcast",title));}
    public Single<Integer> userCount(){return ud.count().subscribeOn(Schedulers.io());}
    private Completable log(String admin,String target,String action,String desc){AdminLogEntity e=new AdminLogEntity();e.adminUid=admin;e.targetUid=target;e.actionType=action;e.description=desc;return ald.insert(e).subscribeOn(Schedulers.io()).ignoreElement();}
    public Single<List<GameScoreEntity>> allScores() { return gsd.getAll(); }
}
