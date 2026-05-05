package com.friendzone.app.db;

/** Seeds the database on first install (runs on background thread). */
public class Seeder {

    public static void seed(AppDatabase db) {
        seedGames(db);
        seedAchievements(db);
        seedStickerPacks(db);
        seedFrames(db);
    }

    // ── GAMES ─────────────────────────────────────────────────────────────────
    private static void seedGames(AppDatabase db) {
        game(db,"MEMORY_MATCH","Memory Match","Flip cards and match pairs!","ic_game_memory",200,2.0f,100,0,"available");
        game(db,"WORD_SCRAMBLE","Word Scramble","Unscramble the letters!","ic_game_word",150,1.5f,75,1,"available");
        game(db,"REACTION_TAP","Reaction Tap","Tap the target instantly!","ic_game_reaction",100,1.5f,50,2,"available");
        game(db,"TRIVIA_BLITZ","Trivia Blitz","Answer questions fast!","ic_game_trivia",300,2.0f,150,3,"coming_soon");
        game(db,"SNAKE_ZONE","Snake Zone","Classic snake game!","ic_game_snake",500,1.8f,200,4,"coming_soon");
    }
    private static void game(AppDatabase db,String key,String title,String desc,String icon,int max,float mult,int ach,int order,String status){
        GameEntity g=new GameEntity();g.gameKey=key;g.title=title;g.description=desc;g.iconResName=icon;g.bannerResName="banner_"+icon.replace("ic_","");g.maxPointsPerSession=max;g.hardModeMultiplier=mult;g.achievementUnlockScore=ach;g.sortOrder=order;g.status=status;
        db.gameDao().upsert(g).blockingSubscribe();
    }

    // ── ACHIEVEMENTS ──────────────────────────────────────────────────────────
    private static void seedAchievements(AppDatabase db) {
        ach(db,"MEMORY_SCORE_100","Sharp Memory","Score 100+ in Memory Match","ach_memory_100","game","score_threshold",100,"MEMORY_MATCH","sticker_pack","pack_brain",0,0,false);
        ach(db,"MEMORY_SCORE_200","Photographic Memory","Score 200+ in Memory Match","ach_memory_200","game","score_threshold",200,"MEMORY_MATCH","profile_frame","frame_galaxy",0,1,false);
        ach(db,"WORD_SCORE_75","Wordsmith","Score 75+ in Word Scramble","ach_word_75","game","score_threshold",75,"WORD_SCRAMBLE","sticker_pack","pack_letters",0,2,false);
        ach(db,"REACTION_SCORE_50","Lightning Reflexes","Score 50+ in Reaction Tap","ach_reaction_50","game","score_threshold",50,"REACTION_TAP","sticker_pack","pack_lightning",0,3,false);
        ach(db,"GAMES_PLAYED_10","Game Enthusiast","Play any game 10 times","ach_games_10","game","game_played",10,null,"badge",null,0,4,false);
        ach(db,"GAMES_PLAYED_50","Arcade Champion","Play any game 50 times","ach_games_50","game","game_played",50,null,"profile_frame","frame_arcade",0,5,false);
        ach(db,"FRIENDS_1","Making Friends","Add your first friend","ach_friends_1","social","friend_count",1,null,"sticker_pack","pack_friends",0,10,false);
        ach(db,"FRIENDS_10","Social Butterfly","Have 10 friends","ach_friends_10","social","friend_count",10,null,"profile_frame","frame_social",0,11,false);
        ach(db,"STICKERS_SENT_10","Sticker Sender","Send 10 stickers","ach_sticker_10","social","sticker_sent",10,null,"sticker_pack","pack_premium_1",0,12,false);
        ach(db,"STICKERS_SENT_50","Sticker Fanatic","Send 50 stickers","ach_sticker_50","social","sticker_sent",50,null,"profile_frame","frame_sticker",0,13,false);
        ach(db,"POINTS_500","Point Collector","Earn 500 total points","ach_pts_500","profile","total_points",500,null,"points_bonus",null,50,20,false);
        ach(db,"POINTS_2000","High Scorer","Earn 2000 total points","ach_pts_2000","profile","total_points",2000,null,"profile_frame","frame_gold",0,21,false);
        ach(db,"STREAK_7","One Week Strong","Log in 7 days in a row","ach_streak_7","profile","login_streak",7,null,"sticker_pack","pack_fire",0,30,false);
        ach(db,"STREAK_30","Dedicated Player","Log in 30 days in a row","ach_streak_30","profile","login_streak",30,null,"profile_frame","frame_legendary",0,31,false);
        ach(db,"LOCATION_SHARED_5","On the Map","Share location with 5 friends","ach_loc_5","location","location_shared",5,null,"sticker_pack","pack_map",0,40,false);
        ach(db,"SECRET_EARLY_ADOPTER","Early Adopter","One of the first players!","ach_early","special","manual",0,null,"profile_frame","frame_founder",0,99,true);
    }
    private static void ach(AppDatabase db,String key,String title,String desc,String icon,String cat,String trigger,int val,String gameKey,String rewardType,String rewardId,int rewardPts,int order,boolean secret){
        AchievementEntity a=new AchievementEntity();a.achievementKey=key;a.title=title;a.description=desc;a.iconResName=icon;a.category=cat;a.triggerType=trigger;a.triggerValue=val;a.triggerGameKey=gameKey;a.rewardType=rewardType;a.rewardId=rewardId;a.rewardPoints=rewardPts;a.sortOrder=order;a.isSecret=secret;
        db.achievementDao().upsert(a).blockingSubscribe();
    }

