# سكوربورد عربي

## بناء ملف APK من الهاتف
1. أنشئ مستودعاً جديداً في github.com (من المتصفح).
2. Add file ← Upload files وارفع ArabScore.zip كما هو، ثم Commit.
3. Add file ← Create new file، اكتب الاسم: `.github/workflows/build.yml` والصق محتوى build.yml، ثم Commit.
4. افتح تبويب Actions وانتظر العلامة الخضراء، ثم نزّل ArabScore-apk من أسفل الصفحة (ملف zip داخله الـ APK).

## التشغيل
اختر الدوري والمباراة، اضغط تشغيل، وامنح إذن "الظهور فوق التطبيقات"، ثم شغّل تطبيق البث.
حرّك السكوربورد بالأسهم من التطبيق (أو بالسحب على شاشة اللمس) حتى يغطي سكوربورد البث.

إذا كان تلفزيون Android لا يعرض شاشة الإذن، نفّذ من الحاسوب:
`adb shell appops set com.arabscore.board SYSTEM_ALERT_WINDOW allow`

## ملاحظات
- البيانات من واجهة ESPN غير الرسمية، وقد تتغير أو تتأخر.
- يعمل على أجهزة Android فقط (ليس Samsung Tizen أو LG webOS).
