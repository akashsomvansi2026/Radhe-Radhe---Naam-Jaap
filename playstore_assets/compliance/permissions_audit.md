# Android permissions audit

Application ID `com.skysoftsolutions.localaiapp`. Source version 2.0.0 (14), min API 26 and target API 36.

| Permission | Evidence and purpose |
| --- | --- |
| POST_NOTIFICATIONS | Source manifest. Runtime permission from Android 13 for daily reminder notifications. |
| SCHEDULE_EXACT_ALARM | Source manifest. User-controlled special access for precise scheduling where available. Reminder scheduling has an inexact fallback. |
| RECEIVE_BOOT_COMPLETED | Source manifest and WorkManager merge. Re-establish reminders after reboot. Time and package replacement events are also handled. |
| VIBRATE | Source manifest. Haptic feedback and notification support. |
| WAKE_LOCK, ACCESS_NETWORK_STATE, FOREGROUND_SERVICE | Observed in the merged release manifest, contributed by AndroidX WorkManager. Network state permission alone does not authorize networking. |
| com.skysoftsolutions.localaiapp.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION | Merged AndroidX signature-level permission for non-exported dynamic receivers. |
| INTERNET / AD_ID | Absent from the reviewed merged release manifest. The source explicitly removes AD_ID if contributed. |
| Broad storage/media access, camera, microphone, contacts, location | Absent from the reviewed merged release manifest. The Android picker grants scoped access to selected audio and JSON files. |

Check the final signed release artifact before submission. The main Activity is exported for launcher use. Reminder receiver and FileProvider are non-exported. FileProvider grants scoped access to shared JSON exports from the cache directory.
