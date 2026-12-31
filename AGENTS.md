# DeatewGram: guide for AI assistants

Read this first and open only the files your task needs. State described: patches up to **v63** (2026-12-31).

## Project
- Android Telegram client based on exteraGram (GPL-3). Repo `Anchellet/deatewgram`, work branch `beta`.
- Owner writes in Russian: answer in Russian. Owner works from a phone and uploads files through GitHub.
- README.md is exteraGram's, not a description of DeatewGram.

## IMPORTANT: how changes work (patches)
- **The source files in `beta` do NOT contain the recent changes.** Changes live in `deatewgram_vNN_beta.patch` files in the repo root and are applied only at build time.
- Before reading or editing code, apply them in a scratch copy, in version order (`ls deatewgram_v*_beta.patch | sort -V`). Use the "Apply DeatewGram patches" step of `.github/workflows/build.yml`. Warnings for old v12-v22 are normal.
- Deliver a change as ONE new file `deatewgram_v<next>_beta.patch` on top of all previous ones. Do not edit source files or old patches in the repo.
- Make the diff so that **new files are included**: apply all patches, `git add -A`, `base=$(git write-tree)`, edit, `git add -A`, `git diff $base $(git write-tree) -- . ':(exclude)*.patch' > patch`.
- Then check on a clean tree that all patches apply. Only the newest patch failing stops the build; an older one that fails is silently skipped with a warning, so when uploading two new patches upload them in order and check the log.
- Every upload to `beta` starts a build (add `[skip ci]` to the commit message for text-only files). Success creates the pre-release `beta-<run number>`.
- Build: `./gradlew :TMessagesProj:assembleFullArm64Debug`, package `com.anchellet.deatewgram.beta`. If you have no Android SDK, say that compilation was not checked and ask for the build log.

## Added in v48
- New installs only (`M/utils/system/DeatewFirstRun.java`): richer defaults by device class and the guide `DeatewGuide.java`. Never apply to updates.
- Substitute phone number (local only): `M/utils/ui/DeatewPhone.java`, screen `M/preferences/DeatewPhoneActivity.java`.
- Camera grid and timer: `M/camera/DeatewCameraTools.java`. Pinned gifts fly-in: `ui/Stars/ProfileGiftsView.java`.
- Binary files in patches need `git diff --binary`.

## Added in v49 and v50
- Tools screens: `M/tools/` (shell `DeatewScreen.java`): saved copies, cleanup, theme editor, bottom bar order, year review, bug report, draft history, holiday look.
- v50: two spaces of 16 slots (`M/tools/DeatewSpaces.java`). `MAX_ACCOUNT_COUNT` is 32 in Java and in `jni/tgnet/Defines.h`; `ConnectionsManager::getInstance` has a case per slot. Account lists must filter with `DeatewSpaces.visible(a)`.

## Added in v53
- PIN lock: `M/tools/DeatewLock.java` (chats, second space). Per chat neon: `DeatewChatColor.java` sets `NeonDesign.chatColor` while the chat is shown.
- Own send icon `drawable/deatew_send_24.xml`. Keep credits to exteraGram, but user-visible app name and update links are DeatewGram.
- Loops over account slots must skip slots that are not logged in before touching per-account controllers.

## Added in v56
- Own screen icons instead of emoji: `M/tools/DeatewArt.java` (the emoji string is the key; add a case for a new one).
- Sample chat: `DeatewChatPreview.java` (strings `DeatewPreviewChat`, `DeatewPreviewHoliday`). Draggable bottom bar editor: `DeatewTabBar.java`.
- Glass banner: `DeatewViews.Hero`. Garland: `DeatewGarland.hang`.
- Settings tour: `M/utils/system/DeatewGuide.java` (coach marks over `DeatewPreferencesActivity`; targets in its `guideViews`/`guideScroll`, strings `DeatewTour*`).
- `BasePreferencesActivity.animateEntrance` must invalidate the list on every frame (section clipping).

## Added in v58
- `ConnectionsManager.initVersion()` mixes versionCode, DEATEW_BUILD and TLRPC.LAYER, so every new build repeats initConnection (versionCode alone never changes between betas).
- Cached "unsupported" messages are re-requested once per app start (`MessagesController.retriedUnsupported`).

