# Changelog

## v2.8.1

### العربية

- **إعادة تصميم الإعدادات من جديد**: صفحة قصيرة بأقسام بتتفتح وتتقفل في مكانها (أكورديون)، قسم واحد مفتوح في كل مرة، وكل قسم مكتوب تحته جواه إيه، فالصفحة بتفضل قصيرة مهما زادت الإعدادات ومفيش حاجة مستخبية. الترتيب: الكروت، القفل، الاختصارات، الإشعارات، الأتمتة، النسخ والسجل، التحديثات، عن TapSwitch.
- **اللغة ظاهرة دايمًا**: اختيار اللغة في أول الإعدادات فوق كل الأقسام (Auto / عربي / English) زي الويب سايت، عشان اللي مش فاهم اللغة الحالية يلاقيه على طول.
- **زرار تحديث في الشاشة الرئيسية**: جنب ترس الإعدادات، بيوري نسختك الحالية وأحدث نسخة (مش بس «في تحديث»)، وبيخضر لو في نسخة أحدث، والضغطة تتحقق دلوقتي. قسم التحديثات فضل موجود في الإعدادات قرب آخرها.
- سطر «TapSwitch · By Ammar Morad · النسخة» بقى تحت خالص بره كل الأقسام.

### English

- **Settings redesigned again**: a short page with sections that expand and collapse in place (accordion), one section open at a time, each saying what is inside, so the page stays short as settings grow and nothing is hidden. Order: Cards, App lock, Shortcuts, Notifications, Automation, Backup & History, Updates, About.
- **Language always visible**: the language selector sits at the top of Settings above all sections (Auto / عربي / English), like a website, so anyone can find it.
- **Update button on the home screen**: beside the Settings gear, showing your current version and the latest version (not just "update available"), turning green when a newer version exists; tap to check now. The Updates section remains in Settings near the end.
- The "TapSwitch · By Ammar Morad · version" line now sits at the very bottom, outside all sections.

## v2.7

### العربية

- **إعادة تصميم شاشة الإعدادات**: بقت قائمة مجموعات قصيرة بتتفتح كل مجموعة في شاشة لوحدها: عام، الكروت والافتراضي، الاختصارات، الأتمتة، الإشعارات، النسخ والسجل، عن TapSwitch. كل الإعدادات زي ما هي، بس الوصول ليها أسرع والشاشة الرئيسية للإعدادات بتكفي من غير سكرول.
- شاشة الإعدادات الرئيسية بتوري الكارت الافتراضي الحالي تحت مجموعة الكروت.

### English

- **Settings redesigned**: now a short grouped list, each group opening its own screen: General, Cards & Default, Shortcuts, Automation, Notifications, Backup & History, About. Every setting is unchanged, just faster to reach, and the Settings home fits without scrolling.
- The Settings home shows the current default card under the Cards group.

## v2.6

### العربية

- **Widget صغير 1×1**: بيوري الكارت الافتراضي الحالي، والضغطة عليه بتبدّل للكارت اللي بعده مع نفس الكارت الكبير بتاع التأكيد.
- **تنبيه لو NFC مقفول**: «NFC مقفول، الدفع مش هيشتغل» مع زرار لإعدادات NFC، مرة واحدة في الجلسة.
- **سجل التبديلات**: آخر 50 تبديلة بالوقت والمصدر (برنامج/Widget/مركز تحكم/اختصار/إشعار/رجوع تلقائي/أتمتة) في الإعدادات، محفوظ على موبايلك بس، مع زرار مسح.
- **تصدير واستيراد الإعدادات**: ملف JSON واحد فيه أسماء الكروت والظهور والترتيب والألوان والكارت الأساسي والمدة واللغة والمفاتيح. باسورد القفل مش بيتصدّر أبدًا.
- **الأتمتة وTasker**: أمر Broadcast يبدّل الكارت (`com.ammar.nfcpayswitcher.SWITCH` مع `card:<الاسم>` أو `next:true`). مقفولة افتراضيًا لأن أي برنامج يقدر يبعت الأمر؛ فعّلها من الإعدادات لو هتستخدمها، وفيه شرح إعداد Tasker هناك وفي الـ README.
- **لون لكل كارت**: ضغطة طويلة على الكارت ← لون الكارت (8 ألوان أو من غير لون)، بيظهر كنقطة في الشاشة والـ Widgets وكارت التأكيد والإشعار الثابت.

### English

