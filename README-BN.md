# DUOSPLIT — Native Android starter project

এটি Kotlin Native Android প্রজেক্ট। WebView ব্যবহার করা হয়নি।

## কী আছে
- ফোনে Launchable অ্যাপের নাম ও আইকন দেখায়
- অ্যাপ সার্চ
- সর্বোচ্চ দুটি অ্যাপ নির্বাচন
- Android-এর নিজস্ব Split Screen ব্যবহারের নির্দেশনা
- প্রথম নির্বাচিত অ্যাপ খোলার সুবিধা
- বাংলা/English টগল
- Android 8.0+ (minSdk 26), target SDK 35

## গুরুত্বপূর্ণ সীমাবদ্ধতা
Android সব ডিভাইসে অন্য অ্যাপকে জোর করে split-screen-এ বসানোর অনুমতি দেয় না। DUOSPLIT Android-এর নিজস্ব Recents/Split Screen UI ব্যবহার করতে বলে। কোনো অ্যাপ বা Tecno-এর নির্দিষ্ট OS সংস্করণে Split Screen অপশন না থাকলে এই অ্যাপ সেটি জোর করে চালু করতে পারবে না। Compatibility সম্পূর্ণভাবে আগাম নির্ভুলভাবে শনাক্ত করার কোনো সর্বজনীন API নেই।

## APK তৈরি
1. ZIP ফাইলটি কম্পিউটারে Extract করুন।
2. Android Studio-তে `DUOSPLIT` ফোল্ডার Open করুন।
3. Gradle Sync শেষ হতে দিন।
4. Build > Build Bundle(s) / APK(s) > Build APK(s) চাপুন।
5. `app/build/outputs/apk/debug/app-debug.apk` ফাইলটি পাবেন।

এই পরিবেশে Android SDK/Gradle build চালিয়ে APK compile করা হয়নি; এটি Android Studio-তে খোলার জন্য source project।