## Added in v62
- Spaces: 2 to 8 of 16 slots each (`M/tools/DeatewSpaces.java`, replaces the two of v50). `MAX_ACCOUNT_COUNT` is 128; native `ConnectionsManager` instances and `FileLoader`s are created on first use, so never create them for empty slots.
- Local per account data is keyed by user id, not slot (`M/tools/DeatewOwner.java`, one-time migration; `GhostStore` db version 1). Slots are reused and swapped.
- Cleanup (`DeatewCleanupScreen`) holds only DeatewGram's own data; the chat preview is real `ChatMessageCell`s.

## Added in v63
- `PlayerQueueView` pads the list by half its height, so end rows reach the middle of the drum.
- Custom `onDraw` with a shared `Paint`: reset its color before drawing with a shader (the old alpha hid the `Hero` banner).
- Ghost exceptions: `GhostMode.isException(dialogId)`; per chat checks take the dialog id (`peek(id)`, `noReadReceipts(id)`...). Screen `DeatewGhostExceptionsActivity`.
- Quick settings tile `M/utils/system/DeatewGhostTile.java`. Link cleaning before send: `M/utils/DeatewLinks.java`.

- Own messages (timer and period): `M/tools/DeatewOwnMessages.java`, chat header menu. Link warnings: `M/utils/DeatewLinkCheck.java`, hooked in `Browser.openUrl`.

## Every user-visible patch
- Rewrite `DeatewWhatsNewText` (both languages) with what THIS patch changes. The window appears only when the text changes.

## Mistakes that already happened
- Strings used in code but missing from `extera.xml` ("Unresolved reference"). Add them to BOTH `values/extera.xml` and `values-ru/extera.xml`.
- A new class missing from the patch (untracked file left out of the diff).
- Re-creating a feature that already exists (reminders, full screen player). **Search first.**
- Startup crash: `ExteraConfig` and `SharedConfig` initialised each other. Compute such defaults lazily (`LazyBooleanPref`).
- Name clash with an existing class.
- Kotlin: `::lateinitField.isInitialized` in a subclass does not compile; add a property in the declaring class (`isListReady`).

## Map
Short paths: `M/` = `TMessagesProj/src/main/java/com/exteragram/messenger/`, `T/` = `TMessagesProj/src/main/java/org/telegram/`, `R/` = `TMessagesProj/src/main/res/`.

### Settings
- `M/ExteraConfig.kt`: all app settings (`var x by BooleanPref/IntegerPref/StringPref`); `M/config/PrefClasses.kt`: pref types. From Java: `ExteraConfig.getX()`.
- `M/preferences/DeatewSettingsMap.kt`: the settings tree. `Hub` = sections (chats, look, privacy, system, plugins), `Leaf` = rows; favorites, usage sorting.
- `M/preferences/DeatewPreferencesActivity.kt`: main DeatewGram screen (tiles, search, presets, export/import). `DeatewHubActivity.kt`: one section. `components/DeatewTilesView.kt`, `components/DeatewHeaderCell.java`.
- `M/preferences/BasePreferencesActivity.kt`: base of screens (`uCheck`, `uButton`, `showListDialog`). `utils/SettingsRegistry.java`: search; a new screen goes into `SEARCH_CLASSES` of the main screen.
- Screens in `M/preferences/`: `DeatewAyuActivity` (ghost mode), `DeatewStatsActivity` / `DeatewPersonStatsActivity`, `DeatewTypingLogActivity`, `DeatewTypingMaskActivity`, `DeatewLookActivity` (neon, look), `DeatewGeneralActivity` (formatting, network), `DeatewPlayerActivity`, `DeatewDataSaverActivity`, `DeatewControlCenterActivity` (splash, profiles, backup), `DeatewMenuActivity` (message menu), `DeatewPluginsSectionActivity`, `DeatewAboutActivity` (updates, badges), `DeatewAccountGroupsActivity`, `DeatewSupportActivity` (donations; icons in `TMessagesProj/src/main/assets/deatew/`), `GeneralPreferencesActivity`, `OtherPreferencesActivity`, `chats/`, `appearance/`.
- Strings: `R/values/extera.xml`, `R/values-ru/extera.xml`.

