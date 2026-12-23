# Point & Say

Camera-based object-finding language game for Android. Point the phone at real objects; the app names them in
Urdu or English and turns finding them into a game. Working title. Product requirements live in the PRD doc.

## Status: prototype (PRD phases 0 and 1)

Built and unit-tested: age modes, word list (40 starter words), match and hold logic, Hunt rounds, review
scheduling, collection and pack unlocking, parental gate, Phase 0 recognition-test maths.

Built but **not yet run on a phone**: camera preview, on-device labeling, Explore, Hunt, My words, For
grown-ups, and the Lab. Nobody has verified how well the recognizer works on real objects; that is what the
Lab is for.

Not built yet: Guess mode, Review mode, speech scoring, recorded audio, Urdu Nastaliq font, subscription,
word packs delivered on demand, Family Hunt.

## Run the Phase 0 recognition test (Gate 1)

1. Build and install a debug build: `./gradlew :app:installDebug`.
2. Open the app, pick any mode, then tap **Lab (debug)** on the home screen (debug builds only).
3. Choose a word with the arrows, point the camera at that object, tap **Capture**. Do it 3 times per object,
   in different light, held by an adult and by a child.
4. Tap **Share CSV** to export the raw top-5 labels. The screen shows how many words pass Gate 1
   (85% correct, 5% false accepts, at least 3 samples).
5. Use the exported labels to correct the `labels` sets in `core/.../WordList.kt`. The label strings there
   are guesses until the Lab confirms them.

## Verify

```
./gradlew ktlintCheck detekt :core:test :app:assembleDebug
./gradlew -PpureOnly ktlintCheck detekt :core:test    # no Android SDK needed
```

Set the Android SDK path in `local.properties` (`sdk.dir=...`); that file is git-ignored.

## Layout

- `core/`: pure Kotlin, no Android. Rules, word list, stabilizer, Hunt, review, Lab statistics. Fully tested.
- `app/`: Jetpack Compose UI, CameraX, ML Kit image labeling, text-to-speech, local storage.

## Rules to keep

- Camera frames are analyzed in memory and dropped. Nothing is saved or sent.
- No ads, accounts or analytics SDKs in v1 (Google Play Families requirements).
- Urdu text and transliterations are unreviewed; a native speaker must check every word before release.
- `applicationId` is a placeholder (`com.pointnsay.app.tbd`). Change it before the first upload; never after.
- Never commit keystores, `google-services.json`, `local.properties` or `.env` files.
