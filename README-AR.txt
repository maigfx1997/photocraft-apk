خطوات GitHub (من Safari على الآيباد، مو من تطبيق GitHub):

1) فكّي الضغط عن هذا الملف في تطبيق الملفات. تلقين 3 ملفات:
   - build.yml
   - photocraft-pathblur-fonts.patch
   - android-wrapper.zip   (لا تفكيه، ارفعيه كما هو)

2) في github.com: اضغطي + ثم New repository. اكتبي اسم (مثلا photocraft-apk) واختاري Public، ثم Create repository.

3) داخل المستودع: Add file ثم Upload files. اختاري الملفين:
   photocraft-pathblur-fonts.patch  و  android-wrapper.zip
   ثم Commit changes.

4) ملف البناء: Add file ثم Create new file.
   في خانة الاسم اكتبي بالضبط:  .github/workflows/build.yml
   (لما تكتبي / يتحول لمجلد تلقائيا)
   افتحي build.yml من الملفات، انسخي كل محتواه والصقيه في الخانة الكبيرة. ثم Commit changes.

5) تبويب Actions، ثم Build PhotoCraft APK (Path Blur + fonts)، ثم Run workflow.
   ياخذ حوالي 20 الى 40 دقيقة. لا تغلقي الصفحة قبل ما تشوفي علامة خضراء.

6) افتحي التشغيل الاخضر، وتحت Artifacts نزّلي PhotoCraft-PathBlur-Fonts-apk. فكي الضغط، تلقين app-debug.apk. ثبتيه.

ملاحظات:
- ما اتجرب على اندرويد. ممكن يظهر لوح فاضي او رسالة خطأ.
- لو فشل البناء، افتحي الخطوة الحمراء وابعثيلي لقطة شاشة.
