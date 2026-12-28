package com.example.data.local

/**
 * Dedicated cable-machine / functional-trainer exercise catalog covering
 * iconic constant-tension cable movements across all upper, lower, and core patterns.
 */
internal object ExerciseCatalogCableExtras {

    fun buildCableExercises(): List<ExerciseEntity> = listOf(
        // ==================== BORST (CHEST) ====================
        ExerciseEntity(
            id = "cable_chest_press",
            name = "Cable Chest Press",
            primaryMuscle = "CHEST",
            secondaryMuscles = "TRICEPS,SHOULDERS,CORE",
            overloadZone = "SHOULDERS",
            overloadLevel = "LOW",
            overloadWarning = "Zeer schoudervriendelijk dankzij de vrije pols- en elleboogbaan; laat je schouders achterin alleen niet te ver naar achteren wegrollen.",
            safetyTip = "Zet één voet stevig naar voren (split stance), houd je borst trots en duw je handen licht naar elkaar toe in de eindpositie.",
            variationsData = "CABLE::Staand of zittend op een bankje met constante horizontale spanning en natuurlijke convergerende beweging.|RESISTANCE_BAND::Direct thuisalternatief bevestigd op borsthoogte achter je.",
            stepsData = "Stel beide katrollen op borsthoogte in en pak de D-grepen vast.|Stap naar voren in een stabiele schredestand met aangespannen core.|Duw beide handgrepen krachtig naar voren en licht naar elkaar toe.|Keer langzaam en gecontroleerd terug tot je handen naast je borst zijn.",
            motionType = "BENCH_PRESS",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 20.0,
            defaultRestSeconds = 90
        ),

        // ==================== RUG (BACK) ====================
        ExerciseEntity(
            id = "single_arm_cable_lat_pulldown",
            name = "Single-Arm Cable Lat Pulldown",
            primaryMuscle = "BACK",
            secondaryMuscles = "BICEPS,CORE",
            overloadZone = "NONE",
            overloadLevel = "LOW",
            overloadWarning = "100% onderrug-vriendelijk en ideaal om links/rechts krachtverschil in de lats weg te werken.",
            safetyTip = "Kniel stabiel op één of twee knieën en trek je elleboog strak langs je zij richting je heupbot in plaats van recht naar achteren.",
            variationsData = "CABLE::Met enkele D-greep vanaf hoge katrol voor maximale lat-rek en vrije schouderbaan.|MACHINE::Unilaterale plate-loaded pulldown als geleid alternatief.|RESISTANCE_BAND::Hoog bevestigd voor eenarmige lat-activatie thuis.",
            stepsData = "Bevestig een enkele D-greep aan een hoge katrol en kniel of zit stabiel eronder.|Reik volledig omhoog met je werkende arm voor maximale rek op de brede rugspier.|Trek je schouderblad omlaag en stuur je elleboog naar je heup toe.|Houd 1 seconde spanning onderin vast en laat gecontroleerd terug omhoog komen.",
            motionType = "PULL_UP",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 25.0,
            defaultRestSeconds = 75
        ),
        ExerciseEntity(
            id = "single_arm_cable_row",
            name = "Single-Arm Cable Row",
            primaryMuscle = "BACK",
            secondaryMuscles = "BICEPS,CORE,SHOULDERS",
            overloadZone = "NONE",
            overloadLevel = "LOW",
            overloadWarning = "Onderrug-vriendelijke unilaterale roeibeweging; voorkom meedraaien vanuit de onderrug door je buik strak te houden.",
            safetyTip = "Laat je schouderblad voorin bewust ver meerekken en trek je elleboog laag langs je ribbenkast naar achteren.",
            variationsData = "CABLE::Staand, half-geknield of zittend aan midden-katrol met constante spanning en anti-rotatie core-prikkel.|DUMBBELL::Eenarmige Dumbbell Row op bankje als vrij-gewicht alternatief.|RESISTANCE_BAND::Eenvoudig op te zetten op heuphoogte voor thuis.",
            stepsData = "Stel de katrol op navel- tot borsthoogte in met een enkele D-greep.|Neem een stabiele staande of zittende houding aan met rechte rug.|Trek de greep naar de zijkant van je ribben terwijl je romp stil blijft.|Strek je arm langzaam terug voor een diepe gecontroleerde rek op je rugspier.",
            motionType = "SEATED_ROW",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 25.0,
            defaultRestSeconds = 75
        ),

        // ==================== SCHOUDERS (SHOULDERS) ====================
        ExerciseEntity(
            id = "cable_upright_row",
            name = "Cable Upright Row",
            primaryMuscle = "SHOULDERS",
            secondaryMuscles = "BACK,BICEPS",
            overloadZone = "SHOULDERS",
            overloadLevel = "MODERATE",
            overloadWarning = "Een te smalle greep waarbij je handen hoger komen dan je ellebogen kan schouderinklemming geven.",
            safetyTip = "Gebruik een breed touw of EZ-stang op schouderbreedte en stop zodra je bovenarmen horizontaal zijn (ellebogen altijd boven polsen).",
            variationsData = "CABLE::Met dubbel touw of rechte stang op lage katrol — vloeiendste en meest schoudervriendelijke variant.|DUMBBELL::Twee dumbbells naast het lichaam voor vrije polshoek.|BARBELL::EZ-bar of rechte stang met schouderbrede greep.",
            stepsData = "Bevestig een touw of rechte stang aan de onderste katrol en sta rechtop.|Pak de greep op schouderbreedte vast met aangespannen buikspieren.|Trek je ellebogen zijwaarts omhoog tot ze precies op schouderhoogte komen.|Laat gecontroleerd zakken zonder je schouders te laten inzakken.",
            motionType = "LATERAL_RAISE",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 25.0,
            defaultRestSeconds = 60
        ),
        ExerciseEntity(
            id = "cable_y_raise",
            name = "Cable Y-Raise",
            primaryMuscle = "SHOULDERS",
            secondaryMuscles = "BACK,CORE",
            overloadZone = "NONE",
            overloadLevel = "LOW",
            overloadWarning = "Uitstekend voor schoudergezondheid en bovenrug; kies een licht gewicht zodat je niet met je onderrug gaat zwaaien.",
            safetyTip = "Kruis de kabels voor je lichaam vanaf de onderste katrollen en hef je armen in een Y-vorm met duimen licht omhoog.",
            variationsData = "CABLE::Gekruiste lage kabels bieden de ideale weerstandslijn voor zowel zijschouder als onderste trapezius.|DUMBBELL::Borstondersteund op een schuine bank van 30°.|RESISTANCE_BAND::Lichte band als geweldige schouder-warming-up.",
            stepsData = "Stel beide katrollen laag in en pak de linkerkabel met rechts en rechterkabel met links.|Sta rechtop met licht gebogen ellebogen en gekruiste armen voor je heupen.|Hef beide armen diagonaal omhoog en naar buiten in een Y-vorm.|Pauzeer 1 seconde bovenin en laat langzaam en beheerst zakken.",
            motionType = "LATERAL_RAISE",
            defaultSets = 3,
            defaultReps = 14,
            defaultWeightKg = 7.5,
            defaultRestSeconds = 60
        ),

        // ==================== BICEPS ====================
        ExerciseEntity(
            id = "bayesian_cable_curl",
            name = "Bayesian Cable Curl",
            primaryMuscle = "BICEPS",
            secondaryMuscles = "SHOULDERS,CORE",
            overloadZone = "SHOULDERS",
            overloadLevel = "LOW",
            overloadWarning = "Zet je arm niet te ver achter je romp als je voorkant schouder gevoelig is; één kleine stap naar voren is voldoende.",
            safetyTip = "Houd je elleboog stil net achter je heup zodat de lange kop van de biceps continu onder maximale rek staat.",
            variationsData = "CABLE::Met enkele D-greep op polshoogte met rug naar het kabelstation — koning van stretch-hypertrofie.|DUMBBELL::Incline Dumbbell Curl als vrij-gewicht alternatief met vergelijkbare rek.",
            stepsData = "Stel de katrol op polshoogte in, pak de D-greep en draai met je rug naar de machine.|Zet één grote stap naar voren zodat je arm licht naar achteren op spanning staat.|Krul je onderarm gecontroleerd omhoog zonder je elleboog naar voren te trekken.|Knijp je biceps bovenin samen en zak in 2–3 seconden terug naar volle rek.",
            motionType = "BICEP_CURL",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 12.5,
            defaultRestSeconds = 60
        ),
        ExerciseEntity(
            id = "cable_reverse_curl",
            name = "Cable Reverse Curl",
            primaryMuscle = "BICEPS",
            secondaryMuscles = "CORE",
            overloadZone = "WRISTS",
            overloadLevel = "LOW",
            overloadWarning = "Houd je polsen kaarsrecht (niet naar achteren laten knikken) om overbelasting van de onderarmpezen te voorkomen.",
            safetyTip = "Gebruik een EZ-stang aan de lage katrol voor comfortabele polsstand en maximale prikkel op brachioradialis en onderarmen.",
            variationsData = "CABLE::Met EZ-stang of rechte stang op lage katrol voor constante spanning op onderarmen en brachialis.|BARBELL::EZ-bar Reverse Curl als klassiek vrij gewicht.|DUMBBELL::Gecontroleerd met bovenhandse greep om links/rechts balans te trainen.",
            stepsData = "Bevestig een EZ-stang of rechte stang aan de onderste katrol.|Pak de stang bovenhands (handpalmen omlaag) op schouderbreedte vast.|Pin je ellebogen langs je zijde en krul de stang omhoog met rechte polsen.|Laat in 2–3 seconden rustig zakken terwijl je spanning op je onderarmen houdt.",
            motionType = "BICEP_CURL",
            defaultSets = 3,
            defaultReps = 14,
            defaultWeightKg = 20.0,
            defaultRestSeconds = 60
        ),

        // ==================== TRICEPS ====================
        ExerciseEntity(
            id = "cable_tricep_kickback",
            name = "Cable Tricep Kickback",
            primaryMuscle = "TRICEPS",
            secondaryMuscles = "SHOULDERS,CORE",
            overloadZone = "ELBOWS",
            overloadLevel = "LOW",
            overloadWarning = "Zeer gewrichtsvriendelijk bij gecontroleerd gewicht; vermijd schokkerig naar achteren zwaaien met de schouder.",
            safetyTip = "Verwijder het handvat en pak direct de rubberen kabelbal vast op borsthoogte — houd je bovenarm compleet stil langs je zijde.",
            variationsData = "CABLE::Veel effectiever dan dumbbell-kickbacks dankzij constante horizontale spanning over de volle strekking.|DUMBBELL::Klassieke voorovergebogen kickback met piekspanning achterin.|RESISTANCE_BAND::Lichte thuisvariant met oplopende weerstand.",
            stepsData = "Stel een enkele katrol op heup- tot middenhoogte in en pak de kabel of D-greep vast.|Leun licht voorover met rechte rug en breng je bovenarm strak langs je flank.|Strek je elleboog volledig naar achteren tot je arm één rechte lijn vormt.|Houd de triceps-contractie 1 seconde vast en buig gecontroleerd terug tot 90°.",
            motionType = "TRICEP_PUSHDOWN",
            defaultSets = 3,
            defaultReps = 14,
            defaultWeightKg = 10.0,
            defaultRestSeconds = 60
        ),

        // ==================== BILLEN (GLUTES) ====================
        ExerciseEntity(
            id = "cable_pull_through",
            name = "Cable Pull-Through",
            primaryMuscle = "GLUTES",
            secondaryMuscles = "LEGS,BACK,CORE",
            overloadZone = "LOWER_BACK",
            overloadLevel = "LOW",
            overloadWarning = "Een van de meest onderrug-vriendelijke hip-hinge oefeningen; zorg alleen dat je bovenin je rug niet overdreven hol trekt.",
            safetyTip = "Laat het touw rustig je heupen naar achteren trekken met licht gebogen knieën en duw daarna je heupen krachtig naar voren vanuit je billen.",
            variationsData = "CABLE::Met dubbel touw op lage katrol tussen je benen door — ideale achterste-keten spanning zonder compressie op de rug.|RESISTANCE_BAND::Band Pull-Through als geweldige warming-up of thuisalternatief.|KETTLEBELL::Kettlebell Swing als explosieve vrije variant.",
            stepsData = "Bevestig een touw aan de onderste katrol en ga met je rug naar de machine staan.|Pak het touw tussen je benen door en zet twee stappen naar voren voor spanning.|Scharnier vanuit je heupen naar achteren terwijl je rug kaarsrecht blijft.|Strek je heupen krachtig naar voren en knijp je billen 1 seconde hard samen.",
            motionType = "KETTLEBELL_SWING",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 35.0,
            defaultRestSeconds = 90
        ),

        // ==================== CORE ====================
        ExerciseEntity(
            id = "cable_woodchopper",
            name = "Cable Woodchopper",
            primaryMuscle = "CORE",
            secondaryMuscles = "SHOULDERS,GLUTES",
            overloadZone = "LOWER_BACK",
            overloadLevel = "LOW",
            overloadWarning = "Alleen belastend voor de onderrug als je vanuit je lage wervelkolom draait in plaats van vanuit je heupen en borstkas.",
            safetyTip = "Houd je armen bijna gestrekt en draai je achterste voet licht mee zodat je bovenlichaam en heupen als één krachtig blok roteren.",
            variationsData = "CABLE::Hoog-naar-laag of laag-naar-hoog voor explosieve en gecontroleerde schuine buikspieren (obliques).|RESISTANCE_BAND::Directe thuisvariant hoog of laag bevestigd.|DUMBBELL::Diagonale Dumbbell Chop als vrij-gewicht alternatief.",
            stepsData = "Stel een enkele katrol hoog (of laag) in met een D-greep of touw en sta zijwaarts.|Pak de greep met beide handen en stap weg tot er spanning op de kabel staat.|Trek diagonaal voor je lichaam langs door je romp krachtig te roteren.|Rem de terugbeweging gecontroleerd af vanuit je buikspieren zonder te schokken.",
            motionType = "SEATED_ROW",
            defaultSets = 3,
            defaultReps = 12,
            defaultWeightKg = 17.5,
            defaultRestSeconds = 60
        )
    )
}
