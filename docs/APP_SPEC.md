# ClauseCraft (`clausecraft`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #42 of 150 (Wave 2 · Position #12/30)
- **Package ID:** `com.northfield.clausecraft`
- **Google Play Title (`<= 30` chars):** `ClauseCraft: NDA & IP Scanner`
- **Cluster & Pillar:** `B1` — Contracts, Bills, Estimates, Policies & Fine-Print Multimodal AI Decoders (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **92/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `clausecraft-b1rp2`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `clausecraft`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#clausecraft`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Catch IP grabs, missing kill fees, and scope traps in NDAs and contracts.
- **Competitor Gap Verified:** Play Store contract and PDF scanner apps frequently trap freelancers in $10+/week recurring subscriptions, force unencrypted third-party cloud uploads of confidential NDAs, and give vague generic summaries instead of pinpointing exact IP assignment, perpetual royalty-free portfolio blocks, uncapped liability, or missing kill-fee terms.
- **Primary ASO Keyword:** `freelance contract scanner`
- **Secondary ASO Keywords:** `nda red flag checker`, `creator ip clause analyzer`, `scope creep contract review`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Bottom-Sheet Risk Heatmap & Inline Clause Drawer**
- **Design Archetype:** Vivid Expressive (Creator Studio Folio with Crisp Violet & Emerald Risk Tokens)
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FAF8FF` · Dark Surface: `#121118`
  - Primary Accent: `#6D28D9` · Secondary Accent: `#059669`
- **Typography Pairing:** Fraunces (Editorial Display) + Inter (UI) + Fira Code (Clause IDs/Metrics) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Compose Canvas Contract Risk Heatstrip & Scope-Creep Yield Curve where dragging revision count or net-days animates take-home rate
- **Native Android Superpower:** Android Share Sheet / Open-With Intent Receiver for Slack/Gmail/Drive contract PDFs + Glance Widget tracking pending Net-30/kill-fee contract deadlines
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Offline creator/freelancer contract rule engine: imports PDFs via SAF or images via zero-permission Android Photo Picker, segments clauses with local regex & risk-lexicon scoring across 8 creator pillars (Work-for-Hire/IP Transfer, Perpetual/Worldwide License, Kill Fee %, Net-Payment Terms, Non-Compete Scope, Unlimited Revisions, Indemnity Cap, Portfolio Rights), and calculates a Deal Safety Score plus Effective Hourly Rate under worst-case revision loops.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline zero-permission PDF/Photo-Picker contract risk scanner with zero login wall and zero ads
- Deterministic 8-pillar creator risk scorecard checking IP ownership, Net-payment terms, revision caps, and kill-fee presence
- Interactive Revision-Loop & Kill-Fee Rate Simulator showing real hourly yield if scope doubles
- Plain-text redline counter-clause snippet copy & Markdown summary export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`clausecraft_pro_monthly`): `$6.99/mo`
  - Annual Subscription (`clausecraft_pro_yearly`): `$39.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`clausecraft_pro_lifetime`): `$69.99`
- **Pro Features:**
- Multimodal Gemini 2.5 Flash contract/NDA deep-clause redliner generating structured JSON risk explanations and copy-ready client counter-proposals
- Cross-device contract vault & reusable clause playbook sync via Firebase Auth (Google Sign-In + Identity Platform Tenant) and named Cloud Firestore DB
- Branded Client Redline Memo PDF & clean DOCX-ready Markdown counter-offer packet export
- Historical client-terms comparison matrix & custom industry presets (UGC, Design, Software, Consulting)
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal Firebase AI Logic (gemini-2.5-flash) contract/NDA PDF & screenshot analyzer emitting structured JSON redlines for IP carve-outs, kill-fee insertion clauses, revision caps, and Net-15/30 late-fee addenda.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`contracts`, `clause_redlines`, `clause_templates`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `app-security-audit`
- `android-qa-testing`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-offline-contract-risk-scorecard.yaml`
- `.maestro/02-revision-loop-rate-simulator.yaml`
- `.maestro/03-pro-ai-redline-and-pdf-brief.yaml`
