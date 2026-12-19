# Third-Party Licenses & Notices

Vadana Extractor itself is licensed under the **MIT License** (see [LICENSE](LICENSE)).
Distributed binaries bundle or link the following third-party open-source components:

---

## 1. FFmpeg (Windows Desktop & Android via FFmpegKit)

- **Windows Desktop builds** bundle `ffmpeg.exe` and `ffprobe.exe` from the pinned release of [GyanD/codexffmpeg](https://github.com/GyanD/codexffmpeg/releases/tag/9.1) (`ffmpeg-9.1-essentials_build.zip`, GPLv3 build).
- **Android builds** use `com.arthenica:ffmpeg-kit-min-gpl:6.0-2` (LGPL/GPLv3).
- **License:** GNU General Public License v3.0 (GPLv3) — https://www.gnu.org/licenses/gpl-3.0.html
- **Corresponding Source Code:**
  - FFmpeg upstream source: https://ffmpeg.org/download.html
  - Windows build scripts & patches: https://github.com/GyanD/codexffmpeg
  - Android FFmpegKit source: https://github.com/arthenica/ffmpeg-kit
- The full `LICENSE` file from the FFmpeg distribution is also included inside every Windows installer and Portable archive alongside `ffmpeg.exe`.

## 2. Apache PDFBox (Windows Desktop)

- **Artifact:** `org.apache.pdfbox:pdfbox:3.0.3`
- **License:** Apache License 2.0 — https://www.apache.org/licenses/LICENSE-2.0

## 3. Vazirmatn Font Family (Windows Desktop & Android)

- **Project:** https://github.com/rastikerdar/vazirmatn
- **License:** SIL Open Font License 1.1 (OFL-1.1)

## 4. OkHttp, Kotlin & JetBrains Compose

- **OkHttp (`com.squareup.okhttp3:okhttp`):** Apache License 2.0
- **Kotlin / Coroutines / Compose Multiplatform:** Apache License 2.0

## 5. Upstream Inspiration

- Inspired by [phoseinq/vadana-extractor](https://github.com/phoseinq/vadana-extractor) (MIT License).