### Music and voice
- `M/player/PlayerLauncher.java` picks the player: **music -> `M/player/MusicPlayerSheet.java`** (main player), voice/round -> `T/ui/Components/AudioPlayerAlert.java`.
- `M/player/ui/`: `DeatewPlayerStyles` (full screen looks), `PlayerCoverView`, `PlayerControlsView`, `PlayerQueueView`, `PlayerSettingsSheet`, `SpeedPitchMenuItem`, `LyricsView`, seek bar and backgrounds. `M/player/lyrics/`, `motion/` (animated covers), `mini/` (mini player).
- `M/player/DeatewEqualizer`, `DeatewCapsuleView` (floating record), `DeatewNowPlayingCard` (share picture). Playback itself: `T/messenger/MediaController.java`.
- `T/ui/Components/DeatewFullPlayer.java` + `DeatewCoverView.java`: reachable only from `AudioPlayerAlert`, so NOT shown for music.

### DeatewGram features
- Ghost mode and keeping deleted/edited messages: `M/utils/GhostMode.kt`, `M/ghost/GhostStore.java`.
- Chat statistics: `M/stats/DeatewStats.java`.
- Message menu extras, hidden messages, reminders: `M/menu/DeatewMenu.java`.
- Badges: `M/badges/BadgesController.kt`, `DeatewBadges.kt` (friends list from `badges.json` in branch **main**), `DeatewBadgeIcons.java` (own icons: dev, star, heart, crown, bolt, diamond, sponsor, helper, promo).
- In-app update and "What's new" (`DeatewWhatsNewText` string): `M/updater/DeatewUpdater.java`; download sheet `DeatewUpdateSheet.java`; card on the main screen and in DeatewGram settings `DeatewUpdateBanner.java`. Build number: `BuildConfig.DEATEW_BUILD`.
- Copies of deleted and view-once media: `M/ghost/GhostStore.java` -> `Download/DeatewGram` (with `.nomedia`).
- Neon look: `M/utils/ui/NeonDesign.java` (colors), `NeonBackground`, `NeonColorPicker`; `DeatewLiveWallpaperView`, `DeatewChatStyle` (bubbles, send animation), `DeatewHolidayEffect`; `M/utils/system/GlassMotion.java`.
- Privacy and chat helpers: `M/utils/ui/PrivacyBlur`, `SendConfirm`, `PluginMenu.kt`; `M/utils/chats/ChatNotes.java`; `M/utils/media/DeatewMetadata.java` (strips metadata from sent files); `M/utils/network/DataSaver.java`.
- Account groups: `M/utils/ui/AccountGroups.kt`; account lists are drawn BOTH in `M/utils/ui/AccountsUiHelper.kt` and `T/ui/SettingsActivity.java`.
- Widget: `T/messenger/DeatewWidgetProvider.java` (+ `R/layout/deatew_widget.xml`, `R/xml/deatew_widget_info.xml`).
- Startup and crashes: `M/utils/system/CrashLog.java` (writes `deatew_crash_*.txt` to Downloads), `StartupGate.java`.

### Inherited from exteraGram (folders in `M/`)
`adblock`, `ai`, `api` (remote profiles/badges), `appicons`, `backup` (settings export), `camera`, `debug`, `drawer`, `export` (chat export), `feed`, `icons` (icon packs), `inline` (inline calculator, currencies), `messageexport` (messages to picture), `notifications`, `nowplaying`, `pdf`, `pillstack` (header pills), `profilecolor`, `proxy`, `reactions`, `regdate`, `security`, `speech`, `translator`.
- Plugins (Python): `TMessagesProj/src/full/java/com/exteragram/messenger/plugins/`; SDK in `plugins-pysdk/`. Only the `full` flavor.

### Telegram core often touched (`T/ui/`)
`ChatActivity.java` (chat), `Cells/ChatMessageCell.java` (bubble), `Cells/DialogCell.java` (chat list row), `LaunchActivity.java`, `SettingsActivity.java`, `ProfileActivity.java`. These files are huge: search, do not read them whole.

## Keep this file current
When a patch adds or moves a feature, update the map and the version at the top.
