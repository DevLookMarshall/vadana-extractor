<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="Vadana Extractor app icon" width="88" />

# vadana-extractor-android

اپلیکیشن نیتیو اندروید برای استخراج **ویدیوی سینک‌شده (MP4)**، **وایت‌بورد (PDF)**، **اسلایدها** و **فایل صوتی (M4A)** از کلاس‌های ضبط‌شده‌ی وادانا (دانشگاه آزاد) و Adobe Connect — کاملاً روی گوشی و بدون نیاز به سرور.

[![Build APK](https://github.com/DevLookMarshall/vadana-extractor-android/actions/workflows/build-apk.yml/badge.svg)](https://github.com/DevLookMarshall/vadana-extractor-android/actions/workflows/build-apk.yml)
[![Release](https://img.shields.io/github/v/release/DevLookMarshall/vadana-extractor-android?label=release)](https://github.com/DevLookMarshall/vadana-extractor-android/releases/latest)
[![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white)](app/build.gradle.kts)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

[دانلود آخرین APK](https://github.com/DevLookMarshall/vadana-extractor-android/releases/latest) · [معماری و نحوه کار](#معماری-و-نحوه-کار) · [ساخت از سورس](#ساخت-از-سورس) · [گزارش باگ](https://github.com/DevLookMarshall/vadana-extractor-android/issues)

</div>

---

<div dir="rtl">

## معرفی

اپلیکیشن **`vadana-extractor-android`** یک پورت نیتیو اندروید (بازنویسی‌شده از صفر با Kotlin، Jetpack Compose و FFmpegKit) با الهام از پروژه‌ی متن‌باز [phoseinq/vadana-extractor](https://github.com/phoseinq/vadana-extractor) است. تمام مراحل دانلود پکیج آفلاین کلاس، رندر وایت‌بورد و جزوه، میکس صدا و ساخت ویدیوی نهایی مستقیماً روی گوشی انجام می‌شود و به هیچ سرور واسط یا ربات تلگرامی نیاز ندارد.

## امکانات کلیدی

- **ویدیوی کامل سینک‌شده (MP4):** ترکیب جزوه‌ی PDF، حاشیه‌نویسی‌های استاد، وایت‌بورد سفید، اشتراک صفحه (Screen Share) و صدای کلاس روی تایم‌لاین دقیق میلی‌ثانیه‌ای با انتخاب کیفیت `720p (سریع)`، `1080p` یا `1440p`.
- **وایت‌بورد به PDF:** تبدیل تمامی صفحات تخته و یادداشت‌های استاد روی جزوه به یک فایل PDF واحد با `PdfDocument` نیتیو اندروید.
- **اسلایدها و فقط صدا:** دانلود مستقیم فایل‌های اشتراک‌گذاری‌شده (PDF، پاورپوینت و...) یا استخراج صدای کلاس با فرمت `M4A`.
- **نام‌گذاری دلخواه پیش از شروع:** شیت مدرن برای وارد کردن نام درس و جلسه (با چیپ‌های سریع و پیش‌نمایش نام فایل) پیش از آغاز پردازش.
- **رابط کاربری Material 3 Expressive:** پشتیبانی از Dynamic Color (Material You در اندروید ۱۲+)، نمایش Edge-to-Edge، آیکون‌های وکتوری و تایمر/پیشرفت زنده.
- **اجرای پایدار در پس‌زمینه:** استفاده از `Foreground Service` با نوتیفیکیشن پیشرفت و لاگ فنی زنده (با قابلیت کپی یک‌کلیک برای عیب‌یابی).

## شروع سریع (نصب و استفاده)

1. فایل **`VadanaExtractor.apk`** را از بخش [Releases](https://github.com/DevLookMarshall/vadana-extractor-android/releases/latest) دانلود و نصب کنید.
2. با **فیلترشکن خاموش**، لینک کلاس ضبط‌شده‌ی وادانا را کپی کنید (برای کلاس‌های نیازمند ورود، لینک کامل شامل `?session=...` را کپی کنید).
3. در برنامه دکمه‌ی **«جای‌گذاری لینک»** را بزنید، نام فایل (مثلاً `نظریه زبان‌ها - جلسه ۴`) را وارد کنید و روی **«شروع استخراج»** بزنید.
4. خروجی آماده در لیست داخل برنامه نمایش داده می‌شود و در اندروید ۱۰ به بالا مستقیماً در مسیر `Downloads/VadanaExtractor` ذخیره می‌گردد.

> [!NOTE]
> **پیام Google Play Protect در نصب اول:** چون این اپلیکیشن خارج از Google Play منتشر شده است، در نصب‌های اولیه ممکن است اندروید گزینه‌ی «ارسال برای اسکن (Scan app)» را نمایش دهد. فایل APK با کلید اختصاصی Release امضا شده و سورس‌کد آن به‌صورت کامل در همین مخزن قرار دارد.

> [!TIP]
> **ارسال ویدیو در تلگرام:** برای حفظ حجم اصلی (معمولاً ۳۰ تا ۸۰ مگابایت برای یک کلاس ۱.۵ ساعته)، فایل MP4 را در تلگرام به صورت **File (سند/فایل)** ارسال کنید؛ ارسال به صورت Video باعث ری-انکد شدن توسط تلگرام و افزایش شدید حجم می‌شود.

## معماری و نحوه کار

```mermaid
flowchart LR
    A["لینک وادانا + Session"] --> B["ConnectClient (OkHttp)"]
    B --> C["پکیج آفلاین ZIP"]
    C --> D["WhiteboardEngine (اسکنر خطی XML)"]
    C --> E["TimelineAndAudio (میکسر PCM کاتلین)"]
    D --> F["Canvas + PdfRenderer (فریم‌های JPEG)"]
    E --> G["master.m4a (AAC 64k Mono)"]
    F --> H["FFmpegKit (libx264 + copy audio)"]
    G --> H
    H --> I["Downloads/VadanaExtractor/*.mp4"]
```

### بهینه‌سازی‌های فنی نسخه‌ی اندروید

با توجه به محدودیت‌های CPU و رم موبایل و ساختار کلاس‌های ترکیبی وادانا، چند بهینه‌سازی اختصاصی در هسته‌ی کاتلین پیاده‌سازی شده است:

- **تفکیک خودکار جزوه‌ی PDF و وایت‌بورد سفید (`setContentSo` / `ctID`):** در کلاس‌هایی که استاد هم روی جزوه می‌نویسد و هم به تخته سفید جداگانه سوییچ می‌کند، [`WhiteboardEngine`](app/src/main/java/ir/vadana/extractor/core/WhiteboardEngine.kt) رویدادهای `ctID` و `__registerSo__` را ردیابی می‌کند تا لایه‌ی جزوه (`pdf:<ctID>`) و تخته سفید (`wb:<ctID>`) با هم تداخل نکنند.
- **مختصات دقیق قلم روی PDF:** حاشیه‌نویسی‌های روی جزوه بر اساس ابعاد واقعی هر صفحه‌ی PDF (`PdfRenderer.Page`) رسم می‌شوند و تخته‌های سفید مستقل روی بوم استاندارد `800×600`.
- **میکس صوتی PCM در کاتلین:** در [`TimelineAndAudio`](app/src/main/java/ir/vadana/extractor/core/TimelineAndAudio.kt)، به جای فیلتر سنگین `adelay + amix` روی چندین فایل FLV، قطعات صوتی به PCM مونو `22050Hz` دیکد، روی تایم‌استمپ میلی‌ثانیه‌ای میکس و در یک پاس به `AAC` فشرده می‌شوند (کاهش زمان میکس صدا از حدود ۳ دقیقه به زیر ۱۵ ثانیه).
- **تجزیه‌گر خطی `O(N)` برای XMLهای حجیم:** فایل‌های `ftcontent*.xml` گاهی بیش از ۵۰ مگابایت حجم دارند؛ پیمایش خطی با `indexOf` جایگزین Regexهای سنگین شده تا تحلیل تایم‌لاین در کسری از ثانیه انجام شود.

## محدودیت‌ها و نکات شناخته‌شده

- **دسترسی شبکه‌ی ایران:** سرورهای وادانا معمولاً فقط با IP ایران پاسخ می‌دهند؛ هنگام دانلود پکیج باید VPN خاموش باشد.
- **انقضای `session`:** توکن `?session=...` در لینک‌های نیازمند ورود عمر کوتاهی دارد؛ در صورت خطای HTTP یا بازگشت صفحه‌ی لاگین، لینک جدیدی از پنل وادانا کپی کنید.
- **چند PDF در یک جلسه:** اگر استاد در یک جلسه بیش از یک فایل PDF مجزا باز کند، در نسخه‌ی فعلی اولین PDF با تعداد صفحه‌ی منطبق به عنوان پس‌زمینه انتخاب می‌شود.
- **ذخیره در پوشه‌ی عمومی `Downloads`:** کپی خودکار در `Downloads/VadanaExtractor` از طریق `MediaStore` در اندروید ۱۰ به بالا (API 29+) فعال است؛ در اندروید ۷ تا ۹ فایل‌ها در حافظه‌ی اختصاصی اپ ذخیره شده و از داخل برنامه قابل باز کردن و اشتراک‌گذاری هستند.

## حریم خصوصی و مجوزها

تمام ارتباطات شبکه مستقیماً بین گوشی شما و سرور وادانای دانشگاه انجام می‌شود و هیچ سرور واسط یا آنالیتیکسی وجود ندارد. مجوزهای ثبت‌شده در [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml):

| مجوز | دلیل استفاده |
|---|---|
| `INTERNET` | دانلود پکیج کلاس و اسلایدها از سرور وادانا |
| `FOREGROUND_SERVICE` و `FOREGROUND_SERVICE_DATA_SYNC` | ادامه یافتن ساخت ویدیو در پس‌زمینه بدون متوقف شدن توسط سیستم |
| `POST_NOTIFICATIONS` | نمایش نوتیفیکیشن درصد پیشرفت و وضعیت پردازش (اندروید ۱۳+) |
| `WAKE_LOCK` | جلوگیری از قطع شدن انکد ویدیو هنگام قفل شدن صفحه |

## ساخت از سورس

**پیش‌نیازها:** JDK 17 · Android SDK (API 35) · Gradle 8.8 · متغیر محیطی `ANDROID_HOME` (یا فایل `local.properties` با `sdk.dir=/path/to/android-sdk`)

```bash
git clone https://github.com/DevLookMarshall/vadana-extractor-android.git
cd vadana-extractor-android
gradle assembleDebug --no-daemon
```

فایل خروجی در مسیر `app/build/outputs/apk/debug/app-debug.apk` ساخته می‌شود. برای بیلد امضاشده‌ی Release (`gradle assembleRelease`) متغیرهای محیطی `KEYSTORE_PATH`، `KEYSTORE_PASSWORD`، `KEY_ALIAS` و `KEY_PASSWORD` را تنظیم کنید (تعریف‌شده در [`app/build.gradle.kts`](app/build.gradle.kts)).

## تازه‌های نسخه‌ی v1.4.0

- طراحی جدید Material 3 Expressive با پشتیبانی از Material You (Dynamic Color)
- افزودن شیت مدرن انتخاب نام فایل پیش از شروع استخراج + دکمه‌ی حذف فایل‌ها
- تفکیک دقیق جزوه‌ی PDF و وایت‌بورد سفید (`ctID`) و تطبیق مختصات واقعی PDF
- بازنویسی موتور میکس صدا در کاتلین (۱۰ برابر سریع‌تر) + نمایش پیشرفت زنده‌ی FFmpeg و تایمر

## مشارکت، قدردانی و لایسنس

- برای گزارش باگ (لطفاً خروجی دکمه‌ی «کپی لاگ» را ضمیمه کنید) یا ارسال Pull Request، از بخش [Issues](https://github.com/DevLookMarshall/vadana-extractor-android/issues) استفاده کنید.
- با قدردانی از پروژه‌ی [phoseinq/vadana-extractor](https://github.com/phoseinq/vadana-extractor) برای ایده‌ی اصلی و ساختار استخراج پکیج‌های Adobe Connect.
- منتشرشده تحت لایسنس [MIT](LICENSE).

</div>
