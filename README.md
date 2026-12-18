# AppCloner MVP (Android / Kotlin)

مشروع أندرويد تعليمي/هندسي مبني بلغة **Kotlin** و**Jetpack Compose** و**Room** وفق معمارية **Clean Architecture + MVVM**، مخصص لفحص التطبيقات المثبتة محليًا وإدارة محرك نسخ معياري (Modular Engine) لأغراض التعلم والاختبار على تطبيقاتك الخاصة.

## اللغات والتقنيات المستخدمة
- **Kotlin** (الكود الأساسي ومنطق الأعمال وواجهة المستخدم Jetpack Compose)
- **Kotlin DSL (`.kts`)** لإعدادات Gradle الحديثة
- **XML** لملف `AndroidManifest.xml` وملفات الموارد (`strings.xml`, `themes.xml`)
- **TOML** لإدارة الإصدارات (`gradle/libs.versions.toml`)
- **Room Database + Coroutines / Flow** للتخزين المحلي ومتابعة التقدم مع دعم الإلغاء

## طريقة الفتح والتشغيل في Android Studio
1. فك ضغط الملف `AppClonerMvp.zip`.
2. افتح Android Studio (إصدار حديث يدعم AGP 8.7 وJDK 17).
3. اختر **Open** ثم حدد مجلد `AppClonerMvp`.
4. انتظر حتى ينتهي **Gradle Sync** (يتطلب اتصالًا بالإنترنت لتحميل المكتبات).
5. شغّل التطبيق على جهاز أو محاكي Android (API 26+).

## ملاحظة حول الاختبار والقيود
- مسار `RepackagePipelineStrategy` مصمم كـ **هيكل تعليمي** يوضّح خطوات العمل ولا يتضمن أي شفرات لتجاوز الحماية أو التوقيع.
- مسار `VirtualSandboxStubStrategy` ينشئ مجلدات بيانات مستقلة فعليًا داخل `filesDir/sandbox/` ويسجّل النتائج في قاعدة بيانات Room.
- لإجراء اختبار عملي آمن على تطبيقك الخاص، أنشئ APK تجريبي واحدًا (Universal APK وليس App Bundle) من مشروعك واستعرض تقرير الفحص داخل التطبيق.
