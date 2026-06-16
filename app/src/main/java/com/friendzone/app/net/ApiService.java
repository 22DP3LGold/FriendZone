package com.friendzone.app.net;

import java.util.Map;
import io.reactivex.rxjava3.core.Single;
import retrofit2.http.*;

/** Neobligāts REST aizmugursistēmas klients — lielākā daļa operāciju notiek tieši caur Firebase. */
public interface ApiService {
    /** Iegūst rezultātu tabulu no aizmugursistēmas pēc spēles atslēgas. */
    @GET("leaderboard/{gameKey}")
    Single<Map<String,Object>> getLeaderboard(@Path("gameKey") String key, @Query("limit") int limit);

    /** Pārbauda rezultātu aizmugursistēmā (krāpšanas novēršana). */
    @POST("scores/validate")
    Single<Map<String,Object>> validateScore(@Body Map<String,Object> body);

    /** Nosūta push paziņojumu caur aizmugursistēmi. */
    @POST("notifications/send")
    Single<Map<String,Object>> sendPush(@Body Map<String,Object> body);
}
