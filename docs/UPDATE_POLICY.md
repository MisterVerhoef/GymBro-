# GymBro Update- & Releasebeleid

Dit document beschrijft hoe **GymBro** updates controleert en aanbiedt via **GitHub Releases**, hoe je nieuwe APK-builds publiceert en hoe lokale trainingsdata veilig behouden blijft tussen versies.

---

## 1. Hoe in-app updates werken in GymBro

GymBro bevat een ingebouwde in-app updater (`GitHubUpdateService.kt`, `SemVerComparator.kt` + `InAppApkUpdater.kt`):

1. De app roept de publieke GitHub API aan:
   `GET https://api.github.com/repos/{owner}/{repo}/releases/latest`
2. De nieuwste release-tag (bijv. `v1.1.1`) wordt via **Semantic Versioning** vergeleken met `BuildConfig.VERSION_NAME`.
3. Draft-releases worden genegeerd. Alleen een strikt hogere versie triggert een updatemelding.
4. De gebruiker kan direct in de app op **Direct updaten (in app)** tikken zonder een browser of GitHub-link te openen:
   - GymBro downloadt het `.apk`-bestand met live voortgangsbalk naar de privé-cache (`cacheDir/updates/`, zonder opslagpermissies).
   - De app controleert automatisch de **SHA-256 checksum** (via het `.sha256`-bestand van de release) én of de **ondertekeningssleutel** overeenkomt met de geïnstalleerde app.
   - Daarna opent direct het standaard Android-updatescherm via `FileProvider` (`REQUEST_INSTALL_PACKAGES`).
5. De gebruiker ziet zowel een **subtiele updatebanner** bovenaan de hoofdschermen als de volledige update-kaart onder **Profiel → App-updates**.

> **Let op (distributiekanaal):** Directe APK-installatie via `REQUEST_INSTALL_PACKAGES` is bedoeld voor rechtstreekse distributie via GitHub Releases (sideloading). GymBro doet geen dynamische code-lading (`.dex`/`.jar`/`.so`), maar als je de app ooit via de Google Play Store wilt uitbrengen, verwijder dan `REQUEST_INSTALL_PACKAGES` en laat updates via Google Play lopen.

---

## 2. Repository koppelen in de app

1. Open **GymBro** → tabblad **Profiel** → sectie **App-updates**.
2. Tik op het instellingen-icoon en vul jouw GitHub-repository in als `gebruikersnaam/repository` (bijvoorbeeld `jouwnaam/gymbro`).
3. Tik op **Controleer op updates**. Zodra er een hogere GitHub Release met een `.apk` bestaat, verschijnt de update direct.

---

## 3. Versienummering (SemVer)

