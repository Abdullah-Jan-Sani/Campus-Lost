# CampusFind — Lost & Found Campus Board (Java + XML)

Built for **Week 13 Open Ended Lab** (`Mobile-App-Developement`).

## Requirements Checklist

| Lab Requirement | Implementation |
|---|---|
| Minimum 3 Activities / Screens | 4 Activities: `MainActivity` (Feed), `PostItemActivity`, `ItemDetailActivity`, `MyPostsActivity` |
| Navigation using Intents | Explicit Intents between screens + Implicit `ACTION_DIAL` (call) & `ACTION_SEND` (share) |
| Data Storage | `SQLiteOpenHelper` (`ItemDbHelper`) storing item posts, photos, GPS coords, and claimed status + `SharedPreferences` for Dark Mode |
| List Display using RecyclerView | `RecyclerView` + `CampusItemAdapter` with photo thumbnails, LOST/FOUND/CLAIMED badges, location tags, search box, and Material Filter Chips |
| Forms, Buttons & Dialogs | Post/Edit form with validation, `RadioGroup`, `Spinner`, `ChipGroup`, and delete/clear confirmation `AlertDialog` |
| Advanced Features | **Camera** photo capture (plus Gallery picker fallback) saved to internal storage + **GPS Location** via `LocationManager` |
| Bonus: Dark Mode (+2) | Quick toggle in the top bar backed by `values-night/colors.xml` and `AppCompatDelegate` |
| Bonus: Material UI (+2) | Material Choice Chips, outlined inputs, cards, and FAB |

## How to Open & Run in Android Studio

1. Extract `CampusFind_Java_XML.zip`.
2. Open **Android Studio** → **Open** → select the `CampusLostFound` folder.
3. Sync Gradle (Android SDK 34).
4. Run on an emulator or phone (API 24+). Allow **Camera** and **Location** permissions when prompted.
