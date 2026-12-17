# Dossiers d'upload — Instant Pause 1.8.0

Un dossier par boutique, prêt à copier-coller dans la console correspondante.

| Dossier | Boutique | Captures |
|---|---|---|
| `samsung-galaxy-store/` | Galaxy Store | `screenshots/` — **1920×960, ratio 2:1** (recadrées depuis les captures tablette) |
| `huawei-appgallery/` | AppGallery | `screenshots/` — portrait 720×1612 |
| `xiaomi-getapps/` | GetApps | `screenshots/` — portrait 720×1612 |
| `vivo-v-appstore/` | V-Appstore global | `screenshots/` — portrait 720×1612 |
| `honor-appmarket/` | HONOR AppMarket | `screenshots/` — portrait 720×1612 |
| `oppo-software-store/` | OPPO Software Store | `screenshots/` — portrait 720×1612 |

## Contenu de chaque dossier

- `listing-EN.txt`, `listing-ZH.txt`, `listing-HI.txt` — textes adaptés aux champs de la console :
  titre, description courte, description complète, « nouveautés 1.8.0 », catégorie, âge,
  mots-clés, e-mail de support, URL de confidentialité, **sécurité des données** et
  **justifications des permissions sensibles** dans la langue cible.
  > « ZN » dans la demande = **ZH** (chinois simplifié, `zh-CN`).
- `UPLOAD-NOTES.txt` — URL de la console, correspondance champ → fichier, points de vigilance.
- `screenshots/` — **7 captures** renommées dans l'ordre d'upload, dont l'**écran de pause**
  (cercle de respiration, « Take a moment ») et la bannière **Zen active**.

## Binaire à uploader (identique pour toutes les boutiques)

`app/build/outputs/apk/release/app-release.apk` — 6,72 Mo, `com.instantpause.app`,
version **1.8.0** (`versionCode 19`), signé v2, pages 16 Ko vérifiées.

## ✅ Captures 6 et 7 — mode Zen actif et écran de pause

`06_zen_active.png` (bannière verte « Zen mode on until 19:14 ») et `07_pause_screen.png`
(écran de pause : « Take a moment », cercle de respiration) ont été capturés sur la tablette
en **1920×1200**. Ils sont présents dans les six dossiers :
- recadrés en **1920×960 (ratio 2:1)** pour Samsung ;
- copiés tels quels (paysage) pour les cinq autres — les boutiques acceptent un mélange
  d'orientations, mais une version portrait phone reste préférable si vous en avez une.

L'écran de pause a été déclenché en composant le numéro de test `00000000` pendant une
période Zen active ; l'app a bien bloqué l'appel (visible dans l'onglet History).

## Rappels

- Ne pas cocher la **Chine continentale** (Huawei/Xiaomi/OPPO/vivo) : entité locale, copyright
  logiciel et enregistrement MIIT requis.
- Même **clé de signature** partout : les mises à jour ne fonctionneront qu'avec
  `cooldown-release.jks`.
- Ne pas modifier `applicationId` (`com.instantpause.app`) ni fusionner quoi que ce soit sur `main`.
