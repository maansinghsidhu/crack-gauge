# Politique de Confidentialité — CrackGauge (`com.northfield.crackgauge`)

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (`Maani Singh`), 89 Queens Head Road, Birmingham, Royaume-Uni  
**Contact :** `maanindersinghsidhu@gmail.com`

## 1. Architecture Hors Ligne (Offline-First)
CrackGauge fonctionne à 100 % hors ligne pour la comparaison de la largeur des fissures, la classification des vecteurs de cisaillement, le triage structurel, l'enregistrement des défauts par pièce et les exportations CSV/texte. Aucun compte ni connexion n'est requis pour utiliser les outils d'inspection principaux.

## 2. Caméra et Stockage Local des Photos
L'autorisation optionnelle `CAMERA` alimente la superposition de réticule macro avec lampe torche et vous permet de joindre des plaques photo de défauts à votre journal d'inspection de pièce local. Les photos sont stockées dans le stockage privé de l'application (`files/photos/`) et ne sont jamais téléchargées automatiquement.

## 3. Fonctionnalités Pro Optionnelles (Triage par IA, Facturation et Synchronisation Cloud)
- **Facturation Google Play :** Les abonnements et les déblocages à vie sont traités directement par Google Play Billing (`billing-ktx`). CrackGauge ne collecte ni ne stocke les détails des cartes de paiement.
- **Triage par IA Gemini 2.5 Flash (Pro, Opt-In) :** Lorsque vous appuyez explicitement sur **Triage photo par IA** en étant en ligne, la plaque photo de fissure sélectionnée et les mesures géométriques étalonnées sont envoyées via Firebase AI Logic pour générer des conseils de triage structurés.
- **Synchronisation Cloud Multi-appareil (Pro, Opt-In) :** Si vous vous connectez éventuellement avec Google via Credential Manager, vos enregistrements de propriétés, défauts, préférences et historique de triage par IA se synchronisent avec votre chemin Cloud Firestore privé verrouillé par locataire (`/users/{uid}/...` dans la base de données `crack-gauge` sous le projet `fleet-02-maani`). Vous pouvez vous déconnecter à tout moment.

## 4. Conservation et Suppression des Données
Tous les enregistrements d'inspection locale peuvent être supprimés dans l'application ou en désinstallant CrackGauge. Pour demander la suppression des enregistrements de synchronisation Cloud Firestore optionnels, envoyez un e-mail à `maanindersinghsidhu@gmail.com`.

## 5. Avertissement Informatif
CrackGauge fournit un triage visuel informatif conforme aux directives ASHI/ACI 224R et ne remplace pas une inspection structurelle d'un ingénieur professionnel (PE) agréé.
