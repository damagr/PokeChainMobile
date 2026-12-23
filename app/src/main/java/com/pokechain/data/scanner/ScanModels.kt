package com.pokechain.data.scanner

import com.pokechain.data.models.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Resultado parcial del escáner: cada frame detectado actualiza los campos
 * que puede leer (PC en la pantalla principal, barras y PS en la Valoración,
 * peso y altura en la página del Pokémon).
 * Los campos null se conservan del estado anterior al hacer merge.
 */
data class ScanResult(
    val speciesName: String? = null,
    val dex: Int? = null,
    val cp: Int? = null,
    val hp: Int? = null,
    val heightM: Double? = null,
    val weightKg: Double? = null,
    val ivAtk: Int? = null,
    val ivDef: Int? = null,
    val ivSta: Int? = null,
    /** Solo en modo SHOWCASE: puntuación total calculada (de XXXX/1178). */
    val showcaseTotal: Int? = null,
) {
    /** % de perfección: solo con las tres barras leídas (IVs exactos). */
    val perfection: Double?
        get() = if (ivAtk != null && ivDef != null && ivSta != null)
            (ivAtk + ivDef + ivSta) / 45.0 * 100.0 else null

    /**
     * Acumula un frame nuevo. Si cambia la especie se considera un Pokémon
     * distinto y se reinicia el estado (evita mezclar datos de dos Pokémon).
     */
    fun mergeWith(new: ScanResult): ScanResult {
        val speciesChanged = new.dex != null && dex != null && new.dex != dex
        val base = if (speciesChanged) ScanResult() else this
        return base.copy(
            speciesName = new.speciesName ?: base.speciesName,
            dex = new.dex ?: base.dex,
            cp = new.cp ?: base.cp,
            hp = new.hp ?: base.hp,
            heightM = new.heightM ?: base.heightM,
            weightKg = new.weightKg ?: base.weightKg,
            ivAtk = new.ivAtk ?: base.ivAtk,
            ivDef = new.ivDef ?: base.ivDef,
            ivSta = new.ivSta ?: base.ivSta,
            showcaseTotal = new.showcaseTotal ?: base.showcaseTotal,
        )
    }
}

/** Qué calculadora alimenta el escáner: define qué muestra el chip flotante. */
enum class ScannerMode { IV, SHOWCASE }

/**
 * Etapas del flujo de escaneo:
 *  - LOOKING_POKEMON: buscando la página del Pokémon (nombre/peso/altura/PC)
 *  - POKEMON_READ: datos del Pokémon confirmados — pendiente la Valoración
 *  - IV_READ: barras confirmadas — COMPLETO (solo vigilancia de cambios)
 */
enum class ScanStage { LOOKING_POKEMON, POKEMON_READ, IV_READ }

/**
 * Agrupa filas cubiertas consecutivas en bandas (hueco máximo [maxGap]) y
 * descarta las que no alcanzan [minHeight]. Pura para tests JVM.
 */
internal fun groupBarBands(rows: List<Int>, minHeight: Int, maxGap: Int = 4): List<Pair<Int, Int>> {
    val groups = mutableListOf<Pair<Int, Int>>()
    var start = -1
    var prev = -1
    for (y in rows) {
        if (start < 0) start = y
        else if (y - prev > maxGap) {
            groups.add(start to prev)
            start = y
        }
        prev = y
    }
    if (start >= 0) groups.add(start to prev)
    return groups.filter { (a, b) -> b - a >= minHeight }
}

/** Estado compartido entre el servicio de escaneo y la UI (Calc. IV / Exhibición). */
object ScannerState {
    val isRunning = MutableStateFlow(false)
    val lastResult = MutableStateFlow<ScanResult?>(null)

    /** Etapa actual del flujo. */
    val stage = MutableStateFlow(ScanStage.LOOKING_POKEMON)

    /** El frame actual pertenece a la pantalla que espera la etapa (feedback "Leyendo…"). */
    val reading = MutableStateFlow(false)

    /** Idioma de la app en el momento de iniciar el escaneo (para el overlay). */
    @Volatile
    var language: AppLanguage = AppLanguage.ES

    /** Modo del escaneo: IV (por defecto) o SHOWCASE. Se fija al iniciar. */
    @Volatile
    var mode: ScannerMode = ScannerMode.IV

    /** Posición arrastrada del chip (sesión). */
    @Volatile
    var chipX: Int = 60

    @Volatile
    var chipY: Int = 140

    /** PokeChain en primer plano -> el chip se oculta (solo aparece sobre PoGo). */
    val appInForeground = MutableStateFlow(true)

    /** El usuario ha pulsado iniciar en el chip: el servicio procesa frames. */
    val scanningEnabled = MutableStateFlow(false)

    /**
     * Exhibiciones: la Valoración está abierta pero el peso/altura de la ficha
     * no se han leído (p. ej. ▶ pulsado con la Valoración ya abierta, donde el
     * avatar tapa las medidas). El chip pide "Vuelve a la ficha" y el flujo no
     * avanza hasta leerlas.
     */
    val needsCard = MutableStateFlow(false)

    /**
     * Formas de la especie confirmada (claves de showcase_data.json, "" = base).
     * Vacío = especie de una sola forma o sin datos; oculta el toggle del chip.
     */
    val formKeys = MutableStateFlow<List<String>>(emptyList())

    /** Índice de la forma seleccionada dentro de [formKeys]. */
    val formIndex = MutableStateFlow(0)

    /** Publica las formas; [selectedIndex] permite arrancar en la forma medida. */
    fun setForms(keys: List<String>, selectedIndex: Int = 0) {
        formKeys.value = keys
        formIndex.value = selectedIndex.coerceIn(0, (keys.size - 1).coerceAtLeast(0))
    }

    /**
     * Cicla la forma seleccionada (toggle ⇄ del chip).
     * Devuelve la clave elegida, o null si no hay más de una forma.
     */
    fun cycleForm(): String? {
        val keys = formKeys.value
        if (keys.size < 2) return null
        val next = (formIndex.value + 1) % keys.size
        formIndex.value = next
        return keys[next]
    }

    fun reset() {
        lastResult.value = null
        stage.value = ScanStage.LOOKING_POKEMON
        reading.value = false
        scanningEnabled.value = false
        needsCard.value = false
        setForms(emptyList())
    }

    /** Reinicio del flujo desde el chip (botón ↺): vuelve a buscar un Pokémon. */
    fun resetFlow() {
        reset()
    }
}