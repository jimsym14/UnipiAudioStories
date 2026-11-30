# Unipi Audio Stories

An Android app that reads classic children's stories out loud.

Built for a mobile development course at the University of Piraeus (2026).

<p>
  <img src="docs/images/home.png" width="200" alt="Story list">
  <img src="docs/images/player.png" width="200" alt="Story player">
  <img src="docs/images/stats.png" width="200" alt="Listening stats">
  <img src="docs/images/dark-mode.png" width="200" alt="Dark mode">
</p>

## What it does

- Pick a story and listen to it with Android's text-to-speech
- Change the reading speed (0.5x to 2x) and the voice
- Use your voice to play or stop a story and to move between screens
- See how many times you've played each story and which one you play the most
- Dark mode, and the app in English, Greek or Spanish

The stories are stored in Firebase Realtime Database, so new ones show up without updating the app.

## Built with

Java, Android SDK (min SDK 24), Firebase Realtime Database, Android text-to-speech and speech recognition.

## Run it

1. Open the project in Android Studio.
2. Create a Firebase project with a Realtime Database and put its `google-services.json` in `app/`.
3. Run it on an emulator or a phone.