- **Small 1x1 widget**: shows the current default card; tapping it cycles to the next card with the same large confirmation card.
- **NFC-off warning**: "NFC is off, payment will not work" with a button to NFC settings, once per session.
- **Switch history**: latest 50 switches with time and source (app/widget/tile/shortcut/notification/auto-revert/automation) in Settings, stored only on your phone, with a clear button.
- **Export/import settings**: one JSON file with card names, visibility, order, colors, primary card and duration, language and toggles. The lock password is never exported.
- **Automation & Tasker**: a broadcast command switches the card (`com.ammar.nfcpayswitcher.SWITCH` with `card:<name>` or `next:true`). Off by default because any app can send it; enable it in Settings if you use it, with Tasker setup help there and in the README.
- **Per-card color**: long-press a card -> Card color (8 colors or none); shown as a dot on the main screen and widgets, on the confirmation card, and tinting the ongoing notification.

## v2.5.1

### العربية

- **إشارة واضحة عند التبديل من مركز التحكم**: الضغطة على الأيقونة بتقفل لوحة مركز التحكم وبتطلع كارت كبير باسم الكارت الجديد «بقى هو الكارت الافتراضي» مع اهتزاز خفيف، بدل الإشعار الصغير اللي كان بيختفي ورا اللوحة.
- أيقونة مركز التحكم بقى اسمها هو اسم الكارت الافتراضي الحالي نفسه (مثلًا CIB)، و«TapSwitch» تحتها.

### English

- **Unmistakable feedback when switching from the control center**: tapping the tile collapses the panel and shows a large card naming the new default ("is now the default card") with a short vibration, instead of a small toast hidden behind the panel.
- The control-center tile now shows the current default card's name as its label (e.g. CIB), with "TapSwitch" as the subtitle.

## v2.5

### العربية

- **الرجوع التلقائي للكارت الأساسي**: اختار كارت أساسي ومدة (إيقاف/1/5/15/30 دقيقة) من الإعدادات، ولو بدّلت لكارت تاني هيرجع لوحده للأساسي بعد المدة. لو معرفش يرجع لوحده هيجيلك إشعار تبدّل يدوي.
- **أيقونة مركز التحكم تبدّل على طول**: الضغطة عليها بتبدّل للكارت اللي بعده مباشرة (تقدر ترجعها تفتح البرنامج من الإعدادات).
- **اختصارات على أيقونة البرنامج**: ضغطة طويلة على الأيقونة تطلع كروتك، دوس على كارت يبقى الافتراضي.
- **إشعار ثابت اختياري** بيوريك الكارت الافتراضي الحالي وفيه زرار «الكارت اللي بعده».
- **ترتيب الكروت**: ضغطة طويلة على كارت في الشاشة الرئيسية، حرّكه لفوق أو لتحت، والترتيب بيطبق على الشاشة والـ Widget والأيقونة والاختصارات.
- الخدمات المتكررة بنفس الاسم في الإعدادات بقت تظهر مرة واحدة.
- **شرح أول مرة** جوه البرنامج: TapSwitch مش بديل Google Wallet ومبيخزّنش بيانات كارت.
- **إشعارات التحديث**: البرنامج بيتحقق من نسخة جديدة على GitHub مرة واحدة في اليوم لما يفتح، ويعلمك بإشعار وجوّه البرنامج لو نزلت نسخة. دي الحاجة الوحيدة اللي بيستخدم فيها النت، ومبيبعتش أي بيانات عنك أو عن كروتك. تقدر تقفلها من الإعدادات، وفيه زرار «التحقق دلوقتي».

### English

- **Auto-revert to your primary card**: pick a primary card and a duration (Off/1/5/15/30 min) in Settings; after switching away, TapSwitch returns to the primary automatically. If it cannot, you get a notification to switch back manually.
- **Control-center tile cycles directly**: tapping it switches to the next card (you can set it back to opening the app in Settings).
- **Launcher shortcuts**: long-press the app icon to switch straight to a card.
- **Optional ongoing notification** showing the current default, with a "Next card" button.
- **Card ordering**: long-press a card on the main screen to move it up/down; the order applies to the main screen, widget, tile and shortcuts.
- Duplicate services with the same name now appear once in Settings.
- **First-run explainer** inside the app: TapSwitch is not a Google Wallet replacement and stores no card data.
- **Update notifications**: the app checks GitHub for a new version once a day on open and notifies you in-app and by notification. This is its only internet use; it sends no data about you or your cards. Can be turned off in Settings, with a "Check now" button.

## v2.4

### العربية

- زرارين شرح جوه الإعدادات لطريقتي التبديل المباشر من غير روت: Shizuku وADB، كل واحد بخطواته وزرار نسخ الأمر.
- أول نسخة منشورة على GitHub مع الـ APK جاهز للتنزيل.

### English

- In-app help for both no-root direct-switching paths, Shizuku and ADB, each with steps and a copy-command button.
- First release published on GitHub with a ready-to-download APK.
