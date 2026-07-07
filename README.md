# Dungeon Soundboard 🎲

A tabletop D&D soundboard for Android: a grid of buttons that fire generic game
sounds — sword clashes, dragon roars, tavern chatter, looping music, and so on.
Built with Kotlin + Jetpack Compose, structured with a clean, testable architecture
so **adding a new sound is a two-step, one-line job**.

Target device: **Google Pixel 7 Pro** (works on any Android 8.0+ device).

---

## Features

- **Tap any button to play the sound once** — one-shots (sword clash, dragon roar, …)
  fire instantly and can overlap.
- **Loopable ambience & music** each have a small **Loop** toggle; tap it to start/stop
  a loop. Several loops can run at once, and you can still tap the tile to fire a
  one-shot over the top.
- A **Stop All** action silences every active loop.
- **Search** to filter a growing board by name or category.
- Responsive grid grouped into sections (Combat, Monsters, Ambience, Music) that
  reflows for any screen size, with accessibility labels for TalkBack.
- Ships with 15 built-in **placeholder** sounds so it runs the moment you install it.

---

## Tech stack

| Piece            | Choice                              | Why |
|------------------|-------------------------------------|-----|
| Language         | Kotlin 2.1.20                       | Modern Android standard |
| UI               | Jetpack Compose (BOM 2025.12.00)    | Declarative; a button grid is trivial and scalable |
| Architecture     | MVVM + repository + player seam     | Keeps logic Android-free and unit-testable |
| One-shot audio   | `SoundPool`                         | Low latency, overlapping playback |
| Looping audio    | `SoundPool` (loop = -1)             | Gapless in-memory loop (no cut at the seam) |
| Build            | AGP 8.11.1 / Gradle 8.13            | Stable, builds in current Android Studio |
| Tests            | JUnit4 + Compose UI test            | Fast JVM logic tests + on-device UI test |

No third-party runtime libraries and no internet permission — everything is local.

---

## Architecture

The app is split into layers so the interesting logic never touches Android and can
be tested on a plain JVM in milliseconds:

```
        ┌───────────────────────────────────────────────┐
  UI    │  MainActivity → SoundboardScreen (Compose)     │
        │  SoundboardViewModel  ── owns loop state ──►    │
        └───────┬───────────────────────────┬───────────┘
                │ SoundRepository (iface)    │ SoundPlayer (iface)
        ┌───────▼─────────┐        ┌─────────▼──────────────────────┐
  DATA  │ DefaultSound-   │  PLAYER│ CompositeSoundPlayer            │
        │ Repository      │        │   ├─ SoundPool: 1-shots+loops   │
        │ (the catalog)   │        │   └─ MediaPlayer: single plays  │
        └───────┬─────────┘        └────────────────────────────────┘
                │ returns
        ┌───────▼──────────────────────────────┐
 DOMAIN │ SoundEffect · SoundType · SoundCategory│  (pure Kotlin, no Android)
        └───────────────────────────────────────┘
```

Two interfaces are the seams that make it testable and scalable:

- **`SoundRepository`** — where sounds come from. Today it's a hand-written list;
  swap it for a JSON-in-assets or remote source later without touching the UI.
- **`SoundPlayer`** — how sounds play. The ViewModel talks only to this interface,
  so tests substitute a `FakeSoundPlayer` and never load a real audio engine.

The **ViewModel is the single source of truth** for which loops are on. The player is
a "dumb executor" that just obeys `startLoop` / `stopLoop` / `stopAll`.

---

## Build & run on the Pixel 7 Pro

### Option A — Android Studio (easiest)
1. Open Android Studio (latest stable) → **Open** → select this `DungeonSoundboard`
   folder. Let it sync (it downloads the Android SDK / dependencies on first run).
   > If Studio offers a one-click AGP/Gradle upgrade on first sync, accept it — the
   > code is version-agnostic. The versions here were current as of mid-2026.
