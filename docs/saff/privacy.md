# Privacy Policy

Saffron Launcher ("the app", on-phone label "Saffron") is an Android launcher by Adam Veldhousen (package `com.vdhsn.saff.launcher`).

Effective date: 2026-12-23

## Summary

The developer does not collect, receive, sell or share any personal data. It has no internet permission, no analytics, no advertising and no tracking.

## Data storage

Your drawers, labels, layout settings, preferences, saved assistant chats and search memory (recent app launches, and the text of searches where you picked an app, with that app) are stored on your device. The app cannot send them anywhere itself because it does not declare the `INTERNET` permission. You can clear the launches and searches with **Clear search memory** in Search settings. Uninstalling the app deletes its data from the device.

## Android backup

If you have Android's own backup turned on (cloud backup, or transfer to a new device), Android may include the app's locally stored data, including search memory, in that backup or transfer. Android and your backup provider (for example Google) handle it under their own settings and policies. The developer has no access to it. A backup made earlier can still hold data you have since cleared or deleted by uninstalling, and may restore it.

## Permissions

The app declares only these permissions, used only when you grant them:

- `RECORD_AUDIO`: for voice search only. When you tap the mic button, the app asks Android's speech recognizer to listen. The app itself does not record, keep or transmit audio. The speech recognizer is a system service provided by your device (for example Google), and it may process audio under its own provider's privacy policy.
- `WRITE_SETTINGS`: to change screen brightness from device actions you trigger.
- `READ_CALENDAR`: lets the on-device assistant read events from the calendars you pick, to answer calendar questions. Events are read on demand and are not stored or transmitted by the app.
- `ACCESS_NOTIFICATION_POLICY`: to turn Do Not Disturb on or off from device actions you trigger.

Package visibility queries (`<queries>`) let the app see which apps are installed so it can list and launch them, find the wallpaper picker, and find the system speech recognizer. The app uses this list on your device only and does not send it anywhere.

## Web searches

When you search the web, the app opens your browser with your chosen search engine and your query. From that point your browser and the search engine handle your data under their own policies. The app does not see the results.

## Children's privacy

The app collects no data from anyone, including children under 13.

## Changes

If this policy changes, the updated version will be posted here with a new effective date.

## Contact

Open an issue at [github.com/VDHSN/fallen-apps/issues](https://github.com/VDHSN/fallen-apps/issues).
