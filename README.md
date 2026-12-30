# OrgoNEET — NEET Organic Chemistry Android App (with Integrated Admin Panel)

A native Android (**Kotlin · Jetpack Compose · Material 3 · Room/SQLite · Media3 ExoPlayer**) learning app for **NEET Organic Chemistry**, featuring an **integrated role-based Admin Panel** for live content management.

> **Payments intentionally excluded for v1.** All chapters, lecture notes, PDFs, and reaction flashcards are open access.

## Tech Stack
- **UI**: Jetpack Compose + Material 3 (Light & Dark themes, edge-to-edge layout)
- **Local Database**: Room (SQLite) — offline-first, pre-seeded with real NEET Organic syllabus
- **Video Playback**: Media3 ExoPlayer (direct `.mp4`/`.m3u8` streaming + external link launcher + offline fallback)
- **PDF Viewing**: Native Android `PdfRenderer` for local device PDFs (`content://` URIs via SAF) + external opener for remote URLs
- **Navigation**: Navigation Compose with separate Student and Admin bottom navigation shells
- **Auth**: Local role-based authentication (`STUDENT` / `ADMIN`) using salted SHA-256 hashing

## Demo Credentials
| Role | Email | Password |
|------|-------|----------|
| **Student** | `student@orgoneet.in` | `student123` |
| **Admin** | `admin@orgoneet.in` | `admin123` |

*One-tap Student and Admin demo buttons are also provided on the sign-in screen.*

## Features

### Student Experience
- **Home Dashboard**: Course mastery progress bar, Continue Learning card, quick actions, pinned announcements banner, and High-Yield chapter cards.
- **Syllabus (9 Pre-Seeded Chapters)**: Class 11 & Class 12 chapters from IUPAC & GOC to Biomolecules, searchable and filterable by class or difficulty, with NEET weightage tags.
- **Lecture & Notes Viewer**:
  - Video player (Media3 ExoPlayer) for video lectures.
  - Native in-app PDF viewer for attached PDF sheets.
  - Structured offline study notes (`# Heading`, bullets, highlighted **Exam Traps**) and Key Takeaways callouts.
  - Completion toggle, bookmarking, and Next Lesson navigation.
- **Reactions Lab (22 Pre-Seeded Cards)**:
  - **Flashcards Mode**: Animated 3D flip cards with spaced-confidence actions (*Review Again* / *Got It!*).
  - **Cheat Sheet Mode**: Searchable, category-filterable reference cards covering Name Reactions, Reagents, Oxidation, Reduction, and Distinction Tests.
- **Progress & Bookmarks**: Course completion breakdown, flashcard mastery counts (`Mastered`, `Reviewing`, `Unseen`), chapter-wise progress bars, and saved bookmarks.
- **Announcements**: Prioritized (`EXAM ALERT`, `IMPORTANT`, `INFO`) and pinned faculty notices with unread indicators.

### Integrated Admin Panel
- **Overview Dashboard**: Live KPI counts, cohort average completion rate, quick actions, and a one-tap **Student View Preview** mode.
- **Curriculum & PDF Manager**: Full CRUD for chapters and lectures/notes, publish/draft toggles, and **local PDF attachment picker** (Storage Access Framework with persistent read URI permissions).
- **Reactions & Flashcards CMS**: Full CRUD for named reactions, reagents, equations, mechanisms, and exam traps.
- **Announcements Manager**: Create, edit, pin/unpin, prioritize, and delete faculty notices.
- **Students & Users Manager**: Track individual student completion & flashcard mastery, enable/disable accounts, reset progress, or create new Student/Admin accounts.

## Project Structure
```text
app/src/main/java/com/orgoneet/app/
├── OrgoNeetApp.kt
├── MainActivity.kt
├── data/
│   ├── auth/SessionManager.kt
│   ├── local/ (AppDatabase, Entities, Daos, SeedData)
│   └── repository/OrgoRepository.kt
├── ui/
│   ├── theme/ (Color, Type, Theme)
│   ├── components/ (CommonComponents, PdfViewer)
│   ├── auth/AuthScreen.kt
│   ├── navigation/AppNav.kt
│   ├── student/ (Home, Chapters, Detail, LecturePlayer, Reactions, ProgressBookmarks, Announcements)
│   ├── admin/ (Dashboard, Curriculum, ChapterEditor, Reactions, Announcements, Students)
│   └── profile/ProfileScreen.kt
└── util/SecurityUtils.kt
```

## Build & Run
1. Open `/home/antigravity/OrgoNEET` in Android Studio (or run via Gradle CLI).
2. Ensure Android SDK 35 is installed (configured in `local.properties`).
3. Run unit tests and assemble the debug APK:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```
   Output APK: `app/build/outputs/apk/debug/app-debug.apk`
