package com.friendzone.app.net;

import java.util.Map;
import io.reactivex.rxjava3.core.Single;
import retrofit2.http.*;

/** Optional REST backend — Firebase repos handle most operations directly. */
public interface ApiService {
    @GET("leaderboard/{gameKey}")
    Single<Map<String,Object>> getLeaderboard(@Path("gameKey") String key, @Query("limit") int limit);

    @POST("scores/validate")
    Single<Map<String,Object>> validateScore(@Body Map<String,Object> body);

    @POST("notifications/send")
    Single<Map<String,Object>> sendPush(@Body Map<String,Object> body);
}
