package com.friendzone.app.db;

/**
 * Aizpilda datubāzi ar sākotnējiem datiem pirmās instalācijas laikā.
 * Metodi seed() izsauc AppDatabase.Callback.onCreate() fonā.
 */
public class Seeder {

    // Stabili testa UID — nemainās starp reinstalācijām
    static final String[] TEST_UIDS = {
        "test_uid_arturs", "test_uid_marta",  "test_uid_janis",
        "test_uid_laura",  "test_uid_peteris", "test_uid_anna"
    };

    /** Administratora e-pasts — tiek izmantots, lai atpazītu adminu pēc pierakstīšanās. */
    public static final String ADMIN_EMAIL = "laurisgolde@gmail.com";

    /** Galvenā ieejas metode — izsauc visus sēklas apakšmetodus. */
    public static void seed(AppDatabase db) {
        seedGames(db);
        seedAchievements(db);
        seedStickerPacks(db);
        seedFrames(db);
        seedTestUsers(db);
        seedTestScores(db);
        seedTestStreaks(db);
        seedTestFrameUnlocks(db);
        seedTestAchievementUnlocks(db);
        seedTestStickerUnlocks(db);
        seedTestFriends(db);
        seedLocationSnapshots(db);
        seedNotifications(db);
    }

    /**
     * Katalogu upsert — spēles, sasniegumi, uzlīmju komplekti, rāmji.
     * Droši izsaucams atkārtoti; lietotāja dati netiek skarts.
     */
    public static void refreshCatalog(AppDatabase db) {
        seedGames(db);
        seedAchievements(db);
        seedStickerPacks(db); // seeds both packs AND all sticker items
        seedFrames(db);
    }

    // ── SASNIEGUMU ATBLOĶĒŠANA ────────────────────────────────────────────────
    private static void seedTestAchievementUnlocks(AppDatabase db) {
        // Laura ir atbloķējusi vairākus sasniegumus
        unlockAch(db, "test_uid_laura", "ach_early");
        unlockAch(db, "test_uid_laura", "ach_pts_500");
        unlockAch(db, "test_uid_laura", "ach_streak_7");
        unlockAch(db, "test_uid_laura", "ach_streak_30");
        
        // Artūrs ir atbloķējis spēļu sasniegumus
        unlockAch(db, "test_uid_arturs", "ach_memory_100");
        unlockAch(db, "test_uid_arturs", "ach_memory_200");
        unlockAch(db, "test_uid_arturs", "ach_early");
    }
    private static void unlockAch(AppDatabase db, String uid, String achKey) {
        UserAchievementEntity ua = new UserAchievementEntity();
        ua.userUid = uid; ua.achievementKey = achKey; ua.unlockedAt = System.currentTimeMillis();
        db.achievementDao().unlock(ua).blockingSubscribe();
    }

    // ── UZLĪMJU ATBLOĶĒŠANA ──────────────────────────────────────────────────
    private static void seedTestStickerUnlocks(AppDatabase db) {
        for (String uid : TEST_UIDS) {
            UserStickerPackEntity usp = new UserStickerPackEntity();
            usp.userUid = uid; usp.packId = "pack_default"; usp.unlockedAt = System.currentTimeMillis();
            db.stickerDao().unlockPack(usp).blockingSubscribe();
        }
        // Laura saņem papildus komplektus
        UserStickerPackEntity usp = new UserStickerPackEntity();
        usp.userUid = "test_uid_laura"; usp.packId = "pack_fire";
        db.stickerDao().unlockPack(usp).blockingSubscribe();
    }

    // ── ATRAŠANĀS VIETAS MOMENTUZŅĒMUMI ─────────────────────────────────────
    // Izvieto testa lietotājus ap Rīgu, lai karte izskatītos dzīva
    private static void seedLocationSnapshots(AppDatabase db) {
        double rigaLat = 56.9496, rigaLon = 24.1052;
        long now = System.currentTimeMillis();
        for (int i = 0; i < TEST_UIDS.length; i++) {
            LocationSnapshotEntity s = new LocationSnapshotEntity();
            s.userUid = TEST_UIDS[i];
            // Nejauša nobīde ~5km rādiusā
            s.latitude = rigaLat + (Math.random() - 0.5) * 0.1;
            s.longitude = rigaLon + (Math.random() - 0.5) * 0.1;
            s.accuracy = 10.0f;
            s.recordedAt = now - (long)(Math.random() * 600000); // pēdējo 10 min laikā
            db.locationDao().insert(s).blockingSubscribe();
            
            // Atjaunina lietotāja pēdējo redzēto laiku
            db.userDao().updateLocationTs(TEST_UIDS[i], s.recordedAt).blockingSubscribe();
        }
    }

