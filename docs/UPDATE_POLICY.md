# GymBro Update- & Releasebeleid

Dit document beschrijft hoe **GymBro** updates controleert en aanbiedt via **GitHub Releases**, hoe je nieuwe APK-builds publiceert en hoe lokale trainingsdata veilig behouden blijft tussen versies.

---

## 1. Hoe in-app updates werken in GymBro

GymBro bevat een ingebouwde update-checker (`GitHubUpdateService.kt` + `SemVerComparator.kt`):

1. De app roept de publieke GitHub API aan:
   `GET https://api.github.com/repos/{owner}/{repo}/releases/latest`
2. De nieuwste release-tag (bijv. `v1.2.0`) wordt via **Semantic Versioning** vergeleken met `BuildConfig.VERSION_NAME` (ingesteld in `app/build.gradle.kts`).
3. Draft-releases worden genegeerd. Alleen een strikt hogere versie triggert een updatemelding.
4. De app zoekt automatisch het eerste bestand met extensie **`.apk`** in de release-assets en gebruikt die als directe downloadlink (met fallback naar de release-pagina als er geen `.apk` is bijgevoegd).
5. De gebruiker ziet:
   - een **subtiele updatebanner** bovenaan de hoofdschermen (wegklikbaar per versie), en
   - de volledige release-notities en downloadknop onder **Profiel → App-updates**.

> GymBro voert geen dynamische code-lading uit en vraagt geen extra opslagpermissies: downloaden en installeren verloopt volledig via de standaard Android browser/package installer.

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

### Optie A — Direct aan de slag (standaard zonder secrets)
Als je geen Release-secrets instelt, gebruikt `android-release.yml` automatisch de gedecodeerde `debug.keystore.base64` uit deze repository.
- **Voordeel:** werkt direct na het pushen naar GitHub zonder extra configuratie en is 100% update-compatibel met debug-builds vanuit AI Studio en CI.
- **Let op:** niet geschikt voor Google Play Store-publicatie, wél ideaal voor eigen gebruik en testen via GitHub Releases.

### Optie B — Eigen Release Keystore (aanbevolen voor publieke distributie)
Voeg onder **GitHub Repository → Settings → Secrets and variables → Actions** deze secrets toe:
- `RELEASE_KEYSTORE_BASE64`: jouw `.jks` release-keystore (alias `upload`) gecodeerd als base64 (`base64 -w 0 my-upload-key.jks`)
- `STORE_PASSWORD`: wachtwoord van de keystore
- `KEY_PASSWORD`: wachtwoord van de `upload`-key
- *(Optioneel)* `GOOGLE_SERVICES_JSON_BASE64`: alleen nodig als je `app/google-services.json` uit git wilt halen.

Zodra de 3 signing-secrets zijn ingesteld, schakelt `android-release.yml` automatisch over op `./gradlew :app:assembleRelease`.

> **Belangrijk bij overstap van Optie A naar Optie B:** maak eerst een **JSON back-up** in GymBro (**Profiel → Back-up & Herstel**), verwijder de oude debug-versie, installeer de release-APK en herstel je JSON-bestand.

---

## 6. Databehoud & Migratiebeleid

- Alle trainingsschema's, workout-sessies, PR's, profielinstellingen en wegingen staan lokaal in Room (`gymbro_database`).
- Wijzigingen in het databaseschema gebruiken altijd expliciete **lossless Room-migraties** (bijv. `MIGRATION_3_4`) zodat bestaande gegevens bij een update behouden blijven.
- Als extra vangnet kunnen gebruikers op elk moment een volledige **JSON back-up** exporteren en terugzetten via **Profiel → Back-up & Herstel**.