    // ── STICKER PACKS ─────────────────────────────────────────────────────────
    private static void seedStickerPacks(AppDatabase db) {
        pack(db,"pack_default","Starter Pack","Your starting collection","default",null,0);
        pack(db,"pack_brain","Big Brain","Memory Match champions","achievement","MEMORY_SCORE_100",1);
        pack(db,"pack_letters","Word Nerds","For the verbally gifted","achievement","WORD_SCORE_75",2);
        pack(db,"pack_lightning","Speed Demons","Lightning-reflex players","achievement","REACTION_SCORE_50",3);
        pack(db,"pack_friends","Friendship Pack","Celebrate friendships","achievement","FRIENDS_1",4);
        pack(db,"pack_fire","On Fire","For daily players","achievement","STREAK_7",5);
        pack(db,"pack_map","Explorer","Location adventurers","achievement","LOCATION_SHARED_5",6);
        pack(db,"pack_premium_1","Rare Collection I","Premium stickers","achievement","STICKERS_SENT_10",7);

        String[] ids={"stk_d01","stk_d02","stk_d03","stk_d04","stk_d05","stk_d06","stk_d07","stk_d08"};
        String[] names={"Thumbs Up","Party","Laugh","Heart","Wave","Fire","100","Confetti"};
        String[] res={"sticker_thumbs_up","sticker_party","sticker_laugh","sticker_heart","sticker_wave","sticker_fire","sticker_100","sticker_confetti"};
        boolean[] anim={false,true,false,true,false,true,false,true};
        for(int i=0;i<ids.length;i++){StickerEntity s=new StickerEntity();s.stickerId=ids[i];s.packId="pack_default";s.name=names[i];s.resName=res[i];s.isAnimated=anim[i];s.sortOrder=i;db.stickerDao().upsertSticker(s).blockingSubscribe();}
    }
    private static void pack(AppDatabase db,String id,String title,String desc,String type,String req,int order){
        StickerPackEntity p=new StickerPackEntity();p.packId=id;p.title=title;p.description=desc;p.coverResName="cover_"+id;p.unlockType=type;p.requiredAchievementKey=req;p.sortOrder=order;
        db.stickerDao().upsertPack(p).blockingSubscribe();
    }

    // ── PROFILE FRAMES ────────────────────────────────────────────────────────
    private static void seedFrames(AppDatabase db) {
        frame(db,"frame_default","Classic","Default frame","frame_default",false,"common","default",null,null,null,0);
        frame(db,"frame_social","Social Star","10 friends","frame_social",false,"rare","achievement","FRIENDS_10",null,null,1);
        frame(db,"frame_galaxy","Galaxy Brain","Memory Match 200","frame_galaxy",true,"epic","achievement","MEMORY_SCORE_200",null,null,2);
        frame(db,"frame_arcade","Arcade Veteran","50 games played","frame_arcade",true,"rare","achievement","GAMES_PLAYED_50",null,null,3);
        frame(db,"frame_sticker","Sticker King","50 stickers sent","frame_sticker",false,"rare","achievement","STICKERS_SENT_50",null,null,4);
        frame(db,"frame_gold","Gold Standard","2000 points earned","frame_gold",true,"epic","achievement","POINTS_2000",null,null,5);
        frame(db,"frame_legendary","Legendary","30-day streak","frame_legendary",true,"legendary","achievement","STREAK_30",null,null,6);
        frame(db,"frame_founder","Founder","Early adopter","frame_founder",true,"legendary","achievement","SECRET_EARLY_ADOPTER",null,null,7);
        frame(db,"frame_memory_king","Memory King","All-time Memory record","frame_memory_king",true,"legendary","high_score",null,"MEMORY_MATCH",200,10);
        frame(db,"frame_word_master","Word Master","All-time Word record","frame_word_master",true,"epic","high_score",null,"WORD_SCRAMBLE",150,11);
        frame(db,"frame_speed_king","Speed King","All-time Reaction record","frame_speed_king",true,"epic","high_score",null,"REACTION_TAP",100,12);
    }
    private static void frame(AppDatabase db,String id,String title,String desc,String res,boolean anim,String rarity,String type,String achKey,String gameKey,Integer score,int order){
        ProfileFrameEntity f=new ProfileFrameEntity();f.frameId=id;f.title=title;f.description=desc;f.resName=res;f.isAnimated=anim;f.rarity=rarity;f.unlockType=type;f.requiredAchievementKey=achKey;f.requiredGameKey=gameKey;f.requiredScore=score;f.sortOrder=order;
        db.profileFrameDao().upsert(f).blockingSubscribe();
    }
}
