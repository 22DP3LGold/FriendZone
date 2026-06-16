package com.friendzone.app.repo;
import com.friendzone.app.db.*;
import java.util.*;
import javax.inject.*;
import io.reactivex.rxjava3.core.*;
import io.reactivex.rxjava3.schedulers.Schedulers;
/** Sasniegumu repozitorijs — pārbauda aktivizētājus, atbloķē sasniegumu un izsniedz atlīdzību. */
@Singleton
public class AchRepo {
    private final AchievementDao ad; private final UserDao ud; private final FriendDao fd;
    private final GameScoreDao gsd; private final StickerDao std; private final ProfileFrameDao pfd;
    private final LoginStreakDao lsd; private final NotificationDao nd;
    @Inject public AchRepo(AchievementDao ad,UserDao ud,FriendDao fd,GameScoreDao gsd,StickerDao std,ProfileFrameDao pfd,LoginStreakDao lsd,NotificationDao nd){this.ad=ad;this.ud=ud;this.fd=fd;this.gsd=gsd;this.std=std;this.pfd=pfd;this.lsd=lsd;this.nd=nd;}

    public Flowable<List<AchievementEntity>> observeAll(){return ad.observeAll();}
    public Flowable<List<UserAchievementEntity>> observeUserAchs(String uid){return ad.observeUserAchs(uid);}
    public Flowable<List<String>> observeUnlockedKeys(String uid){return ad.observeUnlockedKeys(uid);}

    /** Pārbauda visus sasniegumus ar doto aktivizētāju un atgriež tikko atbloķēto sasniegumu nosaukumus. */
    public Single<List<String>> check(String uid,String trigger,String gameKey){
        return ad.forTrigger(trigger,gameKey).subscribeOn(Schedulers.io()).flatMap(candidates->{
            if(candidates.isEmpty())return Single.just(new ArrayList<>());
            List<Single<String>> tasks=new ArrayList<>();
            for(AchievementEntity a:candidates)tasks.add(checkOne(uid,a));
            return Single.zip(tasks,objs->{List<String> r=new ArrayList<>();for(Object o:objs)if(o!=null&&!((String)o).isEmpty())r.add((String)o);return r;});
        });
    }

    private Single<String> checkOne(String uid,AchievementEntity a){
        return ad.getUserAch(uid,a.achievementKey).map(ua->"").switchIfEmpty(Single.just("")).flatMap(already->{
            if(!already.isEmpty())return Single.just("");
            return met(uid,a).flatMap(ok->{if(!ok)return Single.just("");return unlock(uid,a).andThen(Single.just(a.title));});
        });
    }

    private Single<Boolean> met(String uid,AchievementEntity a){
        switch(a.triggerType){
            case "score_threshold": return a.triggerGameKey==null?Single.just(false):gsd.getPersonalBest(uid,a.triggerGameKey).map(pb->pb.score>=a.triggerValue).switchIfEmpty(Single.just(false));
            case "friend_count":    return fd.friendCount(uid).map(n->n>=a.triggerValue);
            case "login_streak":    return lsd.get(uid).map(s->s.currentStreak>=a.triggerValue).switchIfEmpty(Single.just(false));
            case "total_points":    return ud.getByUid(uid).map(u->u.totalPoints>=a.triggerValue).switchIfEmpty(Single.just(false));
            case "sticker_sent":    return std.sentCount(uid).map(n->n>=a.triggerValue);
            case "game_played":     return gsd.totalPlayed(uid).map(n->n>=a.triggerValue);
            case "location_shared": return fd.locationSharingFriendUids(uid).map(l->l.size()>=a.triggerValue);
            default: return Single.just(false);
        }
    }

    private Completable unlock(String uid,AchievementEntity a){
        UserAchievementEntity ua=new UserAchievementEntity();ua.userUid=uid;ua.achievementKey=a.achievementKey;
        return ad.unlock(ua).subscribeOn(Schedulers.io()).flatMapCompletable(rows->{
            if(rows<=0)return Completable.complete();
            return reward(uid,a).andThen(Completable.fromAction(()->{
                NotificationEntity n=new NotificationEntity();n.recipientUid=uid;n.type="achievement_unlocked";n.title="Achievement Unlocked! 🏆";n.body=a.title+" — "+a.description;
                nd.insert(n).subscribeOn(Schedulers.io()).subscribe();
            }));
        });
    }

    private Completable reward(String uid,AchievementEntity a){
        switch(a.rewardType){
            case "sticker_pack":{if(a.rewardId==null)return Completable.complete();UserStickerPackEntity u=new UserStickerPackEntity();u.userUid=uid;u.packId=a.rewardId;return std.unlockPack(u).ignoreElement();}
            case "profile_frame":{if(a.rewardId==null)return Completable.complete();UserProfileFrameEntity u=new UserProfileFrameEntity();u.userUid=uid;u.frameId=a.rewardId;u.unlockReason="achievement";return pfd.unlock(u).ignoreElement();}
            case "points_bonus": return a.rewardPoints>0?ud.addPoints(uid,a.rewardPoints,System.currentTimeMillis()):Completable.complete();
            default: return Completable.complete();
        }
    }

    public Single<Boolean> adminGrant(String targetUid,String key){
        return ad.getByKey(key).subscribeOn(Schedulers.io()).switchIfEmpty(Single.error(new Exception("Not found")))
            .flatMap(a->{UserAchievementEntity ua=new UserAchievementEntity();ua.userUid=targetUid;ua.achievementKey=key;return ad.adminGrant(ua).flatMap(r->reward(targetUid,a).andThen(Single.just(true)));});
    }

    public Completable claimReward(String uid,String key){return ad.markClaimed(uid,key).subscribeOn(Schedulers.io());}
}
