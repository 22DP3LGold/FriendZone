package com.friendzone.app.di;
import android.content.Context;
import com.friendzone.app.db.*;
import com.friendzone.app.net.ApiService;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.storage.FirebaseStorage;
import javax.inject.Singleton;
import dagger.Module;import dagger.Provides;import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;
import okhttp3.OkHttpClient;import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

/** Hilt Singleton modulis — nodrošina visus DAO, Firebase pakalpojumus un tīkla klientus. */
@Module @InstallIn(SingletonComponent.class)
public class AppModule {
    // Datubāze un visi DAO
    @Provides @Singleton public AppDatabase db(@ApplicationContext Context c){return AppDatabase.get(c);}
    @Provides @Singleton public UserDao         userDao(AppDatabase db){return db.userDao();}
    @Provides @Singleton public FriendDao       friendDao(AppDatabase db){return db.friendDao();}
    @Provides @Singleton public GameDao         gameDao(AppDatabase db){return db.gameDao();}
    @Provides @Singleton public GameScoreDao    gameScoreDao(AppDatabase db){return db.gameScoreDao();}
    @Provides @Singleton public AchievementDao  achievementDao(AppDatabase db){return db.achievementDao();}
    @Provides @Singleton public StickerDao      stickerDao(AppDatabase db){return db.stickerDao();}
    @Provides @Singleton public ProfileFrameDao profileFrameDao(AppDatabase db){return db.profileFrameDao();}
    @Provides @Singleton public LocationDao     locationDao(AppDatabase db){return db.locationDao();}
    @Provides @Singleton public NotificationDao notificationDao(AppDatabase db){return db.notificationDao();}
    @Provides @Singleton public AdminLogDao     adminLogDao(AppDatabase db){return db.adminLogDao();}
    @Provides @Singleton public LoginStreakDao   loginStreakDao(AppDatabase db){return db.loginStreakDao();}
    // Firebase pakalpojumi
    @Provides @Singleton public FirebaseAuth    auth(){return FirebaseAuth.getInstance();}
    @Provides @Singleton public FirebaseFirestore firestore(){return FirebaseFirestore.getInstance();}
    @Provides @Singleton public FirebaseStorage storage(){return FirebaseStorage.getInstance();}
    @Provides @Singleton public FirebaseMessaging messaging(){return FirebaseMessaging.getInstance();}
    // Tīkla klients ar pilnu pieprasījumu/atbilžu žurnālu (atkļūdošanai)
    @Provides @Singleton public OkHttpClient okHttp(){
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        return new OkHttpClient.Builder().addInterceptor(logging).build();
    }
    // Retrofit ar RxJava3 adapteri un Gson konvertētāju
    @Provides @Singleton public Retrofit retrofit(OkHttpClient c){
        return new Retrofit.Builder().baseUrl(com.friendzone.app.BuildConfig.BASE_URL).client(c)
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(RxJava3CallAdapterFactory.create()).build();
    }
    @Provides @Singleton public ApiService api(Retrofit r){return r.create(ApiService.class);}
}