    // ── PAZIŅOJUMI ──────────────────────────────────────────────────────────
    private static void seedNotifications(AppDatabase db) {
        for (String uid : TEST_UIDS) {
            notif(db, uid, "welcome", "Laipni lūgts FriendZone!", "Izpēti karti un atrodi savus draugus.");
            notif(db, uid, "achievement", "Sasniegums atbloķēts!", "Tu esi ieguvis 'Pirmizrādes spēlētājs' žetonu.");
        }
    }
    private static void notif(AppDatabase db, String uid, String type, String title, String body) {
        NotificationEntity n = new NotificationEntity();
        n.recipientUid = uid; n.type = type; n.title = title; n.body = body;
        n.isRead = false; n.createdAt = System.currentTimeMillis();
        db.notificationDao().insert(n).blockingSubscribe();
    }

    // ── SPĒLES ────────────────────────────────────────────────────────────────
    private static void seedGames(AppDatabase db) {
        game(db,"MEMORY_MATCH","Atmiņas spēle","Apvērs kārtis un savieno pārus!","ic_game_memory",200,2.0f,100,0,"available");
        game(db,"WORD_SCRAMBLE","Vārdu sajaukšana","Sakārto sajauktās burtas!","ic_game_word",150,1.5f,75,1,"available");
        game(db,"REACTION_TAP","Reakcijas spēle","Nospied mērķi pēc iespējas ātrāk!","ic_game_reaction",100,1.5f,50,2,"available");
        game(db,"TRIVIA_BLITZ","Ātrā viktorīna","Atbildi uz jautājumiem ātri!","ic_game_trivia",300,2.0f,150,3,"coming_soon");
        game(db,"SNAKE_ZONE","Čūsku zona","Klasiskā čūskas spēle!","ic_game_snake",500,1.8f,200,4,"coming_soon");
    }
    /** Palīgmetode vienas spēles ieraksta izveidei. */
    private static void game(AppDatabase db,String key,String title,String desc,String icon,int max,float mult,int ach,int order,String status){
        GameEntity g=new GameEntity();g.gameKey=key;g.title=title;g.description=desc;g.iconResName=icon;g.bannerResName="banner_"+icon.replace("ic_","");g.maxPointsPerSession=max;g.hardModeMultiplier=mult;g.achievementUnlockScore=ach;g.sortOrder=order;g.status=status;
        db.gameDao().upsert(g).blockingSubscribe();
        db.gameDao().updateMeta(key,title,desc,status).blockingSubscribe();
    }

