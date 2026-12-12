# BackupApp (WorkManager)

1. work-runtime:2.12.0 add kiya (app/build.gradle)
2. BackupWorker notes ko backup.txt me likhta hai
3. Success ya IOException par retry
4. "Back up now" button se OneTimeWorkRequest
5. WorkInfo observe karke TextView me state
6. Daily PeriodicWorkRequest (bonus: setRequiresCharging(true))

Test: emulator me Extended controls > Battery > Charger connection.
