## Summary

<!-- What changed and why. Link the spec or issue. -->

## Checklist

- [ ] Spec in `specs/` created or updated (status matches the implementation)
- [ ] `./gradlew testDebugUnitTest lint assembleDebug` passes
- [ ] Instrumented tests run on an emulator/device if data-layer code changed
- [ ] Schema changes mirrored in `database_files/*.sql`, `DatabaseHelper.onCreate()`, a versioned `onUpgrade()`, and `DatabaseHelperTest` (or N/A)
- [ ] Screenshots attached for UI changes (or N/A)
- [ ] No build output, local config, or secrets committed