    // ── SASNIEGUMI ────────────────────────────────────────────────────────────
    private static void seedAchievements(AppDatabase db) {
        // Spēļu sasniegumi
        ach(db,"MEMORY_SCORE_100","Asa atmiņa","Iegūsti 100+ punktus Atmiņas spēlē","ach_memory_100","game","score_threshold",100,"MEMORY_MATCH","sticker_pack","pack_brain",0,0,false);
        ach(db,"MEMORY_SCORE_200","Fotografiska atmiņa","Iegūsti 200+ punktus Atmiņas spēlē","ach_memory_200","game","score_threshold",200,"MEMORY_MATCH","profile_frame","frame_galaxy",0,1,false);
        ach(db,"WORD_SCORE_75","Vārdmeistars","Iegūsti 75+ punktus Vārdu sajaukšanā","ach_word_75","game","score_threshold",75,"WORD_SCRAMBLE","sticker_pack","pack_letters",0,2,false);
        ach(db,"REACTION_SCORE_50","Zibens refleksi","Iegūsti 50+ punktus Reakcijas spēlē","ach_reaction_50","game","score_threshold",50,"REACTION_TAP","sticker_pack","pack_lightning",0,3,false);
        ach(db,"GAMES_PLAYED_10","Spēļu entuziasts","Nospēlē jebkuru spēli 10 reizes","ach_games_10","game","game_played",10,null,"badge",null,0,4,false);
        ach(db,"GAMES_PLAYED_50","Arādes čempions","Nospēlē jebkuru spēli 50 reizes","ach_games_50","game","game_played",50,null,"profile_frame","frame_arcade",0,5,false);
        // Sociālie sasniegumi
        ach(db,"FRIENDS_1","Draugu meklētājs","Pievieno savu pirmo draugu","ach_friends_1","social","friend_count",1,null,"sticker_pack","pack_friends",0,10,false);
        ach(db,"FRIENDS_10","Sociālais tauriņš","Iegūsti 10 draugus","ach_friends_10","social","friend_count",10,null,"profile_frame","frame_social",0,11,false);
        ach(db,"STICKERS_SENT_10","Uzlīmju sūtītājs","Nosūti 10 uzlīmes","ach_sticker_10","social","sticker_sent",10,null,"sticker_pack","pack_premium_1",0,12,false);
        ach(db,"STICKERS_SENT_50","Uzlīmju fanātiķis","Nosūti 50 uzlīmes","ach_sticker_50","social","sticker_sent",50,null,"profile_frame","frame_sticker",0,13,false);
        // Profila sasniegumi
        ach(db,"POINTS_500","Punktu vācējs","Nopelni kopā 500 punktus","ach_pts_500","profile","total_points",500,null,"points_bonus",null,50,20,false);
        ach(db,"POINTS_2000","Punktu meistars","Nopelni kopā 2000 punktus","ach_pts_2000","profile","total_points",2000,null,"profile_frame","frame_gold",0,21,false);
        ach(db,"STREAK_7","Nedēļas sērija","Pieslēdzies 7 dienas pēc kārtas","ach_streak_7","profile","login_streak",7,null,"sticker_pack","pack_fire",0,30,false);
        ach(db,"STREAK_30","Uzticīgs spēlētājs","Pieslēdzies 30 dienas pēc kārtas","ach_streak_30","profile","login_streak",30,null,"profile_frame","frame_legendary",0,31,false);
        // Atrašanās vietas sasniegumi
        ach(db,"LOCATION_SHARED_5","Uz kartes","Kopīgo atrašanās vietu ar 5 draugiem","ach_loc_5","location","location_shared",5,null,"sticker_pack","pack_map",0,40,false);
        // Slepenais sasniegumus — tikai ar manuālu piešķiršanu
        ach(db,"SECRET_EARLY_ADOPTER","Pirmizrādes spēlētājs","Viens no pirmajiem spēlētājiem!","ach_early","special","manual",0,null,"profile_frame","frame_founder",0,99,true);
    }
    private static void ach(AppDatabase db,String key,String title,String desc,String icon,String cat,String trigger,int val,String gameKey,String rewardType,String rewardId,int rewardPts,int order,boolean secret){
        AchievementEntity a=new AchievementEntity();a.achievementKey=key;a.title=title;a.description=desc;a.iconResName=icon;a.category=cat;a.triggerType=trigger;a.triggerValue=val;a.triggerGameKey=gameKey;a.rewardType=rewardType;a.rewardId=rewardId;a.rewardPoints=rewardPts;a.sortOrder=order;a.isSecret=secret;
        db.achievementDao().upsert(a).blockingSubscribe();
        db.achievementDao().updateMeta(key,title,desc).blockingSubscribe();
    }

