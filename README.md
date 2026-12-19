<div dir="rtl">

# استخراج‌گر وادانا (Vadana Extractor)

اپلیکیشن **کراس‌پلتفرم (ویندوز + اندروید)** برای تبدیل کلاس‌های ضبط‌شده **وادانا (دانشگاه آزاد)** و **Adobe Connect** به ویدیوی سینک‌شده `MP4`، فایل `PDF` دست‌نویس وایت‌بورد، اسلایدها و جزوه‌های خام و صوت مستقل کلاس — کاملاً روی دستگاه خودتان و بدون نیاز به سرور واسط.

[![نسخه](https://img.shields.io/badge/Version-1.8.0-0D9488?style=flat-square)](https://github.com/DevLookMarshall/vadana-extractor/releases/latest)
[![ویندوز](https://img.shields.io/badge/Windows-10%20%7C%2011%20(x64)-0078D6?style=flat-square)](https://github.com/DevLookMarshall/vadana-extractor/releases/latest)
[![اندروید](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?style=flat-square)](https://github.com/DevLookMarshall/vadana-extractor/releases/latest)
[![لایسنس](https://img.shields.io/badge/License-MIT-EA580C?style=flat-square)](LICENSE)

---

## دانلود آخرین نسخه (ویندوز و اندروید)

فایل‌های آماده اجرا مستقیم توسط **GitHub Actions** از همین سورس‌کد عمومی ساخته و همراه با فایل `SHA256SUMS.txt` در صفحه Releases منتشر می‌شوند:

**[دانلود آخرین نسخه از GitHub Releases](https://github.com/DevLookMarshall/vadana-extractor/releases/latest)**

| پلتفرم | فایل | توضیح |
|---|---|---|
| **ویندوز (نصب‌کننده)** | `VadanaExtractor-Windows-Setup.msi` | نصب استاندارد ویندوز با میانبر منوی Start (شامل JRE و FFmpeg داخلی؛ بدون نیاز به نصب هیچ پیش‌نیازی) |
| **ویندوز (پرتابل)** | `VadanaExtractor-Windows-Portable.zip` | بدون نیاز به نصب — فقط از حالت فشرده خارج کنید و `VadanaExtractor.exe` را اجرا کنید |
| **اندروید** | `VadanaExtractor.apk` | فایل نصبی امضاشده (پشتیبانی از `arm64-v8a` و `armeabi-v7a`، اندروید ۷ به بالا) |
| **اصالت فایل‌ها** | `SHA256SUMS.txt` | هش SHA-256 همه فایل‌های انتشار برای بررسی سلامت و اصالت |

---

## قابلیت‌های کلیدی

- **دانلود هوشمند (Smart Download):** با یک کلیک همه محتوای موجود در کلاس را یک‌جا استخراج می‌کند:
  - **فیلم کامل کلاس (`MP4`)** همراه با صدای کاملاً سینک‌شده و بازپخش دست‌نویس‌ها + اشتراک صفحه
  - **فایل‌های `PDF` خام و اسلایدهای اشتراک‌گذاری‌شده** با کیفیت اصلی
  - **`PDF` دست‌نویس وایت‌بورد** (ترکیب صفحات جزوه با یادداشت‌های استاد)
  - **تشخیص هوشمند صوت:** اگر کلاس فیلم داشته باشد، صدا داخل فیلم موجود است و صوت تکراری ذخیره نمی‌شود (با تیک اختیاری برای ذخیره جداگانه `M4A`). اگر کلاس فقط صوتی باشد، خودکار `M4A` خروجی می‌گیرد و در پایان گزارش دقیق وضعیت هر ۴ بخش را نمایش می‌دهد.
- **بازسازی دقیق تخته و جزوه (بدون باگ هم‌پوشانی و رد قلم):**
  - تفکیک کامل لایه دست‌نویس روی جزوه (`pdf:<ctID>`) از تخته سفید مستقل (`wb:<ctID>`)
  - بازرندر تمیز صفحات هنگام پاک کردن یا جابه‌جایی شکل‌ها (رفع کامل Drag Ghosting)
  - اسکنر خطی سریع برای تحلیل فایل‌های XML حجیم (۵۰MB+) در کسری از ثانیه
- **میکس صوتی دقیق بر پایه تایم‌لاین:** ترکیب تکه‌های `.flv` دقیقاً سر میلی‌ثانیه واقعی در یک میکسر PCM بدون جابه‌جایی صدا.
- **پشتیبانی از فایل ZIP آفلاین (نسخه ویندوز):** اگر قبلاً فایل ZIP کلاس را دانلود کرده‌اید، می‌توانید مستقیم به برنامه بدهید تا بدون اینترنت رندر و تبدیل شود.
- **لغو واقعی و ایمنی فایل‌ها:** دکمه توقف، دانلود HTTP و پردازش FFmpeg را فوراً متوقف و فایل‌های ناقص را پاک می‌کند؛ فایل‌های هم‌نام نیز بدون بازنویسی فایل قبلی ذخیره می‌شوند.
- **امنیت ارتباطات:** استفاده از اعتبارسنجی استاندارد **TLS/SSL** به‌صورت پیش‌فرض و جلوگیری از ارسال کوکی `BREEZESESSION` هنگام تغییر مسیر (Redirect) به دامنه‌های دیگر. (برای سرورهای قدیمی دانشگاهی با گواهی ناقص، گزینه اختیاری «سازگاری با گواهی SSL قدیمی دانشگاه» در دسترس است.)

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
2. لینک کلاس را از کلیپ‌بورد جای‌گذاری کنید، نام دلخواه فایل را وارد کنید و استخراج را شروع کنید.
3. فایل‌های نهایی در مسیر عمومی `Downloads/VadanaExtractor` ذخیره می‌شوند و از داخل برنامه قابل پخش و اشتراک‌گذاری هستند.

> **نکته برای اشتراک‌گذاری در تلگرام:** برای حفظ حجم کم و کیفیت اصلی، فایل `MP4` را به شکل **File (فایل)** ارسال کنید تا تلگرام دوباره آن را رندر نکند.

---

## امنیت، شفافیت و دلیل هشدار SmartScreen / Play Protect

چون این پروژه رایگان و متن‌باز است و خارج از فروشگاه‌های پولی (Microsoft Store / Google Play) و بدون گواهی تجاری پولی Code Signing منتشر می‌شود:
- در ویندوز ممکن است صفحه آبی **Windows SmartScreen** نمایش داده شود (می‌توانید با **More info → Run anyway** اجرا کنید).
- در اندروید ممکن است **Google Play Protect** پیشنهاد اسکن بدهد.

برای اطمینان کامل از امنیت و اصالت فایل‌ها:
1. **سورس‌کد ۱۰۰٪ عمومی است** و کل مراحل ساخت توسط سرورهای **GitHub Actions** انجام می‌شود (نه سیستم شخصی).
2. **بدون سرور واسط و بدون جمع‌آوری داده:** برنامه هیچ حساب کاربری نمی‌خواهد و فقط مستقیم به سرور وادانای واردشده توسط خودتان وصل می‌شود.
3. **بررسی هش SHA-256 (در ویندوز PowerShell):**

</div>

```powershell
Get-FileHash .\VadanaExtractor-Windows-Setup.msi -Algorithm SHA256
```

<div dir="rtl">

مقدار چاپ‌شده را با فایل `SHA256SUMS.txt` در همان صفحه Release مقایسه کنید.

---

## مجوزهای نسخه اندروید

| مجوز | دلیل استفاده |
|---|---|
| `INTERNET` | دانلود پکیج کلاس و فایل‌های PDF از سرور وادانا |
| `FOREGROUND_SERVICE` و `FOREGROUND_SERVICE_DATA_SYNC` | ادامه پایدار دانلود و ساخت ویدیو در پس‌زمینه |
| `POST_NOTIFICATIONS` | نمایش نوار پیشرفت زنده در نوتیفیکیشن |

تنظیم `android:allowBackup="false"` فعال است تا فایل‌های کلاس وارد بکاپ ابری نشوند و ترافیک غیرامن HTTP به‌صورت پیش‌فرض مسدود است.

---

## معماری پروژه

</div>

```mermaid
flowchart LR
    Core[":core (Pure JVM)\nConnectClient • WhiteboardParser\nTimelineCore • FileSafety • Tests"]
    Desktop[":desktop (Windows)\nCompose Desktop • PDFBox\nBundled FFmpeg 9.1"]
    Android[":app (Android)\nJetpack Compose • PdfRenderer\nFFmpegKit • Foreground Service"]
    Core --> Desktop
    Core --> Android
```

<div dir="rtl">

---

## ساخت از سورس (Build from Source)

پیش‌نیاز: **JDK 17+** و **Gradle 8.8** (و Android SDK برای ماژول `:app`).

</div>

```bash
# 1. Run core unit tests
gradle :core:test

# 2. Run Desktop app directly
gradle :desktop:run

# 3. Build Windows distributable / MSI (on Windows)
gradle :desktop:createDistributable :desktop:packageMsi

# 4. Build Android APK
gradle :app:assembleDebug
```

<div dir="rtl">

---

## لایسنس و منابع شخص ثالث

- سورس‌کد این پروژه تحت لایسنس **MIT** منتشر شده است ([LICENSE](LICENSE)) و با الهام از پروژه [phoseinq/vadana-extractor](https://github.com/phoseinq/vadana-extractor) توسعه یافته است.
- اطلاعات کامل لایسنس‌های شخص ثالث (از جمله **FFmpeg تحت GPLv3**، **Apache PDFBox** و **فونت Vazirmatn**) در فایل [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) درج شده است.

</div>
