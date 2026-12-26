# Bookmark Me

An Android app for saving links from anywhere and finding them again. Share a link from any app,
or paste one in, and it's saved as a card with the page's title, description and image, grouped by
the site it came from.

Previews come from [link-preview](https://github.com/mohannedabuhassira2/link-preview), my
standalone Kotlin library for reading a link's metadata from just the page's `<head>`.

---

## ✨ Features

* **Save from anywhere:** share a link from any app's share sheet, or paste it on the add screen
  to see its preview before saving.
* **Rich previews:** the page's title, description and image, even for sites that hide them from
  ordinary clients (YouTube, Instagram, TikTok, X, Reddit, Threads, Facebook, Spotify, …).
* **Grouped by site:** a tab per site, tinted with the site's brand color, picked from its favicon.
* **Search** across everything saved.
* **Works offline:** a link saved without a connection is kept, and its preview is filled in once
  the device is back online.

---

## 🛠 Tech Stack & Architecture

### **Architecture & Engineering Practices**
* **Multi-Module Architecture:** the codebase is split by layer and by feature into `:app`,
  `:navigation`, `:core:*` and `:features:*` modules. Features never depend on each other.
* **Unidirectional Data Flow (UDF):** each screen takes only its `ViewModel`, which exposes UI state
  as a `StateFlow` and navigation events as a `Flow`.
* **Offline-first saving:** a bookmark is stored the moment it's shared; its preview can arrive
  later.

### **Libraries & Tooling**
* **UI & Design:** Jetpack Compose, Material 3, Navigation Compose with type-safe destinations
  (kotlinx.serialization), Coil (image loading).
* **Dependency Injection:** Dagger Hilt, with a DI module per core module.
* **Asynchronous Programming:** Kotlin Coroutines, Flow.
* **Database & Persistence:** Room.
* **Networking:** OkHttp, with one shared client.
* **Link Metadata:** [link-preview](https://github.com/mohannedabuhassira2/link-preview), my own head-only metadata library.
* **Background Processing:** WorkManager, retrying previews once the device is online.
* **Logging & Crash Reporting:** Timber in debug builds; Firebase Crashlytics in release, with
  warnings and errors as breadcrumbs.
* **Testing:** JUnit 4, MockK, kotlinx-coroutines-test, Robolectric, Compose UI tests and Hilt
  testing, all running on the JVM.

---

## 📦 Sub-Module Structure

```
.
├── app                  # Application, main activity, nav graph & transitions, logging setup
├── navigation           # Destinations shared between features
├── core
│   ├── model            # Plain models shared across modules, such as Site
│   ├── designsystem     # Theme, typography, color scheme & icons
│   ├── network          # Fetching page metadata through link-preview
│   ├── storage          # Room database, DAOs, entities & the bookmark repository
│   ├── data             # Saving, previewing, brand colors & background preview retries
│   ├── testing          # Unit test dependencies & helpers
│   └── ui-testing       # Robolectric & Compose UI test dependencies
└── features
    ├── bookmark         # Bookmarks screen: site tabs, card grid, search, delete & share entry point
    └── add              # Add screen: paste a link, preview it live & save it
```

```
app ──► features:bookmark ──┐
    └─► features:add ───────┼──► core:data ──► core:storage ──► core:model
                            │              └─► core:network ──► link-preview
                            ├──► core:designsystem
                            └──► navigation
```

---

## 🔗 link-preview

Previews come from [link-preview](https://github.com/mohannedabuhassira2/link-preview), a standalone
Kotlin library in its own repository. The app gets it from the local Maven repository, so clone it
next to this project and publish it before building:

```sh
../link-preview/scripts/publish-local.sh
```

---

## 🚀 Building & Testing

```sh
./gradlew installDebug          # build and install on a device or emulator
./gradlew testDebugUnitTest     # every module's unit and Compose UI tests
```

Release builds upload their R8 mapping file to Crashlytics. To build a release locally without
uploading it:

```sh
./gradlew assembleRelease -x uploadCrashlyticsMappingFileRelease
```

---

## 🔮 Future Improvements & Roadmap

* **Database migrations:** export Room schemas and add migrations before the first release.
* **Shared build logic:** move the settings every module repeats (SDK levels, Java version) into
  Gradle convention plugins.
* **Remove the test links:** the developer tool for trying previews goes once previews are settled.
* **Publish link-preview:** release the library publicly so the app no longer needs a local build.