We gebruiken **Semantic Versioning** (`MAJOR.MINOR.PATCH`):
- **`MAJOR`** (`v2.0.0`): grote architectuur- of ontwerpveranderingen.
- **`MINOR`** (`v1.1.0`): nieuwe functies (zoals nieuwe workout-tools, grafieken of thema's) die achterwaarts compatibel zijn.
- **`PATCH`** (`v1.0.1`): bugfixes, compacte layout-verbeteringen en kleine optimalisaties.

### Automatische versieverhoging (aanbevolen, standaard actief)
Elke push naar `main`/`master` verhoogt het versienummer **automatisch** in `.github/workflows/android-release.yml`:
- De workflow vergelijkt `versionName` uit `app/build.gradle.kts` met de hoogste gepubliceerde GitHub Release.
- Is die versie al uitgebracht, dan wordt het patch-versienummer automatisch met `+1` verhoogd (bijv. `v1.1.0` → `v1.1.1` → `v1.1.2`).
- De Android `versionCode` wordt automatisch berekend als `MAJOR * 1.000.000 + MINOR * 1.000 + PATCH` (bijv. `1001000`, `1001001`, `1002000`) en via Gradle-parameters (`-PappVersionCode` en `-PappVersionName`) direct in de APK gebouwd.
- Zo herkennen oudere installaties **elke** nieuwe push direct als update en kan Android de APK altijd schoon over de vorige versie heen installeren.

Voor een bewuste `MINOR`- of `MAJOR`-sprong kun je `versionName` in `app/build.gradle.kts` verhogen (bijv. `"1.2.0"`), of de workflow handmatig starten via **Actions → Run workflow** en `bump_type` op `minor` of `major` zetten.

---

## 4. Nieuwe APK-release publiceren (geautomatiseerd)

De repository bevat twee GitHub Actions workflows:

| Workflow | Trigger | Resultaat |
| --- | --- | --- |
| `.github/workflows/android-release.yml` | Elke push naar `main`/`master`, een tag `v*.*.*`, of handmatig via **Actions → Run workflow** | Draait unit tests, bepaalt automatisch de eerstvolgende hogere SemVer-versie + `versionCode`, bouwt `GymBro-vX.Y.Z.apk` + `.sha256` en publiceert direct als **Latest Release** |
| `.github/workflows/android-ci.yml` | Pull requests naar `main`/`master` of handmatige run | Draait unit tests + uploadt `gymbro-debug-apk` als Actions Artifact (30 dagen bewaard) |

### Stappenplan voor een nieuwe release

1. Push je wijzigingen naar `main` (bijv. direct vanuit AI Studio). Voor een grote `minor`- of `major`-sprong kun je optioneel eerst `versionName` in `app/build.gradle.kts` en `CHANGELOG.md` bijwerken.
2. GitHub Actions verhoogt het versienummer automatisch als de huidige versie al bestaat, bouwt de nieuwe APK met het nieuwe versienummer ingebakken, berekent de SHA-256 checksum en markeert de release direct als `Latest`.
3. Alle gebruikers met een oudere versie krijgen direct de updatemelding in de GymBro-app te zien.

---

## 5. APK-ondertekening (Signing) & Update-compatibiliteit

Android staat een directe update over een bestaande installatie **alleen toe als de nieuwe APK met exact dezelfde keystore is ondertekend**.

De release-workflow ondersteunt twee standen:

### Optie A — Direct aan de slag (standaard met consistente keystore)
Als je geen Release-secrets instelt, herstelt `android-release.yml` automatisch een vaste keystore uit `DEBUG_KEYSTORE_BASE64` (secret), `debug.keystore.base64` (repo) of een automatisch eenmalig aangemaakte orphan-branch `ci-signing-key`. Daardoor gebruikt **elke** volgende GitHub Release exact dezelfde ondertekeningssleutel en kan Android updates direct over de vorige versie heen installeren zonder te verwijderen.
- **Voordeel:** werkt volledig automatisch zonder handmatige secrets en behoudt tussen elke GitHub Release exact dezelfde handtekening.
- **Let op:** niet geschikt voor Google Play Store-publicatie, wél ideaal voor eigen gebruik via GitHub Releases.

### Optie B — Eigen Release Keystore (aanbevolen voor publieke distributie)
Voeg onder **GitHub Repository → Settings → Secrets and variables → Actions** deze secrets toe:
- `RELEASE_KEYSTORE_BASE64`: jouw `.jks` release-keystore (alias `upload`) gecodeerd als base64 (`base64 -w 0 my-upload-key.jks`)
- `STORE_PASSWORD`: wachtwoord van de keystore
- `KEY_PASSWORD`: wachtwoord van de `upload`-key
- `GOOGLE_SERVICES_JSON_BASE64` *(nodig voor GymBro AI Coach in GitHub-builds)*: plak hier de volledige inhoud van `app/google-services.json` (zowel ruwe JSON als base64 wordt automatisch herkend), omdat AI Studio dit bestand niet naar GitHub pusht.

Zodra de 3 signing-secrets zijn ingesteld, schakelt `android-release.yml` automatisch over op `gradle :app:assembleRelease`. Elke release toont voortaan ook de **Certificaat SHA-256** in de release-notities.

> **Eenmalige overstap (bijv. van AI Studio APK-export naar GitHub Release):** als je eerste installatie met een andere sleutel is gesigneerd dan GitHub Releases, herkent de in-app updater dit vooraf en toont direct een knop om eerst een **JSON back-up** te maken. Na één keer herinstalleren werken alle toekomstige GitHub-updates direct zonder de app te verwijderen.

---

## 6. Databehoud & Migratiebeleid

- Alle trainingsschema's, workout-sessies, PR's, profielinstellingen en wegingen staan lokaal in Room (`gymbro_database`).
- Wijzigingen in het databaseschema gebruiken altijd expliciete **lossless Room-migraties** (bijv. `MIGRATION_3_4`) zodat bestaande gegevens bij een update behouden blijven.
- Als extra vangnet kunnen gebruikers op elk moment een volledige **JSON back-up** exporteren en terugzetten via **Profiel → Back-up & Herstel**.
