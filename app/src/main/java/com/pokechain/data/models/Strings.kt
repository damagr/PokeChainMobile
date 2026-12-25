package com.pokechain.data.models

object Strings {
    fun filters(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Filters"; AppLanguage.ES -> "Filtros" }
    fun topCount(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Results"; AppLanguage.ES -> "Mostrar" }
    fun fromRank(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "From"; AppLanguage.ES -> "Desde" }
    fun toRank(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "To"; AppLanguage.ES -> "Hasta" }
    fun topPvP(lang: AppLanguage, count: Int, league: String) = when (lang) {
        AppLanguage.EN -> "Top $count $league League — PvP"
        AppLanguage.ES -> "Top $count Liga $league — PvP"
    }
    fun topPvPRange(lang: AppLanguage, from: Int, to: Int, league: String) = when (lang) {
        AppLanguage.EN -> "Top $from–$to $league League — PvP"
        AppLanguage.ES -> "Top $from–$to Liga $league — PvP"
    }
    fun topPvE(lang: AppLanguage, count: Int) = when (lang) {
        AppLanguage.EN -> "Top $count PvE Attackers"
        AppLanguage.ES -> "Top $count Atacantes PvE"
    }
    fun topPvERange(lang: AppLanguage, from: Int, to: Int) = when (lang) {
        AppLanguage.EN -> "Top $from–$to PvE Attackers"
        AppLanguage.ES -> "Top $from–$to Atacantes PvE"
    }
    fun searchString(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Search String"; AppLanguage.ES -> "Cadena de búsqueda" }
    fun copy(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Copy"; AppLanguage.ES -> "Copiar" }
    fun copied(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Copied!"; AppLanguage.ES -> "Copiado" }
    fun close(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Close"; AppLanguage.ES -> "Cerrar" }
    fun copyError(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Copy error details"; AppLanguage.ES -> "Copiar detalles del error" }
    fun clear(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Clear"; AppLanguage.ES -> "Borrar" }
    fun expand(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Expand"; AppLanguage.ES -> "Desplegar" }
    fun collapse(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Collapse"; AppLanguage.ES -> "Plegar" }
    fun loadFailed(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Couldn't load the data. Check your connection and try again."
        AppLanguage.ES -> "No se pudieron cargar los datos. Revisa tu conexión e inténtalo de nuevo."
    }
    fun shadowOnly(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Shadow only"; AppLanguage.ES -> "Solo oscuros" }
    fun advancedChainPrefix(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Advanced"; AppLanguage.ES -> "Cadena" }
    fun advancedChainSuffix(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Chain"; AppLanguage.ES -> "Avanzada" }
    fun versions(lang: AppLanguage, current: String, latest: String) = when (lang) {
        AppLanguage.EN -> "Current: v$current\nLatest: v$latest"
        AppLanguage.ES -> "Actual: v$current\nNueva: v$latest"
    }
    fun maxDamage(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Max Damage"; AppLanguage.ES -> "Daño Max" }
    fun example(lang: AppLanguage, value: String) = when (lang) { AppLanguage.EN -> "e.g. $value"; AppLanguage.ES -> "p. ej. $value" }
    fun continueLabel(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Continue"; AppLanguage.ES -> "Continuar" }
    fun cancel(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Cancel"; AppLanguage.ES -> "Cancelar" }
    fun scannerTitle(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Live scanner"; AppLanguage.ES -> "Escáner en vivo" }
    fun scannerExplanation(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "A floating chip reads your Pokémon GO screen and shows the result ready to copy.\n\nIt needs permission to display over other apps. Allow it for PokeChain in the next screen, come back and tap the scan icon again."
        AppLanguage.ES -> "Un chip flotante lee la pantalla de Pokémon GO y muestra el resultado listo para copiar.\n\nNecesita permiso para mostrarse sobre otras apps. Actívalo para PokeChain en la pantalla siguiente, vuelve y toca otra vez el icono de escanear."
    }
    fun xlCandy(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "XL Candy"; AppLanguage.ES -> "Caramelos XL" }
    fun eliteMove(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Elite Move"; AppLanguage.ES -> "Mov. Élite" }
    fun cleanTab(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Clean"; AppLanguage.ES -> "Limpiar" }
    fun chainSection(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Chain"; AppLanguage.ES -> "Cadena" }
    fun typesSection(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Pokédex"; AppLanguage.ES -> "Pokédex" }
    fun typeRankingSection(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Type Top"; AppLanguage.ES -> "Top por Tipo" }
    fun typeRankingGlobal(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Global"; AppLanguage.ES -> "Global" }
    fun typeRankingTier(lang: AppLanguage, tier: String) = when (lang) { AppLanguage.EN -> "Tier $tier"; AppLanguage.ES -> "Grada $tier" }
    fun resistantTo(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Resistant to"; AppLanguage.ES -> "Resistente a" }
    fun weakTo(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Weak to"; AppLanguage.ES -> "Débil contra" }
    fun back(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Back"; AppLanguage.ES -> "Atrás" }
    fun unreleased(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Unreleased"; AppLanguage.ES -> "Inédito" }
    fun legendary(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Legendary"; AppLanguage.ES -> "Legendario" }
    fun megaPrimal(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Mega/Primal"; AppLanguage.ES -> "Mega/Primigenio" }
    fun casualShadow(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Shadow (casual player)"; AppLanguage.ES -> "Oscuro (jugador casual)" }
    fun tagShadow(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Shadow"; AppLanguage.ES -> "Oscuro" }
    fun tagElite(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Elite"; AppLanguage.ES -> "Élite" }
    fun tagXL(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "XL"; AppLanguage.ES -> "XL" }
    fun tagMega(lang: AppLanguage) = "Mega"
    fun tagPrimal(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Primal"; AppLanguage.ES -> "Primigenio" }
    fun maxCount(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Max 300"; AppLanguage.ES -> "Máx. 300" }
    fun enterPositiveCount(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Enter a number from 1 to 300"
        AppLanguage.ES -> "Introduce un número del 1 al 300"
    }
    fun enterPositiveRange(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Enter a valid range (From < To, max 300)"
        AppLanguage.ES -> "Introduce un rango válido (Desde < Hasta, máx 300)"
    }
    fun advancedModeOn(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Advanced mode ON"
        AppLanguage.ES -> "Modo avanzado activado"
    }
    fun advancedModeOff(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Advanced mode OFF"
        AppLanguage.ES -> "Modo avanzado desactivado"
    }
    fun newVersionAvailable(lang: AppLanguage, latest: String) = when (lang) {
        AppLanguage.EN -> "New version $latest available!"
        AppLanguage.ES -> "¡Nueva versión $latest disponible!"
    }
    fun download(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Download"; AppLanguage.ES -> "Descargar" }
    fun later(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Later"; AppLanguage.ES -> "Más tarde" }
    fun updateLink(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Open releases page to download the new version."
        AppLanguage.ES -> "Abre la página de versiones para descargar la nueva versión."
    }
    fun downloading(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Downloading..."; AppLanguage.ES -> "Descargando..." }
    fun updateFailed(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Download failed"; AppLanguage.ES -> "Fallo al descargar" }

    private val leagueNames: Map<PvPLeague, Pair<String, String>> = mapOf(
        PvPLeague.GREAT to ("Great" to "Super"),
        PvPLeague.ULTRA to ("Ultra" to "Ultra"),
        PvPLeague.MASTER to ("Master" to "Master"),
        PvPLeague.SUNSHINE to ("Sunshine" to "Luz Solar"),
        PvPLeague.CATCH to ("Catch" to "Captura"),
        PvPLeague.COLOR to ("Color" to "Color"),
        PvPLeague.ELEMENT to ("Element" to "Elemental"),
        PvPLeague.EVOLUTION to ("Evolution" to "Evolución"),
        PvPLeague.FANTASY to ("Fantasy" to "Fantasía"),
        PvPLeague.ULTRA_FANTASY to ("Ultra Fantasy" to "Ultra Fantasía"),
        PvPLeague.FIGHTING to ("Fighting" to "Lucha"),
        PvPLeague.FLYING to ("Flying" to "Volador"),
        PvPLeague.FOSSIL to ("Fossil" to "Fósil"),
        PvPLeague.HALLOWEEN to ("Halloween" to "Halloween"),
        PvPLeague.ULTRA_HALLOWEEN to ("Ultra Halloween" to "Ultra Halloween"),
        PvPLeague.HISUI to ("Hisui" to "Hisui"),
        PvPLeague.JUNGLE to ("Jungle" to "Jungla"),
        PvPLeague.KANTO to ("Kanto" to "Kanto"),
        PvPLeague.LOVE to ("Love" to "Amor"),
        PvPLeague.MOUNTAIN to ("Mountain" to "Montaña"),
        PvPLeague.PREMIER to ("Premier" to "Premier"),
        PvPLeague.ULTRA_PREMIER to ("Ultra Premier" to "Ultra Premier"),
        PvPLeague.PSYCHIC to ("Psychic" to "Psíquico"),
        PvPLeague.REMIX to ("Remix" to "Remix"),
        PvPLeague.ULTRA_REMIX to ("Ultra Remix" to "Ultra Remix"),
        PvPLeague.RETRO to ("Retro" to "Retro"),
        PvPLeague.SPRING to ("Spring" to "Primavera"),
        PvPLeague.SUMMER to ("Summer" to "Verano"),
        PvPLeague.ULTRA_SUMMER to ("Ultra Summer" to "Ultra Verano"),
        PvPLeague.WEATHER to ("Weather" to "Clima"),
        PvPLeague.ULTRA_WEATHER to ("Ultra Weather" to "Ultra Clima"),
        PvPLeague.WILLPOWER to ("Willpower" to "Voluntad"),
    )

    fun leagueName(league: PvPLeague, lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> leagueNames[league]!!.first
        AppLanguage.ES -> leagueNames[league]!!.second
    }

    fun errorTitle(screen: String, lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "$screen Error"
        AppLanguage.ES -> "Error $screen"
    }

    val pvpProgress: List<Pair<Float, AppLanguage.() -> String>> = listOf(
        0.1f to { when (this) { AppLanguage.EN -> "Downloading PvPoke..."; AppLanguage.ES -> "Descargando datos de PvPoke..." } },
        0.3f to { when (this) { AppLanguage.EN -> "Downloading rankings..."; AppLanguage.ES -> "Descargando rankings..." } },
        0.5f to { when (this) { AppLanguage.EN -> "Processing rankings..."; AppLanguage.ES -> "Procesando rankings..." } },
        0.7f to { when (this) { AppLanguage.EN -> "Resolving base forms..."; AppLanguage.ES -> "Resolviendo formas base..." } },
        0.9f to { when (this) { AppLanguage.EN -> "Generating search string..."; AppLanguage.ES -> "Generando cadena de búsqueda..." } },
        1.0f to { when (this) { AppLanguage.EN -> "Complete"; AppLanguage.ES -> "Completado" } },
    )

    // ── IV Calculator ──────────────────────────────────────────────
    fun ivCalculator(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "IV Calculator"; AppLanguage.ES -> "Calculadora IV" }
    fun ivCpLabel(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "CP (Combat Points)"; AppLanguage.ES -> "PC (Puntos de Combate)" }
    fun ivAtkLabel(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "ATK IV"; AppLanguage.ES -> "IV Ataque" }
    fun ivDefLabel(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "DEF IV"; AppLanguage.ES -> "IV Defensa" }
    fun ivHpLabel(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "HP IV"; AppLanguage.ES -> "IV Salud" }
    fun ivCalculate(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Calculate"; AppLanguage.ES -> "Calcular" }
    // ── Escáner IV (lectura de pantalla) ──────────────────────────
    fun ivScanStartShowcase(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Scan"; AppLanguage.ES -> "Escanear" }
    // Hints cortos: van en el chip flotante de ancho fijo (una línea)
    fun ivScanHint(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Open the card"
        AppLanguage.ES -> "Abre la ficha"
    }
    fun ivScanCopy(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Copy"; AppLanguage.ES -> "Copiar" }
    fun ivScanHintShowcase(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Open the card"
        AppLanguage.ES -> "Abre la ficha"
    }
    fun ivScanOpenAppraisal(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Open the Appraisal"
        AppLanguage.ES -> "Abre la Valoración"
    }
    fun ivScanReading(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Reading…"
        AppLanguage.ES -> "Leyendo…"
    }
    fun ivScanBackToCard(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Go back to the card"
        AppLanguage.ES -> "Vuelve a la ficha"
    }
    fun ivPerfection(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "IV Perfection"; AppLanguage.ES -> "Perfección IV" }
    fun ivNoResults(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "No level found with these values. Check CP and IVs."
        AppLanguage.ES -> "No se encontró nivel con esos valores. Revisa PC e IVs."
    }
    fun ivInsertValid(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Enter valid values (IVs 0–15, CP ≥ 10)"
        AppLanguage.ES -> "Introduce valores válidos (IVs 0–15, PC ≥ 10)"
    }
    fun ivSelectFirst(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Select a Pokémon first"
        AppLanguage.ES -> "Selecciona un Pokémon primero"
    }
    fun ivCheckStats(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Level, projection and cost"
        AppLanguage.ES -> "Nivel, proyección y coste"
    }
    // ── CP Projection ─────────────────────────────────────────────
    fun ivProjectedCp(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "CP"; AppLanguage.ES -> "PC" }
    fun ivProjectedHp(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "HP"; AppLanguage.ES -> "PS" }
    fun ivShadowCostTitle(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Shadow costs"
        AppLanguage.ES -> "Costes Oscuro"
    }
    fun ivDust(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Dust"; AppLanguage.ES -> "Polvo" }
    fun ivCandyLabel(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Candy"; AppLanguage.ES -> "Caramelos" }
    fun ivXlCandyLabel(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "XL Candy"; AppLanguage.ES -> "Caram. XL" }

    // ── Showcase Calculator ─────────────────────────────────────────
    fun showcaseSection(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Showcase"; AppLanguage.ES -> "Exhibición" }
    fun showcaseSubtitle(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Score PokéStop Showcases"
        AppLanguage.ES -> "Puntos por altura, peso e IVs"
    }
    fun showcaseHeight(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Height (m)"; AppLanguage.ES -> "Altura (m)" }
    fun showcaseWeight(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Weight (kg)"; AppLanguage.ES -> "Peso (kg)" }
    fun showcaseIvsOptional(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "IVs (optional)"; AppLanguage.ES -> "IVs (opcional)" }
    fun showcaseMax(lang: AppLanguage) = "/ 1178"
    fun showcaseBreakdown(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Breakdown"; AppLanguage.ES -> "Desglose" }
    fun showcaseIvLabel(lang: AppLanguage) = "IVs"
    fun showcaseXxlBonus(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "XXL Bonus"; AppLanguage.ES -> "Bonus XXL" }
    fun showcaseRatio(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "× base height"; AppLanguage.ES -> "× altura base" }
    fun showcaseNoData(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "No size data for this Pokémon"
        AppLanguage.ES -> "Sin datos de tamaño para este Pokémon"
    }
    fun showcaseTrophy(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Trophy class — near the cap"; AppLanguage.ES -> "Clase trofeo — casi imbatible" }
    fun showcaseExcellent(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Excellent — wins most showcases"; AppLanguage.ES -> "Excelente — gana la mayoría" }
    fun showcaseGood(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Good — competitive"; AppLanguage.ES -> "Bueno — competitivo" }
    fun showcaseBelow(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Below par — XXL height wins"; AppLanguage.ES -> "Por debajo — la altura XXL gana" }
    fun showcasePrompt(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Pick a Pokémon and enter its height & weight to score it."
        AppLanguage.ES -> "Elige un Pokémon e introduce altura y peso para puntuarlo."
    }
    fun showcaseBase(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Base"; AppLanguage.ES -> "Base" }
    fun showcaseMaxSize(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Max"; AppLanguage.ES -> "Máx." }
    fun showcaseXxlFrom(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "XXL from"; AppLanguage.ES -> "XXL desde" }
    fun showcaseAlwaysXxl(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Super Size is always XXL"
        AppLanguage.ES -> "Tamaño extragrande es siempre XXL"
    }
    fun showcaseSizeLocked(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Size-locked form (size is the form)"
        AppLanguage.ES -> "Forma por tamaño (el tamaño es la forma)"
    }
    fun showcaseCapped(lang: AppLanguage, maxH: Double, maxW: Double) = when (lang) {
        AppLanguage.EN -> "Input above this species' maximum (%.2f m / %.1f kg) — scored at the cap."
        AppLanguage.ES -> "Valor por encima del máximo de la especie (%.2f m / %.1f kg) — puntuado en el límite."
    }.format(maxH, maxW)
    fun showcaseFormName(lang: AppLanguage, key: String): String = when (key) {
        "" -> "Normal"
        "small" -> if (lang == AppLanguage.EN) "Small" else "Pequeño"
        "average" -> if (lang == AppLanguage.EN) "Average" else "Mediano"
        "large" -> if (lang == AppLanguage.EN) "Large" else "Grande"
        "super" -> if (lang == AppLanguage.EN) "Super Size" else "Tamaño extragrande"
        "10" -> if (lang == AppLanguage.EN) "10% Forme" else "Forma 10%"
        "50" -> if (lang == AppLanguage.EN) "50% Forme" else "Forma 50%"
        "alolan" -> if (lang == AppLanguage.EN) "Alolan" else "Alola"
        "galarian" -> if (lang == AppLanguage.EN) "Galarian" else "Galar"
        "hisuian" -> if (lang == AppLanguage.EN) "Hisuian" else "Hisui"
        "paldean" -> if (lang == AppLanguage.EN) "Paldean" else "Paldea"
        "mega" -> "Mega"
        "mega-x" -> "Mega X"
        "mega-y" -> "Mega Y"
        else -> key.split('-', '_').joinToString(" ") { part ->
            part.replaceFirstChar { c -> c.uppercaseChar().toString() }
        }
    }

    // ── Pokédex PvP / PvE ───────────────────────────────────────
    fun pvpLoading(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Loading leagues…"; AppLanguage.ES -> "Cargando ligas…" }
    fun pveNormal(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Normal"; AppLanguage.ES -> "Normal" }
    fun pveShadow(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Shadow"; AppLanguage.ES -> "Oscuro" }
    fun pveOutOfClass(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Out of ranking"; AppLanguage.ES -> "Fuera de la clasificación" }
    fun pveLoading(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Loading PvE…"; AppLanguage.ES -> "Cargando PvE…" }
    fun chainNoMatches(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "No Pokémon match these filters. Try more results or fewer filters."
        AppLanguage.ES -> "Ningún Pokémon cumple estos filtros. Prueba con más resultados o menos filtros."
    }
    fun retry(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Retry"; AppLanguage.ES -> "Reintentar" }

    // ── Pokédex type ranking ───────────────────────────────────
    fun pveTypeOutOfRanking(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Not in type top 25"
        AppLanguage.ES -> "Fuera del top 25 del tipo"
    }
    // ── Supermega charged attacks (PvE cards) ──────────────────
    fun pveMega4(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Mega level 4"; AppLanguage.ES -> "Mega nivel 4" }

    // ── Max Ranking (Max Battles) ──────────────────────────────
    fun maxRankingSection(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Max Top"; AppLanguage.ES -> "Top por Max" }
    fun maxRankingSubtitle(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Dynamax & Gigantamax"; AppLanguage.ES -> "Dinamax y Gigamax" }
    fun maxRankingPickType(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Pick a type…"; AppLanguage.ES -> "Elige un tipo…" }
    fun maxRankingLoading(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Loading Max Battles…"; AppLanguage.ES -> "Cargando Combates Max…" }
    fun maxRankingNoData(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Couldn't load data. Please try again."
        AppLanguage.ES -> "No se pudieron cargar datos. Inténtalo de nuevo."
    }
    fun maxRankingNoConnection(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "Can't reach the data source. Check your connection, VPN or private DNS."
        AppLanguage.ES -> "No se puede contactar con la fuente de datos. Revisa tu conexión, VPN o DNS privado."
    }
    fun maxRankingCancel(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Cancel"; AppLanguage.ES -> "Cancelar" }
    fun noConnection(lang: AppLanguage) = when (lang) {
        AppLanguage.EN -> "No connection. Check your network, VPN or private DNS."
        AppLanguage.ES -> "Sin conexión. Revisa tu red, VPN o DNS privado."
    }

    val pveProgress: List<Pair<Float, AppLanguage.() -> String>> = listOf(
        0.1f to { when (this) { AppLanguage.EN -> "Downloading game data..."; AppLanguage.ES -> "Descargando datos del juego..." } },
        0.3f to { when (this) { AppLanguage.EN -> "Initializing PvE calculator..."; AppLanguage.ES -> "Inicializando calculadora PvE..." } },
        0.5f to { when (this) { AppLanguage.EN -> "Downloading game master..."; AppLanguage.ES -> "Descargando game master..." } },
        0.7f to { when (this) { AppLanguage.EN -> "Resolving base forms..."; AppLanguage.ES -> "Resolviendo formas base..." } },
        0.9f to { when (this) { AppLanguage.EN -> "Generating search string..."; AppLanguage.ES -> "Generando cadena de búsqueda..." } },
        1.0f to { when (this) { AppLanguage.EN -> "Complete"; AppLanguage.ES -> "Completado" } },
    )

    // ── Rediseño 2.0 ──────────────────────────────────────────────
    fun settings(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Settings"; AppLanguage.ES -> "Ajustes" }
    fun languageLabel(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Language"; AppLanguage.ES -> "Idioma" }
    fun versionLabel(lang: AppLanguage, version: String) = when (lang) { AppLanguage.EN -> "Version $version"; AppLanguage.ES -> "Versión $version" }
    fun searchAPokemon(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Search a Pokémon"; AppLanguage.ES -> "Buscar un Pokémon" }
    fun searchAnother(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Search another Pokémon"; AppLanguage.ES -> "Buscar otro Pokémon" }
    fun loadingPokemon(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Downloading Pokémon data…"; AppLanguage.ES -> "Descargando datos de Pokémon…" }
    fun noPokemonFound(lang: AppLanguage, query: String) = when (lang) { AppLanguage.EN -> "No Pokémon matches “$query”"; AppLanguage.ES -> "Ningún Pokémon coincide con «$query»" }
    fun homeChain(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Generate search string"; AppLanguage.ES -> "Generar cadena" }
    fun homeChainSubtitle(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "PvP, PvE or cleanup, ready to paste in the game"; AppLanguage.ES -> "PvP, PvE o limpieza, lista para pegar en el juego" }
    fun rankings(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Rankings"; AppLanguage.ES -> "Rankings" }
    fun calculators(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Calculators"; AppLanguage.ES -> "Calculadoras" }
    fun typeRankingSubtitle(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Best attackers"; AppLanguage.ES -> "Mejores atacantes" }
    fun chainCount(lang: AppLanguage, count: Int) = when (lang) { AppLanguage.EN -> "$count Pokémon in your search string"; AppLanguage.ES -> "$count Pokémon en tu cadena" }
    fun characters(lang: AppLanguage, count: Int) = when (lang) { AppLanguage.EN -> "$count characters"; AppLanguage.ES -> "$count caracteres" }
    fun copyChain(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Copy search string"; AppLanguage.ES -> "Copiar cadena" }
    fun copyValue(lang: AppLanguage, value: String) = when (lang) { AppLanguage.EN -> "Copy “$value”"; AppLanguage.ES -> "Copiar «$value»" }
    fun cleanTitle(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Hide what you want to keep"; AppLanguage.ES -> "Oculta lo que quieres conservar" }
    fun cleanSubtitle(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Whatever you pick won’t show up in the search, so you can clean up the rest."; AppLanguage.ES -> "Lo que marques no saldrá en la búsqueda, y podrás limpiar el resto." }
    fun selectAll(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Select all"; AppLanguage.ES -> "Marcar todo" }
    fun selectNone(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Clear all"; AppLanguage.ES -> "Desmarcar todo" }
    fun typesTab(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Types"; AppLanguage.ES -> "Tipos" }
    fun leagueOrCup(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "League or cup"; AppLanguage.ES -> "Liga o copa" }
    fun pvpOutOfTop(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Outside the top 100 in every league and cup"; AppLanguage.ES -> "Fuera del top 100 en todas las ligas y copas" }
    fun pveGlobal(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Global (Top 300)"; AppLanguage.ES -> "Global (Top 300)" }
    fun none(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "None"; AppLanguage.ES -> "Ninguno" }
    fun percent(lang: AppLanguage, value: Int) = when (lang) { AppLanguage.EN -> "$value%"; AppLanguage.ES -> "$value %" }
    fun withCp(lang: AppLanguage, name: String, cp: String) = when (lang) { AppLanguage.EN -> "$name, CP $cp"; AppLanguage.ES -> "$name, PC $cp" }
    fun levelAndHp(lang: AppLanguage, level: String, hp: Int) = when (lang) { AppLanguage.EN -> "Level $level, $hp HP"; AppLanguage.ES -> "Nivel $level, $hp PS" }
    fun severalLevels(lang: AppLanguage, levels: String) = when (lang) { AppLanguage.EN -> "Possible levels: $levels"; AppLanguage.ES -> "Niveles posibles: $levels" }
    fun editData(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Edit data"; AppLanguage.ES -> "Editar datos" }
    fun raiseToLevel(lang: AppLanguage, level: String) = when (lang) { AppLanguage.EN -> "Power up to level $level"; AppLanguage.ES -> "Subir al nivel $level" }
    fun attack(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Attack"; AppLanguage.ES -> "Ataque" }
    fun defense(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "Defense"; AppLanguage.ES -> "Defensa" }
    fun stamina(lang: AppLanguage) = when (lang) { AppLanguage.EN -> "HP"; AppLanguage.ES -> "Salud" }
}
