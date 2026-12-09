# BrewLedger — Play Store Release & Cloud-Sync Guide

## 1. Generate Your Upload Keystore (Run Once on Mac)
```bash
keytool -genkey -v -keystore brewledger-upload.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias brewledger_upload
```
Keep `brewledger-upload.jks` safe (never commit it to GitHub).

## 2. Add 4 GitHub Repository Secrets
Encode your keystore to base64 on Mac:
```bash
base64 -i brewledger-upload.jks | pbcopy
```
In GitHub (`Settings -> Secrets and variables -> Actions -> New repository secret`), add:
- `ANDROID_KEYSTORE_BASE64`: Paste the base64 output
- `KEYSTORE_PASSWORD`: Your keystore password
- `KEY_ALIAS`: `brewledger_upload`
- `KEY_PASSWORD`: Your key password

## 3. Build a Signed Play Store `.aab`
Either:
- Trigger **Actions -> Build BrewLedger (Debug APK & Release AAB) -> Run workflow**, OR
- Push a release tag:
  ```bash
  git tag v1.5.0 && git push origin v1.5.0
  ```
Download `BrewLedger-release-aab` (`app-release.aab`) from GitHub Actions and upload it to Google Play Console.

## 4. Connecting a Global Cloud Database Later (Supabase / Firebase / Postgres)
Every Room entity (`CoffeeBean`, `BrewRecipe`, `BrewLog`, `GrinderProfile`) already includes:
- `syncId: String` (indexed UUID v4 — avoids auto-increment ID collisions across devices)
- `updatedAtEpochMs: Long` (Last-Write-Wins conflict resolution timestamp)
- `syncState: String` (`LOCAL_ONLY`, `PENDING_SYNC`, `SYNCED`)
- `isDeleted: Boolean` (offline-first soft-delete tombstone)

To enable cloud sync later without rewriting ViewModels or Room DAOs:
1. Implement `com.brewledger.app.data.sync.CloudSyncPort` (e.g., `SupabaseCloudSyncPort`).
2. Swap the single Hilt binding in `DatabaseModule.provideCloudSyncPort(...)`.
3. Schedule periodic background sync with `WorkManager`.

## 5. Offline Privacy Policy (Ready for Play Console)
> **BrewLedger Privacy Policy**
> BrewLedger is a 100% offline specialty coffee brewing log application. It does not request internet access, does not collect, transmit, or share any personal data, analytics, or crash telemetry, and stores all coffee beans, recipes, and brew logs locally on your device. Optional JSON backups and shareable brew card images are exported solely when explicitly initiated by the user via Android system sharing.