    // ── UZLĪMJU KOMPLEKTI ─────────────────────────────────────────────────────
    private static void seedStickerPacks(AppDatabase db) {
        pack(db,"pack_default","Sākuma pakete","Tava sākuma kolekcija","default",null,0);
        pack(db,"pack_brain","Lielais prāts","Atmiņas spēles čempioni","achievement","MEMORY_SCORE_100",1);
        pack(db,"pack_letters","Vārdu nerdži","Vārdiski apdāvinātajiem","achievement","WORD_SCORE_75",2);
        pack(db,"pack_lightning","Ātruma dēmoni","Zibens refleksu spēlētāji","achievement","REACTION_SCORE_50",3);
        pack(db,"pack_friends","Draudzības pakete","Sviniet draudzību","achievement","FRIENDS_1",4);
        pack(db,"pack_fire","Deg!","Ikdienas spēlētājiem","achievement","STREAK_7",5);
        pack(db,"pack_map","Pētnieks","Atrašanās vietas piedzīvotāji","achievement","LOCATION_SHARED_5",6);
        pack(db,"pack_premium_1","Reta kolekcija I","Premium uzlīmes","achievement","STICKERS_SENT_10",7);

        // pack_default — pamata uzlīmes, pieejamas visiem
        sticker(db,"stk_d01","pack_default","Īkšķis uz augšu","sticker_thumbs_up",false,0);
        sticker(db,"stk_d02","pack_default","Ballīte","sticker_party",true,1);
        sticker(db,"stk_d03","pack_default","Smejas","sticker_laugh",false,2);
        sticker(db,"stk_d04","pack_default","Sirds","sticker_heart",true,3);
        sticker(db,"stk_d05","pack_default","Mājiena","sticker_wave",false,4);
        sticker(db,"stk_d06","pack_default","Uguns","sticker_fire",true,5);
        sticker(db,"stk_d07","pack_default","100","sticker_100",false,6);
        sticker(db,"stk_d08","pack_default","Konfeti","sticker_confetti",true,7);

        // pack_brain — Atmiņas spēles čempioniem
        sticker(db,"stk_b01","pack_brain","Smadzenes","sticker_brain",false,0);
        sticker(db,"stk_b02","pack_brain","Spuldze","sticker_bulb",true,1);
        sticker(db,"stk_b03","pack_brain","Grāmata","sticker_book",false,2);
        sticker(db,"stk_b04","pack_brain","Zvaigzne","sticker_star",true,3);

        // pack_letters — Vārdu sajaukšanas spēlētājiem
        sticker(db,"stk_l01","pack_letters","A burts","sticker_letter_a",false,0);
        sticker(db,"stk_l02","pack_letters","Pildspalva","sticker_pen",false,1);
        sticker(db,"stk_l03","pack_letters","Vārdnīca","sticker_dict",false,2);
        sticker(db,"stk_l04","pack_letters","Čempions","sticker_trophy",true,3);

        // pack_lightning — Reakcijas spēlētājiem
        sticker(db,"stk_z01","pack_lightning","Zibens","sticker_lightning",true,0);
        sticker(db,"stk_z02","pack_lightning","Raķete","sticker_rocket",true,1);
        sticker(db,"stk_z03","pack_lightning","Ātrums","sticker_speed",false,2);
        sticker(db,"stk_z04","pack_lightning","Bumba","sticker_bomb",true,3);

        // pack_friends — Draudzības uzlīmes
        sticker(db,"stk_f01","pack_friends","Apskāviens","sticker_hug",true,0);
        sticker(db,"stk_f02","pack_friends","Divītes","sticker_highfive",false,1);
        sticker(db,"stk_f03","pack_friends","Draugi","sticker_friends",true,2);
        sticker(db,"stk_f04","pack_friends","Ballīte x2","sticker_party2",true,3);

        // pack_fire — Sērijas spēlētājiem
        sticker(db,"stk_fi01","pack_fire","Liesmojošs","sticker_flame",true,0);
        sticker(db,"stk_fi02","pack_fire","Karstums","sticker_hot",false,1);
        sticker(db,"stk_fi03","pack_fire","Vulkāns","sticker_volcano",true,2);
        sticker(db,"stk_fi04","pack_fire","Lāpa","sticker_torch",false,3);

        // pack_map — Atrašanās vietas uzlīmes
        sticker(db,"stk_m01","pack_map","Karte","sticker_map",false,0);
        sticker(db,"stk_m02","pack_map","Kompass","sticker_compass",false,1);
        sticker(db,"stk_m03","pack_map","Vieta","sticker_pin",true,2);
        sticker(db,"stk_m04","pack_map","Piedzīvojums","sticker_adventure",true,3);

        // pack_premium_1 — Reta kolekcija
        sticker(db,"stk_p01","pack_premium_1","Dimants","sticker_diamond",true,0);
        sticker(db,"stk_p02","pack_premium_1","Kronis","sticker_crown",true,1);
        sticker(db,"stk_p03","pack_premium_1","Maģija","sticker_magic",true,2);
        sticker(db,"stk_p04","pack_premium_1","VIP","sticker_vip",false,3);
    }
    private static void sticker(AppDatabase db,String id,String pack,String name,String res,boolean anim,int order){
        StickerEntity s=new StickerEntity();s.stickerId=id;s.packId=pack;s.name=name;s.resName=res;s.isAnimated=anim;s.sortOrder=order;
        db.stickerDao().upsertSticker(s).blockingSubscribe();
    }
    private static void pack(AppDatabase db,String id,String title,String desc,String type,String req,int order){
        StickerPackEntity p=new StickerPackEntity();p.packId=id;p.title=title;p.description=desc;p.coverResName="cover_"+id;p.unlockType=type;p.requiredAchievementKey=req;p.sortOrder=order;
        db.stickerDao().upsertPack(p).blockingSubscribe();
        db.stickerDao().updatePackMeta(id,title,desc).blockingSubscribe();
    }

