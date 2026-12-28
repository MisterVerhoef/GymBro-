# GymBro — Android Krachttraining & Schema-planner

**GymBro** is een local-first Android fitness-app gebouwd met Kotlin en Jetpack Compose in een compacte **Liquid Glass OLED**-stijl. Plan je trainingen, train live in de sportschool met slimme progressive overload-suggesties, bekijk interactieve 3D-spieranimaties met blessurewaarschuwingen en schakel desgewenst de ingebouwde **GymBro AI Coach** in.

---

## Belangrijkste functies

### Trainingsschema's & Oefeningencatalogus
- **Eigen trainingsschema's**: maak, bewerk, dupliceer en orden je eigen schema's met sets, herhalingen, gewicht, rusttijd en variaties (Barbell, Dumbbell, Cable, Machine, Bodyweight, Kettlebell).
- **Uitgebreide catalogus + eigen oefeningen**: 100 vooraf ingeladen oefeningen over alle 8 spiergroepen (krachtmachines, vrije gewichten, kabels, calisthenics, functioneel/kettlebell en warming-up/prehab) met snelle materiaalfilters, plus ondersteuning om je eigen oefeningen toe te voegen.
- **Interactief 3D-spiermodel & blessurebewaking**: bekijk per oefening de bewegingsanimatie, primaire/secundaire spieren en waarschuwingen voor overbelasting (zoals onderrug, schouders en knieën) met **1-tik veilige alternatieven**.

### Live Workout Power Tools
- **Vorige prestaties & Progressive Overload**: zie tijdens je training direct je vorige gewicht/reps en pas met één tik een slimme overload-suggestie toe.
- **Warm-up sets (`W`) & RPE (6–10)**: markeer opwarmsets zodat ze niet meetellen voor werkvolume of PR's, en leg per werkset je inspanning (RPE) vast.
- **Live sets aanpassen**: voeg onderweg extra sets toe of verwijder een set zonder je schema te verlaten.
- **Schijvencalculator & Geschatte 1RM**: visuele halterschijven per kant (metrische schijven) en directe Epley 1RM + rep-max tabel.
- **Achtergrond-rusttimer**: blijft nauwkeurig doorlopen op de achtergrond en op het vergrendelscherm met live notificatiebediening (`+15s`, Pauze/Hervat, Stop) en een eindmelding met geluid en trilling.
- **Post-workout PR-overzicht**: direct na afronden een overzicht van je volume, verbroken PR's en een knop voor een directe **AI Coach debrief**.

### Voortgang, Consistentie & Personalisatie
- **12-weken trainingsheatmap & streaks**: overzicht van al je afgeronde workouts, dagreeks en actieve weken.
- **Weekvolume & Focus-spiergroepen**: zie in één oogopslag welke spiergroepen extra sets nodig hebben.
- **Lichaamsgewicht logboek & grafiek**: log wegingen in Profiel en volg je trendlijn.
- **Thema-kiezer & eigen kleurenpalet**: kies uit meerdere presets (incl. OLED en licht thema) of stel je eigen kleuren samen.

### GymBro AI Coach
- **Zwevende AI-knop op elk hoofdscherm**: stel vragen over techniek, blessures en weekvolume.
- **AI Schemagenerator**: laat een blessureveilig schema genereren met oefeningen uit de catalogus en sla het met één tik op.

### Privacy, Back-up & In-App Updates
- **Local-first (Room SQLite)**: al je schema's, sets, PR's en profiel staan lokaal op je toestel.
- **JSON Back-up & Herstel**: exporteer en importeer al je gegevens zonder opslagpermissies via Android Storage Access Framework (SAF).
- **In-app updates via GitHub Releases**: de app controleert automatisch op nieuwe versies en toont een subtiele banner bovenaan plus een controleknop in **Profiel → App-updates**.

---

## APK downloaden & installeren

1. Ga naar de **[Releases](../../releases/latest)**-pagina van deze repository.
2. Download het nieuwste **`GymBro-vX.Y.Z.apk`**-bestand (en controleer optioneel het `.sha256`-bestand).
3. Open het APK-bestand op je Android-telefoon (Android 7.0 / API 24 of hoger).
4. Geef indien gevraagd eenmalig toestemming voor *Installeren uit onbekende bronnen*.

> **Automatische releases & versienummers:** bij elke push naar `main` kiest GitHub Actions automatisch een strikt hoger SemVer-versienummer en `versionCode` (ten opzichte van de laatste release), bakt dat in de APK en publiceert deze direct als nieuwste release op de **Releases**-pagina.

---

## Update- & Releasebeleid

Zie **[docs/UPDATE_POLICY.md](docs/UPDATE_POLICY.md)** voor:
- Hoe de ingebouwde GitHub Releases update-checker werkt
- Hoe je jouw repository in de GymBro-app koppelt
- Hoe je een nieuwe APK-release bouwt en publiceert via git tags (`v1.1.0`)
- Ondertekening (keystore-compatibiliteit) en databehoud bij updates

Bekijk **[CHANGELOG.md](CHANGELOG.md)** voor de versiegeschiedenis.

---

## Technische stack

| Onderdeel | Technologie |
| --- | --- |
| Taal & UI | Kotlin, Jetpack Compose, Material 3 (Edge-to-Edge) |
| Navigatie | Navigation Compose |
| Lokale opslag | Room Database (versie 4 met lossless migraties) |
| AI Coach | Firebase AI Logic (Gemini + App Check) |
| Netwerk & JSON | Retrofit, OkHttp, Moshi (`KotlinJsonAdapterFactory`) |
| Back-up | Android SAF (`CreateDocument` / `OpenDocument`) |
| CI/CD | GitHub Actions (`android-ci.yml`, `android-release.yml`) |
| Min / Target SDK | `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36.1` |

---

## Lokaal bouwen & testen

Vereisten: **JDK 21** en Android SDK 36.

```bash
# Unit tests draaien (logica, 1RM, schijvencalculator, overload, heatmap, SemVer, JSON back-up)
./gradlew :app:testDebugUnitTest --tests "com.example.GymBroLogicTest"

# Debug APK bouwen
./gradlew :app:assembleDebug
```

De gebouwde APK verschijnt in:
`app/build/outputs/apk/debug/app-debug.apk`
