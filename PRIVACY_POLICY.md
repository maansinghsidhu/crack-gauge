# Privacy Policy — CrackGauge (`com.northfield.crackgauge`)

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (`Maani Singh`), 89 Queens Head Road, Birmingham, UK  
**Contact:** `maanindersinghsidhu@gmail.com`

## 1. Offline-First Architecture
CrackGauge works 100% offline for crack-width comparison, shear-vector classification, structural triage, room-by-room defect logging, and CSV/text exports. No account or login is required to use the core inspection tools.

## 2. Camera & Local Photo Storage
The optional `CAMERA` permission powers the torch-locked macro reticle overlay and lets you attach defect photo plates to your local Room inspection log. Photos are stored in app-private storage (`files/photos/`) and are never uploaded automatically.

## 3. Optional Pro Features (AI Triage, Billing & Cloud Sync)
- **Google Play Billing:** Subscriptions and lifetime unlocks are processed directly by Google Play Billing (`billing-ktx`). CrackGauge does not collect or store payment card details.
- **Gemini 2.5 Flash AI Triage (Pro, Opt-In):** When you explicitly tap **AI Photo Triage** while online, the selected crack photo plate and calibrated geometry measurements are sent through Firebase AI Logic to generate structured triage guidance.
- **Multi-Device Cloud Sync (Pro, Opt-In):** If you optionally sign in with Google via Credential Manager, your property records, defects, preferences, and AI triage history sync to your private tenant-locked Cloud Firestore path (`/users/{uid}/...` in database `crack-gauge` under project `fleet-02-maani`). You can sign out at any time.

## 4. Data Retention & Deletion
All local inspection records can be deleted inside the app or by uninstalling CrackGauge. To request deletion of optional Cloud Firestore sync records, email `maanindersinghsidhu@gmail.com`.

## 5. Informational Disclaimer
CrackGauge provides informational visual triage aligned with ASHI/ACI 224R guidelines and is not a substitute for a licensed Professional Engineer (PE) structural inspection.