    // ── PROFILA RĀMJI ─────────────────────────────────────────────────────────
    // Rāmji šķiroti pēc retuma: parasts → rets → episks → leģendārs
    private static void seedFrames(AppDatabase db) {
        frame(db,"frame_default","Klasiskais","Noklusējuma rāmis","frame_default",false,"common","default",null,null,null,0);
        frame(db,"frame_social","Sociālā zvaigzne","10 draugi","frame_social",false,"rare","achievement","FRIENDS_10",null,null,1);
        frame(db,"frame_galaxy","Galaktikas smadzenes","Atmiņas spēle 200","frame_galaxy",true,"epic","achievement","MEMORY_SCORE_200",null,null,2);
        frame(db,"frame_arcade","Arkādes veterāns","50 spēles nospēlētas","frame_arcade",true,"rare","achievement","GAMES_PLAYED_50",null,null,3);
        frame(db,"frame_sticker","Uzlīmju karalis","50 uzlīmes nosūtītas","frame_sticker",false,"rare","achievement","STICKERS_SENT_50",null,null,4);
        frame(db,"frame_gold","Zelta standarts","2000 punkti","frame_gold",true,"epic","achievement","POINTS_2000",null,null,5);
        frame(db,"frame_legendary","Leģendārais","30 dienu sērija","frame_legendary",true,"legendary","achievement","STREAK_30",null,null,6);
        frame(db,"frame_founder","Dibinātājs","Agrs lietotājs","frame_founder",true,"legendary","achievement","SECRET_EARLY_ADOPTER",null,null,7);
        // Visu laiku rekordu rāmji — atbloķējas automātiski ar augstu punktu skaitu
        frame(db,"frame_memory_king","Atmiņas karalis","Visu laiku rekords Atmiņā","frame_memory_king",true,"legendary","high_score",null,"MEMORY_MATCH",200,10);
        frame(db,"frame_word_master","Vārdu meistars","Visu laiku rekords Vārdos","frame_word_master",true,"epic","high_score",null,"WORD_SCRAMBLE",150,11);
        frame(db,"frame_speed_king","Ātruma karalis","Visu laiku rekords Reakcijā","frame_speed_king",true,"epic","high_score",null,"REACTION_TAP",100,12);
    }
    private static void frame(AppDatabase db,String id,String title,String desc,String res,boolean anim,String rarity,String type,String achKey,String gameKey,Integer score,int order){
        ProfileFrameEntity f=new ProfileFrameEntity();f.frameId=id;f.title=title;f.description=desc;f.resName=res;f.isAnimated=anim;f.rarity=rarity;f.unlockType=type;f.requiredAchievementKey=achKey;f.requiredGameKey=gameKey;f.requiredScore=score;f.sortOrder=order;
        db.profileFrameDao().upsert(f).blockingSubscribe();
    }

