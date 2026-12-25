## 1.9.2 - consigne batterie clarifiée

Correctif de la 1.9.1 : la consigne du bandeau batterie utilisait une flèche `→` que
certains téléphones affichaient comme `’n`. Elle est remplacée dans les cinq langues par
une phrase explicite, sans caractère spécial. Google Play reste sur **1.8.0** ; cette
version est publiée sur GitHub Releases et GitLab.

## Ce qui change

- **Bandeau batterie lisible partout.** La consigne devient
  « Allez dans Batterie > choisir Sans restriction » en français, et son équivalent dans
  les quatre autres langues (anglais, espagnol, chinois, hindi), avec le signe `>` ASCII.
- **Aucun autre changement fonctionnel.** Les deux cartes Zen, le filtrage facultatif des
  appels entrants, le bandeau d'alarmes exactes et les invariants hors-ligne de la 1.9.1
  restent identiques.
- **Mise à jour directe.** Même paquet et même clé de signature : la 1.9.2 s'installe
  par-dessus la 1.9.1, la 1.9.0 ou la 1.8.0 en conservant vos données.

## Permissions

Aucune nouvelle permission par rapport à la 1.9.1.

## Vérification

- `versionCode` 22, `versionName` 1.9.2, `minSdk` 29 (Android 10+), `targetSdk` 37.
- 174 tests unitaires verts ; 206 clés de texte alignées sur les cinq langues.
- Vérification sur smartphone itel A665L (Android 13) : le bandeau affiche la nouvelle
  consigne sur deux lignes, sans troncature.
- APK release signé (v2, certificat `CN=Instant Pause`), 7 127 071 octets.

SHA-256 de l'APK `InstantPause-1.9.2.apk` :

```
c52897b6837ad3f0e43b54f7cd828e22758c8ac7f1808c58931edb1a03042627
```

## Mise à jour

L'APK 1.9.2 s'installe par-dessus la 1.9.1, la 1.9.0 ou la 1.8.0 avec la même signature et
conserve vos données. Si une version **debug** est déjà installée, la désinstaller d'abord :
la signature diffère (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`).
