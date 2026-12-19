<div dir="rtl">

# استخراج‌گر وادانا (Vadana Extractor)

اپلیکیشن **کراس‌پلتفرم (ویندوز + اندروید)** برای تبدیل کلاس‌های ضبط‌شده **وادانا (دانشگاه آزاد)** و **Adobe Connect** به ویدیوی سینک‌شده `MP4`، فایل `PDF` دست‌نویس وایت‌بورد، اسلایدها و جزوه‌های خام و صوت مستقل کلاس — کاملاً روی دستگاه خودتان و بدون نیاز به سرور واسط.

[![نسخه](https://img.shields.io/badge/Release-v1.8.3-0D9488?style=flat-square)](https://github.com/DevLookMarshall/vadana-extractor/releases/latest)
[![ویندوز](https://img.shields.io/badge/Windows-10%20%7C%2011%20(x64)-0078D6?style=flat-square)](https://github.com/DevLookMarshall/vadana-extractor/releases/latest)
[![اندروید](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?style=flat-square)](https://github.com/DevLookMarshall/vadana-extractor/releases/latest)
[![لایسنس](https://img.shields.io/badge/License-MIT-EA580C?style=flat-square)](LICENSE)

---

## دانلود آخرین نسخه (ویندوز و اندروید)

فایل‌های آماده اجرا مستقیم توسط **GitHub Actions** از همین سورس‌کد عمومی ساخته و همراه با فایل `SHA256SUMS.txt` در صفحه Releases منتشر می‌شوند:

**[دانلود آخرین نسخه از GitHub Releases](https://github.com/DevLookMarshall/vadana-extractor/releases/latest)**  |  **[تاریخچه تغییرات (CHANGELOG)](CHANGELOG.md)**

| پلتفرم | فایل | توضیح |
|---|---|---|
| **ویندوز (نصب‌کننده)** | `VadanaExtractor-Windows-Setup.msi` | نصب استاندارد ویندوز با میانبر منوی Start (شامل JRE و FFmpeg 9.1 پین‌شده؛ بدون نیاز به نصب هیچ پیش‌نیازی) |
| **ویندوز (پرتابل)** | `VadanaExtractor-Windows-Portable.zip` | بدون نیاز به نصب — از حالت فشرده خارج کنید و `VadanaExtractor.exe` را اجرا کنید |
| **اندروید (پیشنهادی • سبک)** | `VadanaExtractor-arm64.apk` | نسخه سبک و سریع با بهینه‌سازی R8 برای ۹۹٪ گوشی‌های ۶۴ بیتی (`arm64-v8a`، اندروید ۷ به بالا) |
| **اندروید (یونیورسال)** | `VadanaExtractor.apk` | نسخه همه‌منظوره امضاشده (`arm64-v8a` + `armeabi-v7a` برای گوشی‌های ۳۲ بیتی قدیمی) |
| **اصالت و سلامت فایل** | `SHA256SUMS.txt` | هش SHA-256 فایل‌های Release برای بررسی تطابق دقیق فایل دانلودشده |

---

## قابلیت‌های کلیدی

- **دانلود هوشمند (Smart Download):** با یک کلیک همه محتوای موجود در کلاس را یک‌جا استخراج می‌کند:
  - **فیلم کامل کلاس (`MP4`)** همراه با صدای سینک‌شده، بازپخش دست‌نویس‌ها و اشتراک صفحه
  - **فایل‌های `PDF` خام و اسلایدهای اشتراک‌گذاری‌شده** با کیفیت اصلی
  - **`PDF` دست‌نویس وایت‌بورد** (ترکیب صفحات جزوه با یادداشت‌های استاد)
  - **تشخیص هوشمند صوت:** اگر کلاس فیلم داشته باشد، صدا داخل فیلم موجود است و فایل صوتی تکراری ذخیره نمی‌شود (با تیک اختیاری برای ذخیره جداگانه `M4A`). اگر کلاس فقط صوتی باشد، خودکار `M4A` ساخته می‌شود و در پایان گزارش دقیق هر ۴ بخش نمایش داده می‌شود.
- **بازسازی دقیق تخته و جزوه:**
  - تفکیک کامل لایه دست‌نویس روی جزوه (`pdf:<ctID>`) از تخته سفید مستقل (`wb:<ctID>`)
  - بازرندر تمیز صفحات هنگام پاک کردن یا جابه‌جایی شکل‌ها (رفع کامل Drag Ghosting)
  - اسکنر خطی سریع برای تحلیل فایل‌های XML حجیم (۵۰MB+)
- **میکس صوتی دقیق بر پایه تایم‌لاین:** ترکیب تکه‌های `.flv` دقیقاً سر میلی‌ثانیه واقعی در یک میکسر PCM بدون جابه‌جایی صدا.
- **پشتیبانی از فایل ZIP آفلاین (نسخه ویندوز):** اگر قبلاً فایل ZIP کلاس را دانلود کرده‌اید، می‌توانید مستقیم به برنامه بدهید تا بدون اینترنت تبدیل شود.
- **لغو واقعی و ایمنی فایل‌ها:** توقف هم‌زمان دانلود HTTP و پروسه واقعی FFmpeg، پاک‌سازی فایل‌های ناقص/موقت، بررسی فضای آزاد دیسک، جلوگیری از Path Traversal / ZIP Bomb و نام‌گذاری یکتا بدون بازنویسی فایل‌های قبلی.

---

## راهنمای سریع استفاده

### نسخه ویندوز
1. یکی از فایل‌های `VadanaExtractor-Windows-Setup.msi` (نصبی) یا `VadanaExtractor-Windows-Portable.zip` (پرتابل) را دانلود کنید.
2. نیاز به نصب Java یا FFmpeg نیست؛ هر دو به‌صورت داخلی در بسته قرار دارند.
3. فیلترشکن (VPN) را خاموش کنید (سرورهای وادانا فقط با IP ایران پاسخ می‌دهند).
4. لینک کلاس ضبط‌شده را جای‌گذاری کنید (یا فایل ZIP محلی انتخاب کنید)، در صورت تمایل نام دلخواه بدهید و روی **«شروع دانلود هوشمند»** بزنید.
5. خروجی‌ها به‌صورت پیش‌فرض در مسیر `Downloads\VadanaExtractor` ذخیره می‌شوند (قابل تغییر از داخل برنامه).

### نسخه اندروید
1. فایل `VadanaExtractor.apk` را نصب کنید و فیلترشکن را خاموش کنید.
2. لینک کلاس را جای‌گذاری کنید، نام دلخواه فایل را وارد کنید و استخراج را شروع کنید.
3. فایل‌های نهایی در مسیر عمومی `Downloads/VadanaExtractor` ذخیره می‌شوند.

> **نکته تلگرام:** برای حفظ حجم کم و کیفیت اصلی، فایل `MP4` را به شکل **File (فایل)** ارسال کنید تا تلگرام دوباره آن را رندر نکند.

---

## امنیت، امضای فایل‌ها و شفافیت

### ۱. امنیت شبکه و حفاظت از Session
- برنامه منحصراً از **اتصال امن HTTPS و اعتبارسنجی استاندارد TLS/SSL** استفاده می‌کند؛ هیچ مسیر Trust-All یا دور زدن اعتبارسنجی زنجیره گواهی در کد وجود ندارد و لینک‌های `http://` رمزنگاری‌نشده رد می‌شوند.
- اعتبارسنجی آدرس‌ها هم در سطح نحوی (`RecordingParser`) و هم در سطح **DNS هنگام برقراری سوکت (`SafePublicDns` / `IpSafety`)** انجام می‌شود: هر دامنه‌ای که به IP غیرعمومی/داخلی (مثل `127.0.0.0/8`، `10/8`، `172.16/12`، `192.168/16`، `169.254/16`، `100.64/10`، `::1`، `fc00::/7` یا `fe80::/10`) Resolve شود، پیش از باز شدن سوکت و ارسال Session مسدود می‌شود (ضد SSRF و DNS Rebinding).
- هنگام تغییر مسیر (Redirect)، **Origin کامل (`Scheme + Host + Port`)** بررسی می‌شود، تغییر مسیر ناامن `HTTPS → HTTP` مسدود می‌شود و در صورت تغییر Origin، کوکی `BREEZESESSION` و پارامتر `session` حذف می‌شوند.
- در کد برنامه هیچ مسیر ارسال تله‌متری یا سرور واسط وجود ندارد؛ ارتباط شبکه صرفاً با هاست HTTPS واردشده توسط کاربر برقرار می‌شود.

### ۲. وضعیت امضای فایل‌ها و دلیل هشدار SmartScreen / Play Protect
- **نسخه ویندوز (Authenticode):** فایل‌های ویندوز در حال حاضر **بدون امضای دیجیتال تجاری Authenticode** توسط GitHub Actions ساخته می‌شوند؛ به همین دلیل ویندوز ممکن است صفحه **SmartScreen** نشان دهد (`More info → Run anyway`).
- **نسخه اندروید (APK Signing):** فایل APK با کلید اختصاصی پروژه (APK Signature Scheme v2) در GitHub Actions امضا شده و در هر بیلد با `apksigner` تأیید می‌شود. اثرانگشت واقعی گواهی امضای APK منتشرشده:
  - **DN:** `CN=Vadana Extractor, OU=Mobile, O=DevLookMarshall, C=IR`
  - **SHA-256:** `1d10c7a1457cdaeee7f04d21df83593d636b7d07079c6bed80b9d52ef8bbb22b`
- **توضیح مهم درباره `SHA256SUMS.txt`:** مقایسه هش SHA-256 صرفاً **سلامت و تطابق دقیق فایل دانلودشده** با فایل منتشرشده در صفحه رسمی GitHub Release را تأیید می‌کند و به تنهایی جایگزین امضای دیجیتال ناشر (Authenticode) نیست.

</div>

```powershell
# بررسی هش فایل ویندوز در PowerShell و مقایسه با SHA256SUMS.txt:
Get-FileHash .\VadanaExtractor-Windows-Setup.msi -Algorithm SHA256

# بررسی امضای واقعی APK (نیازمند Android Build-Tools):
apksigner verify --verbose --print-certs VadanaExtractor.apk
```

<div dir="rtl">

---

## عیب‌یابی (Troubleshooting)

| مشکل | علت احتمالی و راه‌حل |
|---|---|
| خطای اتصال، Timeout یا `Unable to resolve host` | سرورهای وادانا فقط با **IP ایران** در دسترس هستند — VPN/فیلترشکن را خاموش کنید. |
| پیام «پکیج معتبر نیست / صفحه لاگین برگشته» | توکن `session` لینک منقضی شده است؛ دوباره وارد وادانا شوید و لینک تازه کلاس را کپی کنید. |
| خطای گواهی TLS/SSL سرور یا رد شدن لینک `http://` | برای حفظ امنیت Session فقط اتصال `https://` با گواهی معتبر مجاز است؛ از لینک `https://` اصلی وادانا استفاده کنید و از نبود پراکسی/فیلترشکن مطمئن شوید. |
| خطای کمبود فضای دیسک | حداقل ۲۵۰ مگابایت (و برای کلاس‌های طولانی حدود ۱ گیگابایت) فضای خالی آزاد کنید. |

---

## مجوزهای نسخه اندروید

| مجوز | دلیل استفاده |
|---|---|
| `INTERNET` | دانلود پکیج کلاس و فایل‌های PDF از سرور وادانا |
| `FOREGROUND_SERVICE` و `FOREGROUND_SERVICE_DATA_SYNC` | ادامه پایدار دانلود و ساخت ویدیو در پس‌زمینه توسط `ExtractionService` |
| `POST_NOTIFICATIONS` | نمایش نوار پیشرفت زنده در نوتیفیکیشن |

تنظیم `android:allowBackup="false"` فعال است تا فایل‌های کلاس وارد بکاپ ابری نشوند و ترافیک غیرامن HTTP به‌صورت پیش‌فرض مسدود است.

---

## معماری و ساخت از سورس (Build from Source)

</div>

```mermaid
flowchart LR
    Core[":core (Pure JVM)\nConnectClient • RedirectPolicy\nWhiteboardParser • TimelineCore • FileSafety"]
    Desktop[":desktop (Windows)\nCompose Desktop • PDFBox\nBundled FFmpeg 9.1"]
    Android[":app (Android)\nJetpack Compose • PdfRenderer\nFFmpegKit • ExtractionService"]
    Core --> Desktop
    Core --> Android
```

<div dir="rtl">

### پیش‌نیازهای Build
- **JDK:** نسخه `17` (Temurin توصیه می‌شود)
- **Gradle:** نسخه `8.8`
- **Android SDK (برای `:app`):** `compileSdk = 35`، `targetSdk = 35`، `minSdk = 24`، `build-tools 35.0.0`

</div>

```bash
# 1. Run all :core and :desktop unit tests
gradle :core:test :desktop:test

# 2. Run Desktop app directly
gradle :desktop:run

# 3. Build Windows distributable & MSI (on Windows)
gradle :desktop:createDistributable :desktop:packageMsi

# 4. Build Android Debug APK
gradle :app:assembleDebug
```

<div dir="rtl">

---

## لایسنس و منابع شخص ثالث

- سورس‌کد این پروژه تحت لایسنس **MIT** منتشر شده است ([LICENSE](LICENSE)) و با الهام از پروژه [phoseinq/vadana-extractor](https://github.com/phoseinq/vadana-extractor) توسعه یافته است.
- جزئیات کامل لایسنس‌های شخص ثالث (از جمله **FFmpeg 9.1 تحت GPLv3** همراه با لینک سورس متناظر، **Apache PDFBox** و **فونت Vazirmatn**) در [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) درج شده است.

</div>