    // ── TESTA LIETOTĀJI ───────────────────────────────────────────────────────
    // Seši Latvijas vārdos nosaukti lietotāji ar dažādiem līmeņiem un rāmjiem,
    // lai tabulas, līderu saraksti un administratora panelis izskatītos aizpildīti
    private static void seedTestUsers(AppDatabase db) {
        user(db,"test_uid_arturs","arturs_k","Artūrs Kalniņš","arturs@test.lv",2340,12,"frame_gold",false,"https://randomuser.me/api/portraits/men/32.jpg");
        user(db,"test_uid_marta","marta_z","Marta Zaļkalne","marta@test.lv",1870,9,"frame_arcade",false,"https://randomuser.me/api/portraits/women/44.jpg");
        user(db,"test_uid_janis","janis_b","Jānis Bērziņš","janis@test.lv",980,5,"frame_default",false,"https://randomuser.me/api/portraits/men/57.jpg");
        user(db,"test_uid_laura","laura_o","Laura Ozola","laura@test.lv",3150,15,"frame_legendary",false,"https://randomuser.me/api/portraits/women/23.jpg");
        user(db,"test_uid_peteris","peteris_l","Pēteris Liepa","peteris@test.lv",450,3,"frame_default",false,"https://randomuser.me/api/portraits/men/76.jpg");
        user(db,"test_uid_anna","anna_s","Anna Skuja","anna@test.lv",2780,13,"frame_galaxy",false,"https://randomuser.me/api/portraits/women/62.jpg");
    }
    /** Palīgmetode viena testa lietotāja ieraksta izveidei. */
    private static void user(AppDatabase db,String uid,String username,String displayName,String email,int pts,int level,String frameId,boolean online,String photoUrl){
        UserEntity u=new UserEntity();
        u.firebaseUid=uid;u.username=username;u.displayName=displayName;u.email=email;
        u.photoUrl=photoUrl;
        u.totalPoints=pts;u.level=level;u.activeFrameId=frameId;u.isOnline=online;
        u.locationSharingEnabled=true;
        u.lastSeenAt=System.currentTimeMillis();
        u.createdAt=System.currentTimeMillis()-86400000L*30;
        u.updatedAt=System.currentTimeMillis();
        db.userDao().upsert(u).blockingSubscribe();
    }

    // ── TESTA SPĒĻU REZULTĀTI ────────────────────────────────────────────────
    // Rezultāti parādīsies globālajā līderu sarakstā; katram lietotājam 2–3 spēles
    private static void seedTestScores(AppDatabase db) {
        long now = System.currentTimeMillis();
        // Artūrs — atmiņas spēles speciālists
        score(db,"test_uid_arturs","MEMORY_MATCH",185,92,now-86400000L*2);
        score(db,"test_uid_arturs","MEMORY_MATCH",210,105,now-86400000L);
        score(db,"test_uid_arturs","WORD_SCRAMBLE",120,60,now-86400000L*3);
        score(db,"test_uid_arturs","REACTION_TAP",88,44,now-86400000L*5);
        // Marta — līdzsvarots spēlētājs
        score(db,"test_uid_marta","MEMORY_MATCH",145,72,now-86400000L*4);
        score(db,"test_uid_marta","WORD_SCRAMBLE",160,80,now-86400000L);
        score(db,"test_uid_marta","REACTION_TAP",95,47,now-86400000L*2);
        // Jānis — iesācējs
        score(db,"test_uid_janis","MEMORY_MATCH",90,45,now-86400000L*7);
        score(db,"test_uid_janis","REACTION_TAP",55,27,now-86400000L*6);
        // Laura — kopējā labākā spēlētāja
        score(db,"test_uid_laura","MEMORY_MATCH",198,99,now-86400000L);
        score(db,"test_uid_laura","WORD_SCRAMBLE",175,87,now-86400000L*2);
        score(db,"test_uid_laura","REACTION_TAP",110,55,now-86400000L*3);
        // Pēteris — reti spēlē
        score(db,"test_uid_peteris","MEMORY_MATCH",60,30,now-86400000L*10);
        score(db,"test_uid_peteris","REACTION_TAP",40,20,now-86400000L*8);
        // Anna — vārdu spēles speciāliste
        score(db,"test_uid_anna","MEMORY_MATCH",170,85,now-86400000L*2);
        score(db,"test_uid_anna","WORD_SCRAMBLE",190,95,now-86400000L);
        score(db,"test_uid_anna","REACTION_TAP",100,50,now-86400000L*4);
    }
    private static void score(AppDatabase db,String uid,String key,int s,int pts,long at){
        GameScoreEntity e=new GameScoreEntity();e.userUid=uid;e.gameKey=key;e.score=s;e.pointsEarned=pts;e.duration=30000;e.playedAt=at;
        db.gameScoreDao().insert(e).blockingSubscribe();
    }

