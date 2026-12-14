# ChatNote

Write a note the way you’d send a message. Each folder opens as a private thread, so a packing list, a train link, and a reminder can live together in **Travel**. ChatNote stores your notes locally on Android using Room.

**[NoteIt on Google Play](https://play.google.com/store/apps/details?id=com.chatnote)** · [My projects and updates at pub404.com](https://pub404.com) · [Screenshots](#screenshots) · [Build and run](#build-and-run) · [Architecture](#architecture)

| Pinned folders | Chat-style notes | Custom icons |
| :---: | :---: | :---: |
| ![Travel pinned above the other seven folders](assets/screenshots/home.png) | ![Travel notes with a packing list and train link](assets/screenshots/notes.png) | ![Creating a Film club folder with a clapperboard icon](assets/screenshots/new-folder.png) |

## From ChatNote to NoteIt

I built [NoteIt](https://play.google.com/store/apps/details?id=com.chatnote) on top of ChatNote and added many more features. That gave me a practical test of the architecture. The boundaries between the UI, business logic, and storage held up as the app grew. I made only a few changes to the foundation and spent most of my time building and integrating new features.

This repository contains the open-source ChatNote project. The screenshots below show what you can build from this code.

## Screenshots

**Swipe left on a folder** to edit it, pin or unpin it, or delete it. **Long-press a note** to copy, edit, share, or delete it. When a note contains a link, email address, or phone number, the menu offers actions for that specific item.

<details>
<summary><strong>Organize folders</strong></summary>

| Start a folder | Swipe for actions | Change the icon |
| :---: | :---: | :---: |
| ![Empty Sketchbook folder ready for a first note](assets/screenshots/empty.png) | ![Edit, pin and delete controls for Work](assets/screenshots/swipe.png) | ![Travel folder name and icon picker in dark mode](assets/screenshots/edit-folder.png) |

</details>

<details>
<summary><strong>Open links and use contact details</strong></summary>

| Work notes | Open a link | Use contact details |
| :---: | :---: | :---: |
| ![Work notes with sample contact details and a project link](assets/screenshots/work.png) | ![Long-press menu with open and copy actions for pub404.com](assets/screenshots/actions.png) | ![Call, text, copy and email actions for sample contact details](assets/screenshots/contact.png) |

</details>

<details>
<summary><strong>Write, edit, and delete notes</strong></summary>

| Write a note | Edit the text | Confirm deletion |
| :---: | :---: | :---: |
| ![Drafting a reminder in Travel with the keyboard open](assets/screenshots/compose.png) | ![Editing a note about publishing screenshots to pub404.com](assets/screenshots/editor.png) | ![Confirmation dialog before deleting a note](assets/screenshots/delete-note.png) |

</details>

<details>
<summary><strong>Explore dark mode</strong></summary>

| Folders | Travel notes | Note actions |
| :---: | :---: | :---: |
| ![Folder previews in dark mode](assets/screenshots/dark-home.png) | ![Travel conversation in dark mode](assets/screenshots/dark-notes.png) | ![Dark mode menu for a note containing a link](assets/screenshots/dark-actions.png) |

</details>

<details>
<summary><strong>Manage pins, validation, and folder deletion</strong></summary>

| Unpin a folder | Check the name | Confirm deletion |
| :---: | :---: | :---: |
| ![Active pin control for Travel](assets/screenshots/unpin.png) | ![Validation message for an empty folder name](assets/screenshots/validation.png) | ![Warning before deleting the Sketchbook folder](assets/screenshots/delete-folder.png) |

</details>

Captured on an Android 14 emulator with sample data. Select any screenshot to view it at full size.

## Build and run

Use JDK 17 or 21, Android SDK Platform 35, and a device or emulator running Android 7.0 (API 24) or later. Set `ANDROID_HOME` to your SDK directory or open the project in Android Studio to configure the SDK.

```sh
git clone https://github.com/8codehub/Chatnote-Opensource.git
cd Chatnote-Opensource
./gradlew :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. With a device or emulator connected, run `./gradlew :app:installDebug` to install it. The debug application ID is `com.chatnote.opensource.debug`.

Run the local unit tests across all modules with `./gradlew testDebugUnitTest`.

## Architecture

ChatNote uses Kotlin, Jetpack Compose, Hilt, Room, and coroutines. Each feature has separate UI, domain, and data modules. For example, when you open **Travel**, the notes screen sends a load event. The event handler observes notes through a use case, maps them to UI models, and publishes a new screen state. Room emits a fresh list when the stored notes change.

| Module | Responsibility |
| --- | --- |
| [app](app) | Application entry point, navigation host, and bundled folder icons |
| [home-list](feature/home-list) | Folder list, pinning, onboarding, and folder editor |
| [direct-notes](feature/direct-notes) | Note threads, editing, and actions for links and contact details |
| [core-ui](core-ui) | Shared Compose components, theme, ViewModels, and event handlers |
| [core-domain](core-domain) | Shared domain models and mapping interfaces |
| [core-data](core-data) | Room database, entities, and data access objects |
| [navigation](navigation) | Serializable routes for the four screens |
| [common](common) | Coroutine dispatchers and shared Kotlin extensions |

### How screen state changes

Each screen defines an immutable `UiState` data class. [StatefulEventHandler](core-ui/src/main/java/com/chatnote/coreui/arch/StatefulEventHandler.kt) keeps the mutable flow private and exposes a read-only `StateFlow`. A handler calls `mutateState` to derive a new snapshot from the latest state.

```kotlin
mutateState { copy(isLoading = true) }
```

[EventDrivenViewModel](core-ui/src/main/java/com/chatnote/coreui/arch/EventDrivenViewModel.kt) exposes screen state and a separate flow for one-time events, such as opening the note actions menu. The [state regression test](core-ui/src/test/java/com/chatnote/coreui/arch/StatefulEventHandlerTest.kt) checks that successive changes preserve earlier snapshots.

## Contributing

Issues and pull requests are welcome. For UI changes, include a screenshot and the steps to reproduce the behavior. You can find more of my projects and development updates at [pub404.com](https://pub404.com).

## License

ChatNote is available under the MIT License.
