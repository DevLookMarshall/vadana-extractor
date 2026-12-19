# Changelog

All notable changes to **Vadana Extractor** are documented in this file.

## [1.9.2] — 2026-12-19
- **Instant Video Seeking & Zero Delayed Pen Strokes (Android & Windows):**
  - Added short 3-second H.264 keyframe intervals (`-r 2 -g 6 -keyint_min 2`) so scrubbing/seeking forward or backward in players and Telegram is instant instead of jumping 2–4 minutes.
  - Added **Trailing Flush** in whiteboard frame rendering so rapid pen strokes are never left unrendered during pauses before the next stroke.
  - Upgraded whiteboard and screen-share sampling to `2 fps` with sharper encoding (`-crf 23 -preset ultrafast` on Android for fast mobile speed; `-crf 22 -preset veryfast` on Windows for crisp desktop clarity).

## [1.9.1] — 2026-12-19
- **Windows Custom Title Bar & Clean Process Name:** Replaced the default white Windows title bar with a theme-matched custom draggable title bar (`#091214` dark / `#E6F7F4` light), set the `V` app icon on the window, and simplified the window title to `Vadana Extractor` to prevent garbled RTL titles in Task Manager.
- **Windows RAM Optimization:** Added G1GC heap-shrinking JVM flags (`-XX:+UseG1GC`, `-XX:MaxHeapFreeRatio=25`, `-XX:MinHeapFreeRatio=10`, `-Xmx768m`) and post-extraction memory reclaim so RAM returns to normal after multiple downloads.
- **Scroll Indicators & 4-Step Guide Wizard (Android & Windows):** Added a persistent themed `VerticalScrollbar` on Windows, a vertical scroll indicator + floating `"ادامه صفحه ↓"` pill on Android, and upgraded the Help dialog on both platforms to an interactive 4-step Next/Prev wizard.

## [1.9.0] — 2026-12-19
- **New Brand Icon & Header (Android & Windows):** Replaced the default launcher icon and header badge with a custom Teal + Action Orange geometric `V` monogram icon (adaptive Android icon + multi-resolution Windows `.ico`).
- **Interactive 4-Step Visual Guide (`راهنما`):** Added a high-contrast Action Orange `راهنما` pill button with a custom vector icon in the header opening a 4-step visual tutorial with compressed screenshots explaining how to locate and copy the final Adobe Connect (`vadavc*`) recording link.

## [1.8.3] — 2026-12-19
- **Much Faster Android Installation & Smaller APK:** Enabled R8 code shrinking (`isMinifyEnabled = true`) and resource shrinking (`isShrinkResources = true`) with dedicated `proguard-rules.pro` (eliminating ~10,000+ unused `material-icons-extended` DEX classes that slowed down Android `dex2oat` installation), and added a lightweight `VadanaExtractor-arm64.apk` (`arm64-v8a`) build alongside the universal `VadanaExtractor.apk`.

## [1.8.2] — 2026-12-19
- **Android Notification Fix:** Eliminated the `ACTION_UPDATE` race condition in `ExtractionService` that could leave a stuck ongoing 100% progress notification in the status bar after extraction completed or after closing the app; progress updates now synchronize directly under `notifLock` and `NotificationManager.cancel(NOTIF_ID)` clears the notification immediately upon finish, cancel, or destroy.

## [1.8.1] — 2026-12-19
### UI & UX
- **Orange-Accented Completion Dialog (Android & Windows):** Replaced the inline Smart Download summary block with a dedicated modal completion dialog featuring a custom vector/SVG celebration emblem, prominent close (`×`) button, Action Orange accents, exact saved filenames & sizes, storage folder location banner, quick Open/Share actions, and full 4-item Smart Download breakdown.

### Security & Architecture
- **HTTPS-Only & Strict TLS Only:** Completely removed all custom `X509TrustManager` / Legacy SSL bypasses; initial recording URLs and redirects strictly require `https://` with standard OkHttp TLS chain & hostname verification.
- **DNS-Level Private-IP & DNS Rebinding Protection (`IpSafety` + `SafePublicDns`):** Custom OkHttp `Dns` validates every resolved IPv4/IPv6 address (blocking loopback, RFC1918, link-local/metadata, CGNAT, multicast/reserved, IPv6 ULA, IPv4-mapped private, and mixed public+private responses) in the same single lookup used to open the socket — preventing DNS Rebinding and SSRF before any TCP packet or Session token is sent.
- **Full-origin redirect validation (`Scheme + Host + Port`):** `RedirectPolicy` blocks HTTPS → HTTP downgrade redirects and strips both `Cookie: BREEZESESSION` and `session` query parameters on any origin change (scheme, host, or port).
- **Android Service Lifecycle:** Moved `CoroutineScope` and `activeJob` from `ExtractionService.companion` to the `ExtractionService` instance (`onCreate` / `onDestroy`), with automatic `onCancel` cleanup hooks.
- **Disk Space Diagnostics:** `FileSafety.checkFreeSpaceBytes` logs a warning when `usableSpace == 0` instead of failing falsely on restricted filesystems, while still throwing when reported free space is below 250 MB.
- **Automated Tests:** Added HTTPS-only validation, `SafePublicDns` private-IP/mixed-DNS & real `ServerSocket` zero-connection tests, full-origin redirect, real cross-port cookie stripping, real HTTP download cancellation, and real OS child-process FFmpeg termination tests (`:core:test` + `:desktop:test`).
- **CI/CD Hardening:** Fixed secrets conditional check via step outputs (separating PR Debug APK from mandatory Signed Release APK on `v*` tags), restricted top-level GitHub Actions permissions to `contents: read` (`contents: write` only on `publish-release`), added `apksigner verify --verbose --print-certs`, and prevented overwriting existing tagged releases.

## [1.8.0] — 2026-12-19
- Defaulted network layer to standard TLS/SSL verification (removed unconditional trust-all) with cross-host session cookie stripping and private IPv4 rejection.
- Added real HTTP and FFmpeg process cancellation (`DesktopFfmpegRunner.cancelAll()` and `FFmpegKit.cancel()`), ZIP path-traversal/size validation, disk space check, and unique non-overwriting file names.
- Hardened Android Manifest (`allowBackup="false"`, removed `usesCleartextTraffic="true"` and unused `WAKE_LOCK`).
- Pinned Windows bundled FFmpeg to **9.1 Essentials** (`GyanD/codexffmpeg`) with SHA-256 verification and `THIRD_PARTY_NOTICES.md`.
- Switched GitHub Releases to tag-based publishing (`v*`) with auto-generated `SHA256SUMS.txt`.

## [1.7.1] — 2026-12-19
- Smart Download skips redundant standalone M4A when synced video exists (with optional separate M4A checkbox).
- Highlighted active mode cards and quality pills in Action Orange with check/radio indicators.

## [1.7.0] — 2026-12-18
- Cross-platform UI redesign with Teal Focus + Action Orange flat design and bundled **Vazirmatn** Persian typography across Android and Windows.

## [1.6.0] — 2026-12-17
- Added **Smart Download (`SMART_ALL`)** with per-item summary report for Android and Windows.

## [1.5.0] — 2026-12-17
- Extracted shared pure-JVM `:core` module and launched **Windows Compose Desktop** (`:desktop`, MSI + Portable).

## [1.4.1] — 2026-12-16
- Fixed whiteboard shape drag/move ghosting (`dirty` flag + clean page repaint) and separated `pdf:<ctID>` overlays from standalone whiteboards (`wb:<ctID>`).
