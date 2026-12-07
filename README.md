# Modules Manager 📦

An Android app for finding, installing and updating Xposed/Lsposed modules.

- Package: `io.github.rushiranpise.modulesmanager`
- Android 8.1 (API 26) and newer
- Versions up to 2.0.0 used `com.rushi.modulesmanager` and update separately.
- ⬇️ [Latest release](https://github.com/rushiranpise/lsposed-modules-manager/releases)

## What's new in 2.3.2

- Search matches every word of the query, so `抖音 微信` finds a module that contains both words.
- Settings can hide modules from the list by ignored keywords, and can remove saved APKs after 1, 2 or 4 weeks.
- Sharing a GitHub link to Modules Manager opens the module it belongs to, and Settings reports when a newer release of the manager is out.
- Build-only release tags such as `v212` are compared with the installed version code, so an older build is no longer offered as an update.
- A delegated install is confirmed only by a package the system actually replaced, at the version that was requested.
- The index cache is written atomically, so a process death mid-write cannot leave a truncated list.
- Download notifications update at most once a second while a transfer is running.

## Features

- Browse over 2,000 module repositories from the daily [xposed-modules index](https://github.com/rushiranpise/xposed-modules).
- Search by every word in the query, sort by name, last update, stars, recently added or number of sources, and filter by updates, installed or not installed. Settings can hide modules by ignored keywords.
- See the installed version next to an available update. Each update row shows its own download percentage and can be cancelled without stopping the rest of the batch.
- Pause and resume a module download, or let it retry after a dropped connection and continue from the bytes already on disk. Settings can limit the app to 1 to 5 concurrent downloads, and can remove saved APKs after 1, 2 or 4 weeks.
- Save a release APK without installing it on Android 10+, with progress in the app and notification and a Cancel action in both places. Saved files go to Download/ModulesManager.
- Open a module to read its README, its full GitHub release history and target apps. A GitHub link shared from another app opens the module it belongs to.
- Every module page links to the rest of that developer's modules, and the card menu offers the same action.
- Card menus can copy the package name, open the repository's releases list or show the developer page.
- The module page shows the package, author, star and fork counts, release date and version pills, with an Uninstall action for installed modules.
- Module cards and detail pages show the target libxposed API level, or Legacy for older modules.
- Long card descriptions expand with **Read more**; AMOLED mode gives cards, the navigation pill and the download banner a black background and a hairline outline.
- The Releases tab lists every published release, stable and pre-release, with their APKs, and renders and translates release notes.
- Translate module descriptions, READMEs and release notes, manually or automatically.
- Install with the system installer, a PackageInstaller session, Shizuku, or root for silent installs. Installs handed to an external installer are remembered and confirmed on the next scan. Uninstall follows the same installer choice.
- On HyperOS, ColorOS and similar ROMs, grant the installed-apps permission when prompted so every module can be detected.
- When a release ships several equally suitable APKs, a chooser reads the ABI, vendor OS, Android version and libxposed API level, and remembers the choice for later releases.
- Override the source repository of a module when the index points at a fork. The picker lists the alternate repositories from the index and marks the current one.
- Cards show a small sources badge when the index lists more than one repository for the package.
- Long press an installed module to uninstall it through the selected installer.
- The Installed tab lists every installed module, including ones missing from the index. Its filters are All, Updates, Skipped and Untracked.
- On tablets, switching rail tabs from a module or developer page returns to the selected tab instead of restoring the previous detail page.
- Star modules to keep them in the Library, together with recently viewed modules and skipped or ignored updates.
- Floating refresh, sort and scroll-to-top actions, a navigation rail on tablets, the phone navigation in landscape on phones, and package events that keep the installed list current.
- Light, dark and system themes, Material You colors, AMOLED black and GitHub-style identicons.
- Diagnostics in Settings shows the build commit, device, module counts and cache sizes, with copy, share and clear actions. The same screen reports when a newer release of Modules Manager is available.

The app also declares itself as a self-scoped Xposed module. It hooks nothing; the declaration lets LSPosed Manager install and update the app. Its scope list is intentionally the app itself, so LSPosed Manager shows no other targets.

## Translation

Translation goes through Google's public translate endpoint, so no API key or account is needed. The text leaves the device, and the endpoint needs a working network connection.

- **Translate automatically** in Settings translates module descriptions when the list loads, the README when a module is opened, and release notes when the Releases tab opens.
- **Language** picks the target language, or keeps the device language.
- Requests are batched, Google hosts are tried in turn if one fails, and translations are cached per language.
- README and release-note translation rewrites only prose. Markdown, links, images, code blocks and inline code keep their exact syntax.
- Rows whose description is already in the target language hide the translate icon.

## Build

Requires JDK 21 and Android SDK 37.

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

Signed release APKs are built by the [release workflow](.github/workflows/release.yml) when a `v*` tag is pushed. One APK covers every CPU architecture.

## Data

The app reads the daily index from:

`https://raw.githubusercontent.com/rushiranpise/xposed-modules/main/data/repos.json`

Each entry provides the package, summary, target scope and latest APK release. Installed modules are checked against GitHub releases when the app starts, then at most once every six hours, so releases published after the daily snapshot still appear. The index has no README and keeps only the newest release per channel, so opening a module fetches its README from raw.githubusercontent.com and its release history from the GitHub API. Unauthenticated GitHub API rate limits can delay the history until the quota resets.

The Installed tab counts every installed module. The Installed filter on the Modules screen only counts modules that are in the index. When the GitHub API rate limit is reached, manually linked repositories and live update checks fall back to the public releases Atom feed and its expanded asset list.

## License

GPL-3.0. See [LICENSE](LICENSE).
