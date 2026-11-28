# Castle Jobs

Castle Jobs is an offline job-application tracker with retry attempts. Everything is stored on this device and stays available after the app is closed. No account, sign-in or internet connection is needed.

## Install and run

1. Open the project folder in Android Studio.
2. Wait for Gradle sync to finish (the project already has its Gradle and SDK setup).
3. Pick the `app` run configuration and press Run on an emulator or a connected Android phone (Android 8.0 or newer).
4. The app opens on the job list. No permissions are requested because none are needed.

To install a built APK by hand: `adb install app/build/outputs/apk/debug/app-debug.apk`.

## Use

1. Tap the **+** button (or **Add your first job** on an empty list) to save a company, job title, optional location, link, date and notes.
2. The date is written as year-month-day, for example `2025-04-30`; **Use today's date** fills it in for you. A link may be typed as `example.com/job` and is tidied to `https://example.com/job`.
3. Tap a saved job to open it. From there you can change its status, edit its details, open the job link, or delete it (with a confirmation).
4. Tap **Try this job again** to create a separate new attempt. Write what you will improve; the earlier attempt stays in your list and the new one starts as Applied with today's date.
5. On the list, search by company, job title, location or notes, and filter by status. **Clear search and filters** brings everything back.

## Notes

The app follows the phone's light or dark setting. Data lives in a private file inside the app, so uninstalling the app removes saved jobs.
