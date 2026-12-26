# Android Auto Clicker

An Android automation application for creating reusable tap and swipe sequences.

## Features

* Add multiple tap points
* Create swipe actions using start and end points
* Adjust the time interval between actions
* Set a specific repeat count
* Use continuous repetition mode
* Start and stop automation using floating controls
* Move the floating control around the screen
* Save, load, rename, overwrite, and delete profiles
* Automatically stop automation when the floating control is closed

## Technologies Used

* Kotlin
* Android Studio
* Jetpack Compose
* Android Accessibility Service
* Android Overlay Service
* Gradle

## How It Works

The application uses Android's Accessibility Service to perform user-created tap and swipe actions. Floating controls allow the user to start or stop an automation while using another application.

The user must manually enable the Accessibility Service and allow the display-over-other-apps permission.

## Testing

The application was built and tested on a physical OnePlus Android device. Tap sequences, swipe actions, repeat mode, continuous mode, floating controls, and saved profiles were tested.

## Responsible Use

This project is intended for personal automation, accessibility, learning, and testing purposes. Users are responsible for following the rules and terms of any application in which they use automation.

Do not use this application for fraud, spam, unauthorized activity, bypassing security protections, or causing harm.

## AI-Assisted Development

This project was developed with assistance from ChatGPT.

I defined the application requirements, configured the Android Studio project, tested the application on a physical device, identified problems, and verified the fixes. ChatGPT assisted with explaining concepts, generating code, troubleshooting errors, and improving the implementation.

I am continuing to learn Kotlin, Android development, Git, and GitHub through this project.

## Repository Security

Generated APK files, build folders, local configuration files, signing keys, and passwords are excluded from this repository.

## Status

Personal learning project — development and testing are ongoing.

## Development setup

1. Open this project in Android Studio and install the required Android SDK and Gradle dependencies.
2. Build the debug variant and install it on an Android device or emulator you control.
3. Configure a test profile. Enable accessibility and overlay permissions only after reviewing the disclosure.
4. Verify start, stop, finite repeats, continuous mode, and saved profiles on a safe test screen.

On Windows, use `gradlew.bat assembleDebug` to build and `gradlew.bat testDebugUnitTest` to run local unit tests once the required SDK, Java and dependencies are installed.

This is an early-stage personal learning and testing application. Device compatibility, production readiness, external adoption and download counts have not been established.

## Privacy

The accessibility configuration enables gestures while disabling retrieval of window content. The overlay permission enables floating controls. Grant these permissions only on a device you control. Stop automation before using sensitive apps and disable the service when no longer needed.

Do not include private screenshots, credentials, account information or third-party app data in bug reports.

## Contributing and security

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).

## License

Original project source and documentation are licensed under the MIT license in [LICENSE](LICENSE). Third-party components retain their respective licenses and notice obligations. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
