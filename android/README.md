# Malipatana Village Welfare — Android 1.0.0
Package com.sutartech.malipatana. Android 8+; target/compile Android 16 (API 36). Live portal https://sutartech.github.io/Malipatana/. Existing Apps Script data and account permissions remain authoritative. The supplied V001 HTML is a design prototype: it contains seeded sample data and simulated actions without a backend transport. It is not bundled or published.

## First build
The GitHub Actions workflow builds a debug APK for internal installation and an unsigned release AAB. The release bundle must be signed with the owner's private Play upload key. Do not commit keys/passwords. The workflow does not publish to Play. Open the repository Actions tab and download the Malipatana-Android-1.0.0 artifact from a successful Android build. Open the android directory in Android Studio or run Gradle 8.13 with JDK 17 and SDK 36.

## Included
Native app menu, live dashboard, public accounts, family registration and suggestions, Android back navigation, progress and connection recovery, document picker, print/PDF, sharing and external links. No extra analytics SDK, no location/storage permissions; TLS errors are cancelled; backups disabled; no JS-native bridge. Internet is required for live operations. Blob/data export may require the existing browser option; validate secure documents and session expiry on device. Third-party cookies are disabled.

## Recommended website upgrade sequence
1. Mobile home: 4 primary actions (family update, contributions, public accounts, suggestions), notices in Odia/English, compact navigation. Retain committee-only admin.
2. Make each screen show real status, loading states, last synced date and actionable empty state. Reuse production APIs and test against synthetic data before publishing.
3. Directory and household updates: opt-in contacts, separate public and private fields; maker/checker approval, robust duplicate detection, reconciliation. Avoid exposing children's records, sensitive welfare details or donor contacts.
4. Treasury: opening balance + receipts - payments = closing balance, verified receipts, approval queue and audit trails. Audit live figures; do not import sample numbers. Generate A4 monthly bulletin from verified aggregates.
5. Village projects, milestones and before/after evidence; consent-based photos and transparent public summaries. Protect private documents and avoid exposing document URLs.
6. Performance: local, bundled production CSS (prototype uses runtime Tailwind CDN), optimized images, lazy secondary views, no caching private records offline. Measure on a mid-range Android handset with slow network.
7. Optional later: notifications only with consent, Odia translations reviewed by a native speaker; public PWA and/or Trusted Web Activity after domain verification. No automatic voting or payments from prototype.

## Device and Play validation
- Install debug APK on Android 8+, 13 and 16 as available. Check safe areas, keyboard, large text, rotation, dark/light contrast and slow network.
- Check authorized login/OTP, logout/session expiration, public view and role restrictions; test only approved synthetic registration/financial records, no actual payment. Test file picker, uploads, native print, browser exports, back navigation and link handling.
- Test connection loss during submission and check actual acceptance/receipt before retrying.
- Confirm privacy policy, account deletion if applicable, data safety disclosures, content rating, store listing and supported users. No user-specific data is embedded in the APK.
- For new personal developer accounts subject to the requirement: 12 testers continuously opted in for 14 days before applying for production. Internal testing first.
- Existing live backend is unchanged; Android device-level verification and release signing are still required.
