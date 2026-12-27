# Privacy Policy — ClauseCraft

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Address:** 89 Queens Head Road, Birmingham, UK  

## 1. Local-First Processing
ClauseCraft is designed to analyze contracts, NDAs, and statements of work directly on your device using an offline rule engine and local Room/DataStore storage. Core scanning, the 8-pillar risk heatmap, and the scope-creep rate simulator require zero account creation and zero internet connectivity.

## 2. Optional Cloud Features (Pro & Sync)
- **Multimodal AI Redline Analysis:** Only when you explicitly trigger Pro Gemini 2.5 Flash AI analysis is the selected contract excerpt, PDF, or screenshot transmitted securely over HTTPS to Google Firebase AI Logic for redline generation.
- **Optional Google Sign-In & Cloud Sync:** If you choose to sign in via Google Credential Manager, ClauseCraft authenticates against a dedicated Identity Platform tenant (`clausecraft-b1rp2`) and stores your synced contract metadata strictly under your private user path (`/users/{uid}/...`) in Cloud Firestore (`clausecraft`).
- **Google Play Billing:** Subscriptions and lifetime unlocks are processed by Google Play; Northfield Software LTD never receives or stores payment card numbers.

## 3. Permissions & Data Control
ClauseCraft requests zero sensitive runtime permissions (no camera, contacts, or broad storage permissions). Document and image imports use Android Storage Access Framework (SAF) and the zero-permission Photo Picker. You can delete saved deals inside the Vault or request account data deletion via [Northfield Privacy Portal](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#clausecraft).