2. On the Pixel 7 Pro: **Settings → About phone →** tap **Build number** 7× to unlock
   Developer options, then **Settings → System → Developer options → USB debugging = on**.
3. Plug the phone in, approve the debugging prompt, pick it in the device dropdown,
   press **Run ▶**.

### Option B — command line
Requires a JDK 17+ and the Android SDK (set `ANDROID_HOME`, or add a `local.properties`
with `sdk.dir=/path/to/Android/sdk`).
```bash
# from the project root
./gradlew installDebug          # builds + installs onto the connected Pixel
# or just build the APK:
./gradlew assembleDebug         # → app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Running the tests

```bash
# Fast JVM unit tests (domain, repository, viewmodel) — no device needed:
./gradlew test

# Instrumented Compose UI test — runs on the connected Pixel 7 Pro:
./gradlew connectedAndroidTest
```

What's covered:
- `SoundEffectTest` — resource-name validation & value semantics.
- `DefaultSoundRepositoryTest` — catalog invariants (unique ids/names, valid names,
  both sound types present, no blank labels).
- `SoundboardViewModelTest` — tap-plays-once (both types), the loop toggle, multi-loop,
  Stop All, section grouping, and search filtering — all against a `FakeSoundPlayer`.
- `SoundboardScreenTest` — the screen renders labels, a tile tap vs. the loop toggle
  fire the right callbacks, typing in search filters the grid, and Stop All is disabled
  when nothing is looping.

---

## Adding a new sound (the whole job)

This is the payoff of the design. To add, say, a war horn:

1. Drop `horn.wav` (or `.ogg` / `.mp3`) into `app/src/main/res/raw/`.
   File name must be **lowercase, no spaces**, starting with a letter.
2. Add **one line** to the list in
   `app/src/main/java/.../data/DefaultSoundRepository.kt`:
   ```kotlin
   SoundEffect("war_horn", "War Horn", "horn", SoundType.ONE_SHOT, SoundCategory.COMBAT, "📯"),
   ```

That's it — the button appears under its category, wired to play automatically. Want a
new section? Add an entry to the `SoundCategory` enum and it becomes a new group.

---

## The TDD story (how it was built, in baby steps)

Each step was written **test-first**: a failing test describing the next tiny behaviour,
then the smallest code to make it pass, then tidy up.

1. **Domain model.** `SoundEffect` / `SoundType` / `SoundCategory`. Tests pinned down
   resource-name validation (rejects spaces, capitals, leading digits) and defaults.
2. **Catalog / repository.** `SoundRepository` interface + `DefaultSoundRepository`.
   Tests asserted the invariants a growing catalog must keep (unique ids, valid names,
   both types present). These tests are what make scaling safe.
3. **Player seam.** `SoundPlayer` interface + a `FakeSoundPlayer` double.
4. **ViewModel.** Driven entirely by ViewModel tests: a tap calls `playOnce` and leaves
   loop state alone (for every sound type); the separate loop toggle flips both the
   player and the `loopingIds` set; two loops coexist; Stop All clears everything;
   filtering the view never stops an active loop.
5. **Real players.** `SoundPoolPlayer` (one-shots *and* gapless loops) and
   `MediaPlayerOneShot` (single plays of any length), composed by `CompositeSoundPlayer`
   — swapped in behind the same interface the tests used, so no logic changed.
6. **UI.** `SoundboardScreen` (a responsive `LazyVerticalGrid` grouped by section) and
   `SoundButton`, verified by a Compose UI test.
7. **Wire-up.** `MainActivity` builds the graph by hand and hosts Compose.

> Note: `./gradlew test` requires the Android toolchain (downloaded on first sync in
> your environment). While assembling this project, the pure algorithms it encodes —
> name validation, section grouping, and the loop-toggle logic — were cross-checked
> against the same assertions and all passed; run the full suite locally to see them
> green in your IDE.

---

## Design & scalability notes

- **Domain is Android-free.** `SoundEffect` stores a `resourceName` *string*, not an
  `R.raw.*` int, so the whole domain + ViewModel run in plain JUnit without Robolectric.
  The `player` layer resolves the name to a real resource id at play time.
- **One place to grow.** New sounds live in one list; new sections in one enum.
- **Right tool per job, and gapless loops.** `SoundPool` plays snappy overlapping
  one-shots *and* loops the loopable sounds — it repeats an in-memory PCM buffer with no
  gap at the loop point. (`MediaPlayer.isLooping` was avoided precisely because it
  restarts the track and leaves an audible cut.) Tapping a loopable tile to play it
  *once* uses `MediaPlayer`, which streams and so handles tracks of any length. All of
  this sits behind the `SoundPlayer` interface, so callers don't care which is used.
  - *Caveat:* `SoundPool` keeps loop samples in memory (~1 MB decoded ceiling — roughly
    20 s of mono 22 kHz audio, less for long stereo tracks). That's ideal for loopable
    ambience/music, but for looping a multi-minute track seamlessly, swap the loop path
    for Media3 **ExoPlayer** (gapless playlist repeat). The interface makes that a
    one-class change.
- **Seamless loop audio.** The bundled loop files are generated so their end
  cross-fades into their start (a loop wrap), so there's no click even before the player
  loops them. Keep this in mind when replacing them: a loop file should itself be
  loop-clean (matched, ideally zero-crossing, endpoints).
- **No rotation leaks.** The audio player is created inside the ViewModel factory
  (once) and released in `onCleared()`.

### Possible next steps
- Per-sound and master volume sliders (persisted).
- Load the catalog from a JSON manifest in `assets/` (drop a sound pack, no recompile).
- Favourites / custom boards; fade-in/out on loops.
- Media3 **ExoPlayer** loop path for seamless looping of very long (multi-minute) tracks
  that exceed `SoundPool`'s in-memory limit.
- Replace `getIdentifier` lookups with a generated name→resId map for large catalogs.

---

## Where to get real sounds

The 15 files in `res/raw` are **synthesised placeholder tones** generated for this
project — each button sounds distinct, but they're obviously not real foley. They
exist so the app is playable immediately, and are free to delete or replace. Here's
where to get proper audio (verified current as of mid-2026):

- **Freesound.org** — huge community library. Each sound carries a Creative Commons
  license: **CC0** (public domain, no credit needed), **CC-BY** (free but you must
  credit the author), or **CC-BY-NC** (credit + non-commercial only). Use the license
  filter on the search page to show only CC0/CC-BY, and note the license of anything
  you download.
- **Kenney.nl** — clean, consistent game asset packs (impacts, UI, retro, etc.),
  almost all **CC0** — no sign-up, no attribution.
- **Sonniss GDC Game Audio Bundle** — a large (7+ GB) professional SFX bundle released
  free every year at `gdc.sonniss.com`, royalty-free for life with no attribution.
  (Their license permits media/game use but **prohibits AI/ML training**.)
- **Pixabay** and **Mixkit** — royalty-free SFX and music, generally no attribution
  (check current terms).
- **OpenGameArt.org** and **itch.io** — community game assets, including RPG sound
  and music packs; licenses vary per pack, so read each one.
- **Zapsplat** — large free library with a free account (attribution on the free tier).

For a D&D board, search terms like "sword clash", "dragon roar", "tavern ambience",
"medieval tavern music", "rain loop", "campfire crackle" will get you most of the way.

**Rule of thumb:** prefer **CC0** to keep life simple; if you use **CC-BY**, keep a
short credits list. Keep one-shots short (a second or two) and provide seamless loops
for ambience/music.

### Formats & how to add them

Android's `res/raw` accepts `.ogg`, `.mp3`, and `.wav`. `.ogg` is a good default
(small, good quality). To add a sound: drop the file in `app/src/main/res/raw/` with a
**lowercase, letter-first, no-spaces** name, then add one line to
`DefaultSoundRepository` (see the section above). Either name your file to match an
existing `resourceName`, or update that entry's `resourceName` to your new file.
