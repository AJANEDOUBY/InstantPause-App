# Publication multi-boutiques — Samsung, Huawei, Xiaomi, OPPO, vivo, Honor

> Objectif : publier **Instant Pause** (`com.instantpause.app`) en dehors de Google Play,
> sur les boutiques Android tierces, **hors Chine continentale** (voir § 4).
> Les textes de fiche sont déjà prêts dans `docs/FICHE-PLAY.md` et `docs/description-*.txt`
> (FR, EN, ES, ZH, HI) ; la politique de confidentialité publique est
> `https://ajanedouby.github.io/instant-pause-privacy/`.

---

## 0. État technique de l'app (audit du 17/12/2026)

| Point | État | Conséquence |
|---|---|---|
| Services Google Play (GMS) | **Aucun** (pas de `play-services`, Firebase, billing, ads, analytics) | Compatible Huawei / Xiaomi / OPPO / vivo / Honor sans adaptation |
| Bibliothèques natives (`.so`) | **Aucune** (Kotlin + Compose pur) | 64 bits et pages 16 Ko (exigence Galaxy Store depuis le 01/07/2026) OK par construction — à confirmer sur l'APK final |
| `minSdk` / `targetSdk` | 29 (Android 10) / 37 | Au-dessus des minimums de toutes les boutiques |
| Format | **APK signé** requis (pas d'AAB) | `assembleRelease` avec `keystore/cooldown-release.jks` — build release signé disponible localement, **rien de déposé à ce jour** |
| Permissions sensibles | `ANSWER_PHONE_CALLS`, `SYSTEM_ALERT_WINDOW`, `USE_FULL_SCREEN_INTENT`, `ACCESS_NOTIFICATION_POLICY`, `FOREGROUND_SERVICE_SPECIAL_USE`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED` | Déclaration de permissions obligatoire sur chaque boutique ; les OEM chinois sont stricts sur le démarrage auto / service persistant |
| Politique de confidentialité | Publique et en ligne | URL à fournir partout |
| Icône 512×512 | `app/src/main/ic_launcher-playstore.png` | OK |
| Captures d'écran | **Absentes du dépôt** | À produire : 4 à 8 captures (Samsung : ratio 2:1, min 4) |

> ⚠️ **Version à publier** : la **1.9.2** (`versionCode 22`) est finalisée et publiée sur
> GitHub Releases et GitLab (branche `feat/1.9.0-beta-dnd` fusionnée dans `main`) ; la 1.8.0
> (`versionCode 19`) reste la dernière stable sur Google Play. La même clé de signature
> (`cooldown-release.jks`) doit être utilisée partout pour que les mises à jour fonctionnent.
> Rien n'est soumis aux boutiques pour l'instant.

---

## 1. Samsung Galaxy Store

- **Portail** : https://seller.samsungapps.com/
- **Compte** : compte Samsung → inscription Seller Portal → **statut « commercial seller »**
  obligatoire même pour une app gratuite (particulier ou société ; email de préférence sur
  domaine propre, sinon justifier un Gmail ; le pays du compte Samsung est définitif).
- ⚠️ **Vérifié dans la console le 17/12/2026** : un compte **Private Seller** ne peut **pas**
  enregistrer de contenu Android — même gratuit. Le message affiché est explicite :
  « *To sell Android content, a status change to corporate Commercial Distribution Seller is
  necessary … you will not be able to register Android content* ». La demande de statut
  **Corporate Commercial Distribution Seller** exige un **numéro D‑U‑N‑S** (donc une entité
  commerciale enregistrée). Le statut « Private Commercial Seller » ne couvre que les apps
  **Galaxy Watch**. → **Galaxy Store est bloqué pour un développeur individuel** ; à tenter
  uniquement si une société avec D‑U‑N‑S est disponible.
- **Délai** : quelques jours pour le statut commercial (jusqu'à 10 j ouvrés pour D-U-N-S /
  vérification bancaire).
- **Fiche** : titre, description courte + longue, icône 512×512, **4 à 8 captures ratio 2:1**,
  catégorie (« General »), classification d'âge, langues, email de support, URL de
  confidentialité. Import possible de la fiche Play.
- **Binaire** : APK. Case « utilise Google Mobile Services » → **Non**.
- **Onglet Data Safety** : « aucune donnée collectée ni partagée ».
- **Exigence 16 Ko** : depuis le 01/07/2026 pour les apps Android 15+ ; l'app n'a pas de code
  natif, à vérifier avec `zipalign -c -P 16` sur l'APK release.
- **Revue** : quelques jours ouvrés.

## 2. Huawei AppGallery

- **Portail** : https://developer.huawei.com/consumer/en/ puis
  AppGallery Connect (https://appgallery.huawei.com/).
- **Compte** : HUAWEI ID + vérification d'identité (particulier ou entreprise).
- **Hors Chine continentale** : pas de certificat de copyright obligatoire ; URL de politique
  de confidentialité obligatoire (la nôtre existe) ; URL « droits des personnes » facultative.
- **Binaire** : APK < 4 Go, **64 bits** obligatoire pour téléphones (sans code natif : OK).
- **Déclarations** : permissions sensibles avec scénarios d'usage ; vidéo de démonstration
  facultative (utile pour `ANSWER_PHONE_CALLS`).
- **Fiche** : nom identique au label de l'APK, introduction complète (≤ 8000 car.), brève
  (≤ 80 car.), icône, captures, classification d'âge, pays de diffusion (choisir l'Europe,
  pas la Chine).
- **Revue** : 1 à 3 jours ouvrés.
- **Limite** : les téléphones **HarmonyOS NEXT** n'exécutent pas les APK Android — l'APK
  touche les appareils Huawei Android / HarmonyOS 4 et antérieurs.
- **État au 23/12/2026** : vérification d'identité **approuvée** (email du 22/12) ; app
  `Instant Pause` **créée** dans AppGallery Connect (APK Android, mobile phone,
  `English (US)`, App ID `120417375`, onglet Android, statut *Draft/Unsubmitted*). Le nom
  de package reste `--` tant qu'aucun APK n'est déposé. **Aucune fiche, aucun asset,
  aucune soumission** : finaliser la 1.9.2 d'abord.

## 3. Xiaomi GetApps

- **Portail** : https://global.developer.mi.com/
- **Compte** : compte Xiaomi → « Become a Mi Developer » → vérification d'identité
  (particulier ou entreprise ; pays éligibles variables, à vérifier dans la console).
- ⚠️ **Vérifié dans la console le 17/12/2026** : le formulaire
  `global.developer.mi.com/register/profile` (« Create your GetApps Developer ») exige
  **« Upload business license »** avec la mention explicite :
  *« GetApps only accepts company documents. Don't upload personal ID documents. »*
  → **compte individuel refusé** sur le portail global ; il faut une licence commerciale.
- **Binaire** : **APK signé** (pas d'AAB), `versionCode` croissant, signature release.
- **Fiche** : icône 512×512, **3 à 8 captures** (≤ 2 Mo chacune), description en anglais ou
  langue locale, classification d'âge, politique de confidentialité, justifications de
  permissions.
- **Points de vigilance revue Xiaomi** : permissions non essentielles, services persistants
  / démarrage auto, pop-ups, pubs — l'app est propre (pas de pub, pas de réseau) mais le
  service de premier plan et `RECEIVE_BOOT_COMPLETED` doivent être expliqués.
- **Revue** : généralement ≤ 3 jours ouvrés (tests auto + revue manuelle).

## 4. OPPO / vivo / Honor (hors Chine)

- **vivo** (V-Appstore global) : https://developer.vivo.com/
  - Compte développeur + vérification ; APK ≤ 3 Go ; IARC pour l'âge ; déclaration de
    confidentialité ; pays de diffusion hors Chine.
  - ⚠️ FAQ officielle (juin 2026) : *« the platform does not support registration of
    individual developers »* — licence commerciale requise. Une ouverture aux particuliers
    a été annoncée en septembre 2026 mais limitée aux catégories **AI / Blue River / IoT**
    (notre app « Outils » n'est pas éligible).
  - Preuve de copyright pour un développeur non chinois : captures Google Play acceptées.
  - Revue : quelques jours ouvrés.
- **Honor** : https://developer.honor.com/
  - Vérification entreprise/organisation recommandée ; revue 1 à 3 jours ouvrés ; cohérence
    stricte icône / captures / nom / version / description ; déclaration de confidentialité.
  - ⚠️ Source indépendante (nov. 2026) : les comptes **individuels** ne couvriraient que les
    **Web apps** ; la publication d'APK natifs exigerait une vérification entreprise (+ ICP /
    copyright logiciel pour la Chine). À confirmer directement dans la console.
- **OPPO** : https://open.oppomobile.com/ (Open Platform) — orienté Chine et vérification
  entreprise ; le canal international est moins accessible aux particuliers. À tenter après
  Samsung / Huawei / Xiaomi.
- **Chine continentale (toutes boutiques)** : hors périmètre — exige entité chinoise,
  copyright logiciel chinois (软著) et enregistrement MIIT (APP filing). Ne pas cocher la
  Chine dans les pays de diffusion.

## 5. Ordre conseillé

1. **Huawei AppGallery** — le plus simple (compte gratuit, revue rapide, pas de statut
   commercial payant).
2. **Xiaomi GetApps** — compte gratuit, revue rapide, vérification d'identité.
3. **vivo** puis **Honor** — portails globaux en anglais.
4. **Samsung Galaxy Store** — le plus lourd administrativement (statut commercial), mais la
   plus grosse audience potentielle hors Play ; à lancer en parallèle car le délai
   d'approbation est long.
5. **OPPO** — en dernier, si un compte entreprise est disponible.

## 6. Prérequis à réunir avant tout envoi

- [ ] **APK release signé** (1.9.2 / `versionCode 22`) avec `keystore/cooldown-release.jks`
      → build local déjà disponible ; ne rien déposer avant décision explicite.
- [x] **Compte Huawei** : vérification d'identité approuvée, app `Instant Pause` créée
      (App ID `120417375`, statut *Draft/Unsubmitted*, 23/12/2026).
- [ ] **Comptes développeur** : Samsung (bloqué : statut commercial + D‑U‑N‑S), Xiaomi,
      vivo, Honor, OPPO (licences commerciales requises, non disponibles).
- [ ] **4 à 8 captures d'écran** (écran de pause, plage horaire, contacts de confiance,
      onglet Sécurité) — ratio 2:1 pour Samsung, ≤ 2 Mo pour Xiaomi.
- [ ] Textes de fiche : réutiliser `docs/FICHE-PLAY.md` (FR) et `docs/description-EN.txt`
      (EN) — prévoir une version anglaise comme langue par défaut hors France.
- [ ] Justifications de permissions : déjà rédigées dans `docs/FICHE-PLAY.md`, à adapter au
      formulaire de chaque boutique.
- [ ] Comptes développeur restants : Samsung, Xiaomi, vivo, Honor, OPPO (vérification
      d'identité et pièces demandées ; voir §1 et §3–4 pour les blocages connus).
- [ ] Confirmer que la piste de test Play / la version 1.7.0 en revue n'est pas impactée
      (aucun changement de `applicationId`, même clé de signature).

## 7. Après publication

- Mettre à jour les README (liens de téléchargement alternatifs) et `docs/index.html` si
  besoin.
- Suivre les mises à jour : chaque boutique a son propre rythme de revue ; garder
  `versionCode` strictement croissant.
- Noter que la **vérification développeur Google** (obligatoire pour l'installation d'APK
  hors Play à partir de 2026–2027 selon les régions) peut à terme concerner aussi les
  boutiques tierces : vérifier l'évolution des règles.