    // ── PIESLĒGŠANĀS SĒRIJAS ─────────────────────────────────────────────────
    private static void seedTestStreaks(AppDatabase db) {
        streak(db,"test_uid_arturs",14);   // divas nedēļas
        streak(db,"test_uid_marta",8);     // nedēļa+
        streak(db,"test_uid_janis",3);     // tikko sācis
        streak(db,"test_uid_laura",31);    // mēnesis — atbloķē leģendāro rāmi
        streak(db,"test_uid_peteris",1);   // pirmā diena
        streak(db,"test_uid_anna",22);     // trīs nedēļas
    }
    private static void streak(AppDatabase db,String uid,int days){
        LoginStreakEntity s=new LoginStreakEntity();s.userUid=uid;s.currentStreak=days;s.longestStreak=days;s.lastLoginDate=System.currentTimeMillis();
        db.loginStreakDao().upsert(s).blockingSubscribe();
    }

    // ── RĀMJU ATBLOĶĒŠANA ────────────────────────────────────────────────────
    // Nodrošina, ka testa lietotājiem to aktīvie rāmji tiešām ir atbloķēti
    private static void seedTestFrameUnlocks(AppDatabase db) {
        // Visi testa lietotāji saņem noklusējuma rāmi
        for(String uid : TEST_UIDS) unlock(db, uid, "frame_default", "default");
        // Augstāka līmeņa lietotāji saņem savus aktīvos rāmjus
        unlock(db,"test_uid_arturs","frame_gold","achievement");
        unlock(db,"test_uid_marta","frame_arcade","achievement");
        unlock(db,"test_uid_laura","frame_legendary","achievement");
        unlock(db,"test_uid_anna","frame_galaxy","achievement");
    }
    private static void unlock(AppDatabase db,String uid,String frameId,String reason){
        UserProfileFrameEntity uf=new UserProfileFrameEntity();uf.userUid=uid;uf.frameId=frameId;uf.unlockReason=reason;uf.unlockedAt=System.currentTimeMillis();
        db.profileFrameDao().unlock(uf).blockingSubscribe();
    }

    // ── TESTA DRAUDZĪBAS ─────────────────────────────────────────────────────
    // Savieno visus testa lietotājus savā starpā — parādās draugu sarakstos
    // un līderu tabulās. Ar īsto lietotāju draudzību pievieno manuāli.
    private static void seedTestFriends(AppDatabase db) {
        for(int i=0;i<TEST_UIDS.length;i++){
            for(int j=i+1;j<TEST_UIDS.length;j++){
                friend(db, TEST_UIDS[i], TEST_UIDS[j]);
            }
        }
    }
    /** Izveido abpusēji apstiprinātu draudzību ar ieslēgtu atrašanās vietas dalīšanos. */
    private static void friend(AppDatabase db,String a,String b){
        FriendEntity f=new FriendEntity();f.requesterUid=a;f.addresseeUid=b;f.status="accepted";
        f.locationSharedByRequester=true;f.locationSharedByAddressee=true; // abas puses dalās
        f.createdAt=System.currentTimeMillis()-86400000L*20;f.updatedAt=System.currentTimeMillis();
        db.friendDao().upsert(f).blockingSubscribe();
    }

