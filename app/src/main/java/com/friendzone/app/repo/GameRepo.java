package com.friendzone.app.repo;
import com.friendzone.app.db.*;
import com.friendzone.app.models.*;
import java.util.*;
import javax.inject.*;
import io.reactivex.rxjava3.core.*;
import io.reactivex.rxjava3.schedulers.Schedulers;
/** Spēļu repozitorijs — rezultātu iesniegšana, punktu aprēķins, rāmju atbloķēšana un rezultātu tabula. */
@Singleton
public class GameRepo {
    private final GameDao gd; private final GameScoreDao sd; private final UserDao ud;
    private final FriendDao fd; private final ProfileFrameDao pfd;
    private final AchRepo achRepo; private final NotificationDao nd;
    @Inject public GameRepo(GameDao gd,GameScoreDao sd,UserDao ud,FriendDao fd,ProfileFrameDao pfd,AchRepo achRepo,NotificationDao nd){this.gd=gd;this.sd=sd;this.ud=ud;this.fd=fd;this.pfd=pfd;this.achRepo=achRepo;this.nd=nd;}

    public Flowable<List<GameEntity>> observeAll(){return gd.observeAll();}
    public Flowable<List<GameScoreEntity>> observeUserScores(String uid){return sd.observeUserScores(uid);}

    /** Globālā rezultātu tabula ar lietotāju vārdiem un rāmjiem (JOIN ar users). */
    public Flowable<List<LeaderboardEntry>> observeLeaderboardEntries(String key, String currentUid){
        return sd.observeLeaderboard(key,100).switchMap(scores->{
            if(scores.isEmpty())return Flowable.just(new ArrayList<LeaderboardEntry>());
            List<Single<LeaderboardEntry>> tasks=new ArrayList<>();
            for(int i=0;i<scores.size();i++){
                final int rank=i+1; final GameScoreEntity s=scores.get(i);
                UserEntity ph=new UserEntity();ph.firebaseUid=s.userUid;ph.displayName="Spēlētājs";ph.username=s.userUid;
                tasks.add(ud.getByUid(s.userUid).switchIfEmpty(Single.just(ph)).map(u->{
                    LeaderboardEntry e=new LeaderboardEntry();
                    e.rank=rank;e.userUid=u.firebaseUid;e.displayName=u.displayName;
                    e.username=u.username;e.photoUrl=u.photoUrl;e.activeFrameId=u.activeFrameId;
                    e.score=s.score;e.isCurrentUser=u.firebaseUid.equals(currentUid);
                    return e;
                }));
            }
            return Single.zip(tasks,objs->{
                List<LeaderboardEntry> list=new ArrayList<>();
                for(Object o:objs)list.add((LeaderboardEntry)o);
                return list;
            }).toFlowable();
        });
    }

    /** Iesniedz spēles rezultātu, aprēķina punktus, pārbauda sasniegumu un profilbildes rāmju atbloķēšanu. */
    public Single<ScoreResult> submit(String uid,String key,int score,long duration,String diff){
        return gd.getByKey(key).subscribeOn(Schedulers.io())
            .switchIfEmpty(Single.error(new Exception("Game not found")))
            .flatMap(game->{
                float mult="hard".equals(diff)?game.hardModeMultiplier:1f;
                int pts=Math.min((int)(score*mult),(int)(game.maxPointsPerSession*mult));
                return sd.getPersonalBest(uid,key).map(pb->pb.score).switchIfEmpty(Single.just(-1)).flatMap(prev->{
                    boolean isPB=score>prev;
                    GameScoreEntity e=new GameScoreEntity();e.userUid=uid;e.gameKey=key;e.score=score;e.pointsEarned=pts;e.duration=duration;e.difficulty=diff;e.isNewPersonalBest=isPB;
                    return sd.insert(e).flatMap(id->ud.addPoints(uid,pts,System.currentTimeMillis())
                        .andThen(Single.zip(
                            achRepo.check(uid,"score_threshold",key),
                            achRepo.check(uid,"game_played",key),
                            achRepo.check(uid,"total_points",null),
                            (a,b,c)->{List<String> all=new ArrayList<>();all.addAll(a);all.addAll(b);all.addAll(c);return all;}
                        ).flatMap(achs->checkHighScoreFrames(uid,key,score).map(frames->{
                            ScoreResult r=new ScoreResult();r.score=score;r.pointsEarned=pts;r.isNewPersonalBest=isPB;r.newAchievements=achs;r.newFrames=frames;return r;
                        }))));
                });
            });
    }

    private Single<List<String>> checkHighScoreFrames(String uid,String key,int score){
        String frameId; int minScore;
        switch(key){case "MEMORY_MATCH":frameId="frame_memory_king";minScore=200;break;case "WORD_SCRAMBLE":frameId="frame_word_master";minScore=150;break;case "REACTION_TAP":frameId="frame_speed_king";minScore=100;break;default:return Single.just(new ArrayList<>());}
        if(score<minScore)return Single.just(new ArrayList<>());
        UserProfileFrameEntity uf=new UserProfileFrameEntity();uf.userUid=uid;uf.frameId=frameId;uf.unlockReason="high_score";
        return pfd.unlock(uf).subscribeOn(Schedulers.io()).map(rows->{List<String> f=new ArrayList<>();if(rows>0)f.add(frameId);return f;});
    }

    public Single<List<LeaderboardEntry>> friendLeaderboard(String uid,String key){
        return fd.allFriendUids(uid).subscribeOn(Schedulers.io()).flatMap(uids->{
            List<String> all=new ArrayList<>(uids);if(!all.contains(uid))all.add(uid);
            return sd.friendLeaderboard(key,all).flatMap(scores->{
                if(scores.isEmpty())return Single.just(new ArrayList<LeaderboardEntry>());
                List<Single<LeaderboardEntry>> tasks=new ArrayList<>();
                for(int i=0;i<scores.size();i++){final int rank=i+1;final GameScoreEntity s=scores.get(i);
                    UserEntity ph=new UserEntity();ph.firebaseUid=s.userUid;ph.displayName="Player";ph.username=s.userUid;
                    tasks.add(ud.getByUid(s.userUid).switchIfEmpty(Single.just(ph)).map(u->{LeaderboardEntry e=new LeaderboardEntry();e.rank=rank;e.userUid=u.firebaseUid;e.displayName=u.displayName;e.username=u.username;e.photoUrl=u.photoUrl;e.activeFrameId=u.activeFrameId;e.score=s.score;e.isCurrentUser=u.firebaseUid.equals(uid);return e;}));}
                return Single.zip(tasks,objs->{List<LeaderboardEntry> list=new ArrayList<>();for(Object o:objs)list.add((LeaderboardEntry)o);return list;});
            });
        });
    }
}
