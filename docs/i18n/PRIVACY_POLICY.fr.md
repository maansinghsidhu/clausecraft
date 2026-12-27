# Politique de Confidentialité — ClauseCraft

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Adresse :** 89 Queens Head Road, Birmingham, Royaume-Uni  

## 1. Traitement Local
ClauseCraft est conçu pour analyser les contrats, NDA et cahiers des charges directement sur votre appareil à l'aide d'un moteur de règles hors-ligne et d'un stockage local Room/DataStore. L'analyse principale, la carte thermique à 8 piliers et le simulateur ne nécessitent aucune création de compte ni connexion Internet.

## 2. Fonctionnalités Cloud Optionnelles (Pro & Synchro)
- **Analyse de révision IA multimodale :** Uniquement lorsque vous déclenchez explicitement l'analyse Pro Gemini 2.5 Flash AI, l'extrait de contrat, le PDF ou la capture d'écran sélectionné est transmis en toute sécurité via HTTPS à Google Firebase AI Logic pour la génération du redline.
- **Connexion Google et Synchro Optionnelles :** Si vous choisissez de vous connecter via Google Credential Manager, ClauseCraft s'authentifie auprès d'un locataire Identity Platform dédié (`clausecraft-b1rp2`) et stocke les métadonnées de vos contrats synchronisés strictement sous votre chemin utilisateur privé (`/users/{uid}/...`) dans Cloud Firestore (`clausecraft`).
- **Google Play Billing :** Les abonnements et achats à vie sont traités par Google Play ; Northfield Software LTD ne reçoit ni ne stocke jamais de numéros de cartes de paiement.

## 3. Permissions et Contrôle des Données
ClauseCraft ne demande aucune permission d'exécution sensible (pas d'appareil photo, de contacts ou de permissions de stockage larges). Les importations de documents et d'images utilisent l'Android Storage Access Framework (SAF) et le Photo Picker sans permission. Vous pouvez supprimer les accords enregistrés dans le Coffre ou demander la suppression des données de compte via le [Portail de Confidentialité Northfield](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#clausecraft).
