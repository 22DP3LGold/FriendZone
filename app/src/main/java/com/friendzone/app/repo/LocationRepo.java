package com.friendzone.app.repo;
import android.annotation.SuppressLint;
import android.content.Context;
import android.location.Location;
import com.friendzone.app.db.*;
import com.friendzone.app.models.FriendLocation;
import com.google.android.gms.location.*;
import com.google.firebase.firestore.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import javax.inject.*;
import dagger.hilt.android.qualifiers.ApplicationContext;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;

/** Atrašanās vietas repozitorijs — GPS atjauninājumi, momentuzņēmumu saglabāšana un haversine attālumu aprēķins. */
@Singleton
public class LocationRepo {
    private final LocationDao ld; private final UserDao ud; private final FriendDao fd;
    private final FirebaseFirestore fs; private final FusedLocationProviderClient fused;

    @Inject public LocationRepo(@ApplicationContext Context ctx, LocationDao ld, UserDao ud,
                                FriendDao fd, FirebaseFirestore fs) {
        this.ld=ld; this.ud=ud; this.fd=fd; this.fs=fs;
        this.fused=LocationServices.getFusedLocationProviderClient(ctx);
    }

    @SuppressLint("MissingPermission")
    public Observable<Location> updates(long ms) {
        return Observable.create(em -> {
            LocationRequest req = new LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, ms)
                .setMinUpdateIntervalMillis(ms/2).build();
            LocationCallback cb = new LocationCallback() {
                @Override public void onLocationResult(LocationResult r) {
                    Location l = r.getLastLocation();
                    if (l != null && !em.isDisposed()) em.onNext(l);
                }
            };
            fused.requestLocationUpdates(req, cb, android.os.Looper.getMainLooper());
            em.setCancellable(() -> fused.removeLocationUpdates(cb));
        });
    }

    public void save(String uid, Location loc) {
        LocationSnapshotEntity s = new LocationSnapshotEntity();
        s.userUid=uid; s.latitude=loc.getLatitude(); s.longitude=loc.getLongitude();
        s.accuracy=loc.getAccuracy();
        s.altitude=loc.hasAltitude() ? loc.getAltitude() : null;
        s.speedMs=loc.hasSpeed() ? loc.getSpeed() : null;
        ld.insert(s).subscribeOn(Schedulers.io()).subscribe(id -> {
            ud.updateLocationTs(uid, s.recordedAt).subscribeOn(Schedulers.io()).subscribe();
            ud.getByUid(uid).subscribeOn(Schedulers.io()).subscribe(u -> {
                if (u.locationSharingEnabled) {
                    Map<String,Object> m = new HashMap<>();
                    m.put("latitude", s.latitude); m.put("longitude", s.longitude);
                    m.put("accuracy", s.accuracy); m.put("updatedAt", s.recordedAt);
                    fs.collection("user_locations").document(uid).set(m, SetOptions.merge());
                }
            }, e -> {});
            ld.prune(System.currentTimeMillis() - TimeUnit.HOURS.toMillis(24))
              .subscribeOn(Schedulers.io()).subscribe();
        }, Throwable::printStackTrace);
    }

    public Single<List<FriendLocation>> friendLocations(String uid) {
        long cutoff = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(24);
        return fd.locationSharingFriendUids(uid).subscribeOn(Schedulers.io()).flatMap(uids -> {
            if (uids.isEmpty()) return Single.just(new ArrayList<>());
            return ld.getRecent(uids, cutoff).flatMap(snaps -> {
                if (snaps.isEmpty()) return Single.just(new ArrayList<FriendLocation>());
                List<Single<FriendLocation>> tasks = new ArrayList<>();
                for (LocationSnapshotEntity snap : snaps) {
                    // defaultIfEmpty novērš NoSuchElementException,
                    // ja atrašanās vietas momentuzņēmuma lietotājs nav lokālajā DB
                    UserEntity ph = new UserEntity();
                    ph.firebaseUid = snap.userUid;
                    ph.displayName = "Friend";
                    ph.username    = snap.userUid;
                    tasks.add(ud.getByUid(snap.userUid).switchIfEmpty(Single.just(ph)).map(u -> {
                        FriendLocation fl = new FriendLocation();
                        fl.uid=u.firebaseUid; fl.displayName=u.displayName;
                        fl.username=u.username; fl.photoUrl=u.photoUrl;
                        fl.frameId=u.activeFrameId; fl.latitude=snap.latitude;
                        fl.longitude=snap.longitude; fl.accuracy=snap.accuracy;
                        fl.updatedAt=snap.recordedAt;
                        return fl;
                    }));
                }
                return Single.zip(tasks, objs -> {
                    List<FriendLocation> list = new ArrayList<>();
                    for (Object o : objs) list.add((FriendLocation) o);
                    return list;
                });
            });
        });
    }

    /** Haversine formula – returns total distance in km for ordered snapshots. */
    public static double haversineKm(List<LocationSnapshotEntity> pts) {
        double total = 0;
        for (int i = 1; i < pts.size(); i++) {
            double lat1 = Math.toRadians(pts.get(i-1).latitude);
            double lat2 = Math.toRadians(pts.get(i).latitude);
            double dLat = lat2 - lat1;
            double dLon = Math.toRadians(pts.get(i).longitude - pts.get(i-1).longitude);
            double a = Math.sin(dLat/2)*Math.sin(dLat/2)
                     + Math.cos(lat1)*Math.cos(lat2)*Math.sin(dLon/2)*Math.sin(dLon/2);
            total += 6371.0 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        }
        return total;
    }

    /** Get distance travelled for a uid in the given time window (km). */
    public Single<Double> distanceKm(String uid, long from, long to) {
        return ld.getRange(uid, from, to)
            .map(LocationRepo::haversineKm)
            .subscribeOn(Schedulers.io());
    }

    public void setGlobal(String uid, boolean on) {
        ud.setLocationSharing(uid, on, System.currentTimeMillis()).subscribeOn(Schedulers.io()).subscribe();
        if (!on) fs.collection("user_locations").document(uid).delete();
    }
    public void setWithFriend(String uid, String fUid, boolean on) {
        fd.getRelationship(uid, fUid).subscribeOn(Schedulers.io()).subscribe(r -> {
            boolean isReq = r.requesterUid.equals(uid);
            if (isReq) r.locationSharedByRequester = on;
            else r.locationSharedByAddressee = on;
            r.updatedAt = System.currentTimeMillis();

            fd.upsert(r).subscribeOn(Schedulers.io()).subscribe(() -> {
                String docId = r.requesterUid + "_" + r.addresseeUid;
                String field = isReq ? "locationSharedByRequester" : "locationSharedByAddressee";
                fs.collection("friendships").document(docId).update(field, on, "updatedAt", r.updatedAt);
            });
        }, e -> {});
    }
}
