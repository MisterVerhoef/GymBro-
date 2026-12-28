# Changelog

Alle belangrijke wijzigingen in **GymBro** worden in dit bestand bijgehouden volgens [Keep a Changelog](https://keepachangelog.com/nl/1.1.0/) en [Semantic Versioning](https://semver.org/).

## [1.1.0] - 2026-12-28

### Toegevoegd
- **100-Oefeningencatalogus**: uitgebreid van 24 naar 100 ingebouwde oefeningen met volledige dekking van kabelvarianten, krachtmachines (o.a. Leg Curl, Leg Extension, Smith, Pendulum, Chest Press), vrije gewichten, calisthenics, kettlebell/functioneel en warming-up/prehab, inclusief 32 3D-animatiebewegingen.
- **Snelle Materiaalfilters**: directe filterchips in de oefeningencatalogus (`Kabel`, `Machine`, `Barbell`, `Dumbbell`, `Kettlebell`, `Bodyweight`, `Band`) met live telling en 1-tik reset.
- **Achtergrond-Rusttimer**: Android Foreground Service met live aftellende melding, directe bedieningsknoppen (`+15s`, `Pauze`/`Hervat`, `Stop`) en geluid-/trilsignaal zodra je rusttijd afloopt.

### Verbeterd
- **Automatische catalogus-update**: bestaande installaties ontvangen nieuwe ingebouwde oefeningen automatisch bij opstarten met behoud van eigen oefeningen, schema's en workout-logs.

## [1.0] - 2026-12-27

### Toegevoegd
- **Trainingsschema's & Oefeningencatalogus**: 24+ vooraf ingeladen oefeningen over 8 spiergroepen, eigen oefeningen aanmaken, interactief 3D-spiermodel en veilige alternatieven bij blessurezones.
- **Live Workout Power Tools**:
  - Eerdere gewichten/reps en 1-tik progressive overload-suggesties
  - Warm-up tags (`W`) uitgesloten van werkvolume en PR's
  - RPE-inspanningsschaal (6–10) per werkset
  - Live sets toevoegen en verwijderen tijdens een training
  - Visuele halterschijvencalculator & geschatte 1RM (Epley + rep-max tabel)
  - Rusttimer met geluid/trilling en post-workout PR-overzicht inclusief AI Coach debrief
- **Voortgang & Consistentie**:
  - 12-weken trainingsheatmap met dag- en weekstreaks
  - Weekvolume-balans met focus-spiergroepen
  - Lichaamsgewicht logboek met OLED-trendgrafiek
- **GymBro AI Coach**: zwevende AI-knop met kennis van profiel en blessures, plus 1-tik AI trainingsschema-generator.
- **Thema's**: meerdere OLED/lichte presets én eigen kleurenpalet-bouwer.
- **Lokale JSON Back-up & Herstel**: zero-permission export en import via Android SAF.
- **In-App Updates & GitHub CI/CD**: automatische updatecheck via GitHub Releases en GitHub Actions workflows voor CI en APK-releases.
