# مصنع التطبيقات (App Factory)

تطبيق أندرويد: تكتب فيه فكرة تطبيق، وبمفتاح Gemini بتاعك يولّدلك مشروع كامل (ملفات + كود)، ويرفعه على GitHub، ويشغّل GitHub Actions يبني الـAPK، وينزّله على تليفونك.

## المفاتيح المطلوبة
- **مفتاح Gemini** من Google AI Studio (مجاني). بيتخزن على التليفون مشفّر بمفتاح في Android Keystore، ومش بيتبعت لأي حد غير جوجل.
- **توكن GitHub شخصي**. صلاحياته لازم تكون:
  - fine-grained: Contents = read/write، Workflows = read/write، Actions = read.
  - classic: `repo` + `workflow`.
  بيتخزن على التليفون مشفّر بنفس الطريقة، ومش بيتبعت لأي حد غير api.github.com.

## البناء
- APK جاهز: `appfactory-1.0.1.apk` (موقّع v2+v3، minSdk 24).
- أو من المصدر: `./gradlew assembleDebug` أو شغّل workflow «build» على GitHub Actions وخد الـartifact `app-debug`.

## ملاحظات
- التطبيق نفسه مش بيبني APK على التليفون؛ البناء بيحصل على GitHub Actions.
- أول تشغيل بيفتح الإعدادات عشان تحط المفتاحين.
