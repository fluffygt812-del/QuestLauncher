# Quest App Library Launcher (v71-style)
A 2D Android app that shows your installed apps in a Quest-style grid with search, tabs and a dock.
It is NOT Horizon OS v71 - just a lookalike app running on your current OS.

## Build
1. Install Android Studio. File > Open > select this folder. Let Gradle sync.
2. Build > Build APK(s). Output: app/build/outputs/apk/debug/app-debug.apk
3. Enable Developer Mode on the headset (Meta Horizon phone app > Devices > Headset Settings).
4. Install: `adb install app-debug.apk` (or use SideQuest).
5. Find it under App Library > Unknown Sources.

## Build without installing anything (GitHub)
1. Create a free GitHub repo and upload everything in this folder (keep the .github folder).
2. Open the repo's Actions tab > "Build APK" > wait for the green check.
3. Open the run, download the "QuestLauncher-apk" artifact. Unzip it to get app-debug.apk.
4. Sideload it with SideQuest or `adb install app-debug.apk`.
