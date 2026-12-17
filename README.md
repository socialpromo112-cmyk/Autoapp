# PR.SOCIAL Auto Tasker Pro

Dark-themed Android starter app for account and task monitoring.

## Current status
- Android project scaffold and debug APK workflow are included.
- A foreground notification service provides a user-visible background-monitor shell.
- The dashboard clearly reports that the API backend is not configured.
- PR.SOCIAL API calls are intentionally not enabled until a private HTTPS backend is deployed and the current API contract is verified.

## Security
**Never put a PR.SOCIAL API token in the Android app, Git history, or GitHub Actions logs.** Store it only as a server-side environment secret. The previously exposed token should be revoked and replaced.

## Build APK without Android Studio
1. Open the repository's **Actions** tab.
2. Select **Build Android APK** and tap **Run workflow** (or wait for a push build).
3. Open the completed run and download the `PR-SOCIAL-Auto-Tasker-Pro-debug-apk` artifact.

## Background behavior
Android displays a persistent notification while the monitor service is active. Android/OEM battery controls can still stop background work; this is not a guarantee of uninterrupted operation. The current service is a shell only and does not yet poll the API.

## Next integration step
Deploy a private HTTPS backend, configure its base URL in the app, and implement documented PR.SOCIAL endpoints server-side with rate limits, account authorization, and explicit user controls. Do not automate fake engagement or spam.
