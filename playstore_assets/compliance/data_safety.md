# Google Play Data safety

**Recommended answers for the reviewed Radhe Radhe build, pending release and legacy verification**

| Form item | Recommendation | Reason |
| --- | --- | --- |
| Does the app collect covered user data? | No, if verified across all versions currently distributed under this package | Room and DataStore use on-device storage. The merged release manifest reviewed has no INTERNET permission. No analytics, ads, account SDK or application backend was identified in the current build configuration. |
| Does the app share covered user data? | No, subject to the same verification | Settings uses the Android share sheet for user-directed export or sharing. Confirm the export qualifies under Google's user-initiated sharing exception and whether system backup qualifies as a system service. |
| Encryption in transit | Follow the form if collection is declared | The current app source shows no developer-operated app data transmission. An exported JSON file is readable and has no app-level encryption. |
| Account creation / deletion | No in-app account creation in this version | Settings exposes a local sadhana reset. Clearing app storage also removes local app data. Legacy EduElite account deletion obligations must be assessed separately. |

Room keeps counters, active state, dates, totals, sessions, goals, reminders and favourites. DataStore keeps settings. The local media preference file stores titles, categories and persistent document locators. The Android document picker can hand off to user-selected providers. Rate App opens Play or a browser. Output is shared only on user action. Android cloud backup/device transfer includes the Room database and DataStore, depending on device settings. The local media preference file and media files are outside the explicit backup includes.

The source tree contains a Google Services configuration file. The current Gradle build does not apply a Google Services plugin or declare Firebase libraries. Check the actual release runtime classpath and bundle manifest, available Play tracks and regions, legacy backend retention, support channels and optional user-directed flows before committing answers. Reconcile every data type from any version still distributed on Play.

[Data safety definitions and exceptions](https://support.google.com/googleplay/android-developer/answer/10787469) · [User Data policy](https://support.google.com/googleplay/android-developer/answer/10144311)
