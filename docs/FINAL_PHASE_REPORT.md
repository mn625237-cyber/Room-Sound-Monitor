# Room Sound Monitor — Phase Report

## Repository and Git

The work continued on `manus/ui-ux-implementation` and PR #4. The latest commit is `a8fef24c0af32ff2ef7368ef3f0e897c557881a3`, titled `Add live dBFS gauge and measurement tests`. The branch was pushed to GitHub, the PR remains open, and nothing was merged. The PR base remains `manus/release-build-fixes`; GitHub temporarily reported `mergeable: UNKNOWN` while recalculating after the push. The working tree is clean and `git diff --check` passes.

## Implemented in this phase

The monitor screen now uses a custom `SoundLevelGaugeView`. In the idle state it presents a large circular Arabic start control. In the active state the same clickable control morphs into a speedometer-style gauge with an arc, needle, numeric percentage, a digital-level description, and a visible stop action. The gauge uses dp-derived dimensions, responds to the existing RTL scrolling layout, cancels its animators when detached, and exposes a meaningful accessibility description.

The gauge is driven by the existing microphone pipeline. No second `AudioRecord` was added. The service calculates RMS from the normalized float samples already read for YAMNet, converts it to a digital dBFS-relative value, applies faster attack and slower release smoothing, and sends updates at approximately five times per second. The UI label is explicitly `dBFS`; it does not claim calibrated dB SPL. The method and limitations are documented in `docs/UI_AND_SOUND_LEVEL_NOTES.md`.

The event-history write path now receives the current session token. It serializes the history mutation under `HISTORY_LOCK`, rejects writes from invalidated sessions, and suppresses a stale history broadcast after the session is no longer active. This reduces the risk that a late classifier result can restore data after the user clears history or stops monitoring.

Deterministic JVM tests cover silence, full-scale samples, half-scale RMS, smoothing behavior, and gauge conversion. Existing event-history policy tests remain in place.

## Detection and calibration status

The existing YAMNet model, inference pipeline, category mappings, alert cooldown, and sensitivity control were preserved. The current sensitivity formula was not replaced with a fixed value because no controlled acoustic dataset or statistically meaningful false-positive/missed-detection measurements were available in this environment. The manual sensitivity slider therefore remains intentionally present. A fixed production configuration must not be described as empirically optimal until representative physical testing is completed.

The existing short-sound and category changes from earlier commits remain active. This phase did not lower all thresholds or remove confirmation logic indiscriminately.

## Validation

The following command family was run with the local Android SDK and AAPT2 override:

```text
bash ./gradlew -Pandroid.aapt2FromMavenOverride="$HOME/android-sdk/build-tools/36.0.0/aapt2" <task>
```

All of these tasks passed on the final source state:

- `:app:testDebugUnitTest`
- `:app:assembleDebug`
- `:app:lintDebug`
- `:app:assembleRelease`
- `:app:lintRelease`

The final lint reports contain no errors. They contain 44 Debug warnings and 42 Release warnings, including existing API deprecations, `UseKtx`, `SetTextI18n`, dependency/version notices, `DataExtractionRules`, `UnusedResources`, and related project warnings. The new gauge no longer contributes a `DrawAllocation` warning after its drawing objects were preallocated. The remaining Kotlin compiler warning is the deprecated Java accessibility announcement API.

The merged Release manifest contains only the expected microphone foreground-service, notification, and vibration permissions, plus the generated non-exported receiver permission. It contains `android:allowBackup="false"` and the microphone foreground-service declaration. No phone-state or external-storage permission is present.

The final Debug APK is explicitly debuggable and signed with the standard debug key. The Release output is `app-release-unsigned.apk`; it is not production-signed because no release signing credentials were available in this environment. The Release build is therefore not yet a distributable signed artifact.

## Physical-device and acoustic validation

No new physical acoustic test was performed in this environment. The user previously confirmed that commit `d3b5796` installed and launched on an Android phone, but the new gauge and dBFS changes in `a8fef24` still require phone validation. In particular, verify quiet room behavior, speech, sudden knocks, alert echo suppression, repeated start/stop, screen lock, headphones, Activity recreation, light/dark themes, font scaling, and reduced-motion settings. The digital level must be compared across several devices without presenting it as calibrated SPL.

## Privacy and licensing

The implementation continues to process audio locally, does not save raw recordings, and adds no network, analytics, advertising, or tracking path. YAMNet and the class map remain unchanged. `THIRD_PARTY_NOTICES.md` documents the upstream references, local hashes, Apache 2.0 listing for the published YAMNet model, and the unresolved exact-binary provenance. Public or commercial distribution clearance must not be claimed until the exact bundled artifact provenance and required notices are verified.

## Remaining blockers

The application should not yet be described as fully release-ready. The remaining blockers are physical acoustic validation of the new gauge and existing detection behavior, empirical selection of a fixed sensitivity configuration if the slider is to be removed, review or intentional acceptance of the remaining lint warnings, and a securely signed Release APK or AAB using credentials kept outside the repository. No main branch modification or PR merge was performed.