    // ── ADMINISTRATORA DATI ───────────────────────────────────────────────────
    // Izsauc pēc veiksmīgas admina pierakstīšanās — UID ir zināms tikai izpildes laikā.
    // Metode ir idempotenta (upsert), tā drošī izsaucama katrreiz kad admins piesakās.
    public static void seedAdminData(AppDatabase db, String adminUid) {

        // Admina lietotāja ieraksts ar augstāku līmeni un dibinātāja rāmi
        UserEntity admin = new UserEntity();
        admin.firebaseUid = adminUid;
        admin.username    = "lauris_g";
        admin.email       = ADMIN_EMAIL;
        admin.displayName = "Lauris G.";
        admin.role        = "admin";
        admin.totalPoints = 9999;
        admin.level       = 30;
        admin.activeFrameId         = "frame_founder";
        admin.locationSharingEnabled = true;
        admin.isOnline    = true;
        admin.lastSeenAt  = System.currentTimeMillis();
        admin.createdAt   = System.currentTimeMillis() - 86400000L * 90; // 3 mēneši atpakaļ
        admin.updatedAt   = System.currentTimeMillis();
        db.userDao().upsert(admin).blockingSubscribe();

        // Atjaunina testa lietotājus (ieskaitot profila attēlus) un draudzības
        seedTestUsers(db);
        for (String testUid : TEST_UIDS) {
            friend(db, adminUid, testUid);
        }

        // Atsvaidzina testa lietotāju atrašanās vietas ar pašreizējo laiku
        seedLocationSnapshots(db);

        // Atrašanās vieta — Rīgas centrs
        LocationSnapshotEntity loc = new LocationSnapshotEntity();
        loc.userUid    = adminUid;
        loc.latitude   = 56.9496;
        loc.longitude  = 24.1052;
        loc.accuracy   = 5.0f;
        loc.recordedAt = System.currentTimeMillis();
        db.locationDao().insert(loc).blockingSubscribe();
        db.userDao().updateLocationTs(adminUid, loc.recordedAt).blockingSubscribe();

        // Atbloķē visus profila rāmjus
        String[] allFrames = {
            "frame_default","frame_social","frame_galaxy","frame_arcade",
            "frame_sticker","frame_gold","frame_legendary","frame_founder",
            "frame_memory_king","frame_word_master","frame_speed_king"
        };
        for (String fid : allFrames) {
            UserProfileFrameEntity uf = new UserProfileFrameEntity();
            uf.userUid = adminUid; uf.frameId = fid;
            uf.unlockReason = "admin"; uf.unlockedAt = System.currentTimeMillis();
            db.profileFrameDao().unlock(uf).blockingSubscribe();
        }

        // Atbloķē visus uzlīmju komplektus
        String[] allPacks = {
            "pack_default","pack_brain","pack_letters","pack_lightning",
            "pack_friends","pack_fire","pack_map","pack_premium_1"
        };
        for (String pid : allPacks) {
            UserStickerPackEntity usp = new UserStickerPackEntity();
            usp.userUid = adminUid; usp.packId = pid;
            usp.unlockedAt = System.currentTimeMillis();
            db.stickerDao().unlockPack(usp).blockingSubscribe();
        }

        // Spēļu rezultāti — admins top sarakstā
        long now = System.currentTimeMillis();
        score(db, adminUid, "MEMORY_MATCH",  220, 110, now - 86400000L);
        score(db, adminUid, "MEMORY_MATCH",  198,  99, now - 86400000L * 3);
        score(db, adminUid, "WORD_SCRAMBLE", 200, 100, now - 86400000L * 2);
        score(db, adminUid, "REACTION_TAP",  130,  65, now - 86400000L * 4);

        // Pieslēgšanās sērija — 90 dienas
        LoginStreakEntity streak = new LoginStreakEntity();
        streak.userUid       = adminUid;
        streak.currentStreak = 90;
        streak.longestStreak = 90;
        streak.lastLoginDate = System.currentTimeMillis();
        db.loginStreakDao().upsert(streak).blockingSubscribe();

        // Visi sasniegumi atbloķēti
        String[] allAchs = {
            "ach_memory_100","ach_memory_200","ach_word_75","ach_reaction_50",
            "ach_games_10","ach_games_50","ach_friends_1","ach_friends_10",
            "ach_sticker_10","ach_sticker_50","ach_pts_500","ach_pts_2000",
            "ach_streak_7","ach_streak_30","ach_loc_5","ach_early"
        };
        for (String ak : allAchs) unlockAch(db, adminUid, ak);

        // Sveiciena paziņojums adminam
        notif(db, adminUid, "welcome",
            "Laipni lūgts atpakaļ, Admin!",
            "Tev ir pilna piekļuve FriendZone administrācijas panelim.");
    }
}
