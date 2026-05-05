# FriendZone 🎮📍 (Java Edition)

A social Android app built in **pure Java** with RxJava 3 for async, Hilt for DI, Room for local storage, and Firebase for auth/cloud.

---

## 📁 Project Structure (Flat & Easy to Navigate)

```
app/src/main/java/com/friendzone/app/
│
├── db/             ← ALL database code in one place
│   ├── UserEntity.java, FriendEntity.java, GameEntity.java ...  (16 entities)
│   ├── UserDao.java, FriendDao.java, GameDao.java ...           (11 DAOs)
│   ├── AppDatabase.java
│   └── Seeder.java
│
├── repo/           ← Repositories (business logic + data access)
│   ├── AuthRepo.java
│   ├── GameRepo.java
│   ├── AchRepo.java
│   ├── LocationRepo.java
│   └── AdminRepo.java
│
├── vm/             ← ViewModels (one per screen)
│   ├── AuthVM.java, MainVM.java, GameVM.java, FriendVM.java
│   ├── MapVM.java, AchVM.java, ProfileVM.java, AdminVM.java
│
├── ui/             ← All non-game UI Fragments (flat — no subfolders)
│   ├── LoginFragment.java, RegisterFragment.java
│   ├── MapFragment.java, FriendsFragment.java, GamesFragment.java
│   ├── LeaderboardFragment.java, AchievementsFragment.java, ProfileFragment.java
│
├── games/          ← All game Fragments + SnakeView (flat)
│   ├── MemoryMatchFragment.java   ✅ Complete
│   ├── WordScrambleFragment.java  ✅ Complete
│   ├── ReactionTapFragment.java   ✅ Complete
│   ├── TriviaBlitzFragment.java   🚧 Needs question bank
│   ├── SnakeZoneFragment.java     🚧 Needs edge fix + power-ups
│   └── SnakeView.java             ← Custom canvas View
│
├── adapters/       ← All RecyclerView adapters in Adapters.java
├── models/         ← Simple POJOs (ScoreResult, LeaderboardEntry, etc.)
├── activities/     ← SplashActivity, AuthActivity, MainActivity, AdminActivity
├── services/       ← LocationService, PushService, BootReceiver
├── net/            ← ApiService (Retrofit interface)
├── di/             ← AppModule (Hilt)
└── util/           ← Resource<T>, Bag (RxJava disposable wrapper)
```

---

## ⚡ Why RxJava instead of Kotlin Coroutines?

This is a **pure Java** project. Kotlin coroutines are Kotlin-only. The Java equivalent used here is:

| Kotlin coroutine | Java RxJava 3 equivalent |
|---|---|
| `suspend fun` returning `T` | `Single<T>` |
| `suspend fun` returning nothing | `Completable` |
| `Flow<T>` (database observation) | `Flowable<T>` |
| `suspend fun` returning `T?` | `Maybe<T>` |
| `coroutineScope.launch { }` | `bag.add(observable.subscribe(...))` |
| `viewModelScope` cleanup | `Bag.clear()` in `onCleared()` |

---

## 🗄️ Database Tables (16 total)

| Table | Purpose |
|---|---|
| `users` | Profiles, points, level, role, ban status |
| `friends` | Relationships + per-friend location sharing flags |
| `games` | Minigame definitions and status |
| `game_scores` | Every play session |
| `achievements` | All 16 achievement definitions |
| `user_achievements` | Which user unlocked which achievement |
| `sticker_packs` | 8 sticker packs |
| `stickers` | Individual stickers |
| `user_sticker_packs` | Unlocked packs per user |
| `sent_stickers` | Sticker message log |
| `profile_frames` | 11 frames (achievement / high-score unlock) |
| `user_profile_frames` | Unlocked frames per user |
| `location_snapshots` | Location pings, pruned after 24h |
| `notifications` | In-app notification inbox |
| `admin_logs` | Full admin audit trail |
| `login_streaks` | Daily login streak tracking |

---

## 🚀 Setup

1. Unzip → open `friendzone-java/` in Android Studio (Hedgehog 2023.1.1+)
2. Replace `app/google-services.json` with your real Firebase config
3. Enable: Auth (Google + Email), Firestore, Storage, FCM in Firebase console
4. Replace `YOUR_GOOGLE_MAPS_API_KEY` in `AndroidManifest.xml`
5. Replace `YOUR_WEB_CLIENT_ID_HERE` in `res/values/strings.xml`
6. Sync Gradle → Run

### Make yourself admin
After first login, set `role: "admin"` on your Firestore user document.

---

## 🚧 What to finish

| Item | File |
|---|---|
| Trivia question bank (100+ questions) | `games/TriviaBlitzFragment.java` |
| Snake edge collision fix + power-ups | `games/SnakeZoneFragment.java` |
| Sticker picker bottom sheet | `ui/FriendsFragment.java` → `onStickerClick` |
| Edit profile screen | Create `ui/EditProfileFragment.java` |
| Firestore security rules | Firebase console before going live |
| Real drawable artwork | Replace placeholder XMLs in `res/drawable/` |

---

## 📄 License
MIT
