# Castle Jobs

Castle Jobs keeps a list of the jobs you care about and every attempt you make at them.
Everything is stored on your phone only. There are no accounts and no internet needed.

## Install and run

1. Open the project folder in Android Studio (it uses the Gradle setup already in the project).
2. Let Gradle finish syncing, then pick the `app` run configuration.
3. Choose a phone or emulator running Android 8.0 (API 26) or newer and press Run.

To build an APK from a terminal instead, run `./gradlew assembleDebug` and install
`app/build/outputs/apk/debug/app-debug.apk` on your phone.

## Using the app

- **Your list** opens first. It shows every saved job with its company, title, location,
  status and attempt number.
- **Add a job** with the round + button. Company, job title and date are required; the date
  is written as year-month-day and there is a button that fills in today's date.
- **Search** by company, title, location or notes, and tap a status chip at the top to filter
  the list. The reset button on a filtered view clears both.
- **Tap a job** to see all its details. On that screen you can change the status instantly,
  open the job advert in your browser, edit the job, or delete it (you are asked first).
- **Try this job again** starts a new attempt: the earlier record is kept, a new copy is added
  with today's date, the next attempt number and a note about what you will do differently.
- Everything is saved the moment you change it, so closing the app does not lose anything.
- If a screen is empty, loading or something goes wrong, it tells you in plain words and
  gives you a button to carry on.

## Code layout

- `data/JobsRepository.kt` – the saved job record and the file storage.
- `viewmodel/JobsViewModel.kt` – the app state and every action.
- `ui/` – one file per screen (`HomeScreen`, `EditorScreen`, `DetailScreen`, `RetryScreen`)
  plus `ui/theme/Theme.kt` for colours.
- `MainActivity.kt` – the entry point that wires the screens together.
