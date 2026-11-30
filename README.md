# Conan English

تطبيق أندرويد لتعلّم أساسيات اللغة الإنجليزية والمحادثة وتصحيح النطق مع شخصية المحقق كونان، يعمل **محلياً بالكامل بدون Firebase**:

- **أساسيات الإنجليزية (6 قضايا تعليمية)**: دروس مبسطة للتحيات، الأرقام والوقت، الأدوات والأسماء، الاتجاهات، الأفعال اليومية، والأسئلة الشائعة.
- **التعرف على الصوت وتصحيح النطق**: استماع مباشر لنطق المستخدم عبر `SpeechRecognizer` وتحليل صوتي ونصي بالعربية مع نطق التصحيح عبر `TextToSpeech`.
- **المحادثة التفاعلية**: حوارات موجهة، محادثة حرة محلية، ووضع تدريب الكلمات المحفوظة.
- **الماسح الضوئي (OCR + Objects)**: التقاط صورة بالكاميرا (`CameraX`) أو اختيار صورة من المعرض (`PickVisualMedia`) أو كتابة الكلمة يدوياً لاستخراج الكلمات والأجسام عبر `ML Kit` وترجمتها للعربية وحفظها في دفتر الكلمات (`Room`).

## البناء والاختبار محلياً

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

## GitHub Actions Workflow

تم إعداد سير العمل في [`.github/workflows/android-build.yml`](.github/workflows/android-build.yml):

1. **`build-and-test`** (يعمل تلقائياً عند `push` أو `pull_request` على `main` / `master` أو يدوياً):
   - يُهيّئ JDK 17 و Android SDK 36 و Gradle 9.3.1.
   - يستعيد `debug.keystore` من `debug.keystore.base64`.
   - يشغّل اختبارات `:app:testDebugUnitTest` ويرفع تقارير الاختبار.
   - يبني `:app:assembleDebug` ويرفع ملف APK كـ Artifact باسم `conan-english-debug-apk`.

2. **`release-build`** (يعمل عند دفع وسم `v*` أو التشغيل اليدوي مع تفعيل `build_release`):
   - يبني `:app:bundleRelease` و `:app:assembleRelease` ويرفع ملفات AAB و APK الموقّعة.
   - يتطلب إضافة الأسرار التالية في إعدادات مستودع GitHub (`Settings -> Secrets and variables -> Actions`):
     - `RELEASE_KEYSTORE_BASE64`: ملف مفتاح التوقيع بترميز Base64 (مع `alias` باسم `upload`).
     - `STORE_PASSWORD`: كلمة مرور مخزن المفاتيح.
     - `KEY_PASSWORD`: كلمة مرور المفتاح.
