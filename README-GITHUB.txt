Echo Android TV - GitHub Actions build package

This package includes:
- EchoAndroidTV/: Android Studio / Gradle project
- .github/workflows/build.yml: GitHub Actions workflow to build a debug APK

How to use:
1. Extract this ZIP on your computer.
2. Open your GitHub repository.
3. Upload the CONTENTS of the extracted folder to the repository root.
   Make sure the hidden .github/workflows/build.yml path is included.
4. Commit the files to the default branch.
5. Open the repository's Actions tab and select "Build APK".
6. When the workflow succeeds, open its run and download "Echo-debug-apk" under Artifacts.

Important:
- This workflow builds the current starter Echo project. It does not mean all IPTV
  playback, movie/series browsing, favorites, or history features are complete.
- The generated app-debug.apk is a debug build, not a signed release APK.
- Build success must be confirmed in GitHub Actions before installing it on a TV.
