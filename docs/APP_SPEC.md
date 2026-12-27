# CrackGauge (`crack-gauge`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #15 of 150 (Wave 1 · Position #15/30)
- **Package ID:** `com.northfield.crackgauge`
- **Google Play Title (`<= 30` chars):** `CrackGauge: Home Crack Check`
- **Cluster & Pillar:** `B3` — Home Defect, Mechanical, Agronomy, Weld & Surface AI Visual Troubleshooters (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **91/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `crack-gauge-idf23`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `crack-gauge`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#crack-gauge`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Measure foundation & drywall crack geometry, moisture clues, and buyer risk offline.
- **Competitor Gap Verified:** Top Google Play home-inspection and moisture apps receive 1-star complaints for over-promising camera 'moisture sensing' accuracy, locking basic inspection checklists behind $7-$10/week subscriptions, and burying 'informational only' disclaimers after paywalls instead of offering honest crack-geometry measurement and room-by-room buyer triage.
- **Primary ASO Keyword:** `foundation crack analyzer`
- **Secondary ASO Keywords:** `home inspection checklist`, `drywall crack gauge`, `moisture stain checker`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Split-Pane Field Clipboard**
- **Design Archetype:** Architectural Blueprint & Structural Field Log
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F6F7F4` · Dark Surface: `#12161A`
  - Primary Accent: `#D95D24` · Secondary Accent: `#1F5E78`
- **Typography Pairing:** Space Grotesk (Display/Headers) + IBM Plex Mono (Crack Width mm & Shear Angle Metrics) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Crack-Card Gauge & Shear-Vector Overlay (on-screen calibrated mm crack-width comparator ruler + stepped-mortar/shear angle classifier canvas)
- **Native Android Superpower:** CameraX Torch-Locked Macro Reticle & App Shortcut ('New Room Defect')
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Offline structural triage engine classifying crack orientation (horizontal shear, vertical shrinkage, 45-degree settlement, stair-step mortar), calibrated width bands (<0.5mm hairline to >5mm severe), substrate (poured concrete, CMU block, drywall tape), and stain signatures (crystalline efflorescence vs. plumbing tide-line vs. thermal ghosting) into ASHI/ACI-aligned monitor or specialist-referral tiers.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline crack-width mm comparator gauge, orientation classifier, and substrate risk guide with zero login wall or ads
- Single-property walk-through clipboard with room-by-room defect logging and efflorescence vs. stain visual key
- Interactive crack-card scale & shear-vector overlay usable directly over photos or live camera preview
- Instant plain-text & CSV defect summary export for contractor quotes or personal home records

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`crackgauge_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`crackgauge_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`crackgauge_pro_lifetime`): `$59.99`
- **Pro Features:**
- Gemini 2.5 Flash multimodal crack & efflorescence photo triage with structured risk rationale and buyer questions
- Multi-device cloud backup & inspector/partner sync via Firebase Auth (Google Sign-In) and Cloud Firestore
- Branded client-ready Property Defect PDF report with annotated photo plates, mm severity badges, and room index
- Unlimited multi-property tracking with longitudinal crack-width growth timeline comparisons
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash multimodal photo triage analyzing crack geometry, mortar stair-stepping, and crystalline efflorescence vs. active moisture staining into structured JSON risk factors and home-buyer negotiation questions.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`users/{uid}/properties`, `users/{uid}/inspections`, `users/{uid}/defects`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-offline-crack-geometry-triage.yaml`
- `.maestro/02-room-defect-log-and-csv-share.yaml`
- `.maestro/03-pro-ai-triage-and-pdf-preview.yaml`
