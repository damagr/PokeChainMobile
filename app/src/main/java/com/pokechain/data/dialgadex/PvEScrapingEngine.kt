package com.pokechain.data.dialgadex

import android.app.Activity
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import com.pokechain.data.models.PvERankingEntry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class PvEScrapingEngine(private val activity: Activity) {

    private var webView: WebView? = null
    private var bridge: EngineBridge? = null
    private var readyDeferred: CompletableDeferred<Unit>? = null
    private val json = Json { ignoreUnknownKeys = true }

    private var lastCount: Int? = null
    private var lastResults: List<PvERankingEntry> = emptyList()

    // ponytail: per-type cache, simple map; add expiry if memory grows
    private val typeCache = mutableMapOf<String, List<PvERankingEntry>>()

    // ponytail: serialize WebView access; single JS bridge, single pending deferred
    private val mutex = Mutex()

    private class EngineBridge {
        @Volatile var pendingDeferred: CompletableDeferred<String>? = null

        @JavascriptInterface
        fun onResult(result: String) {
            pendingDeferred?.complete(result)
        }
    }

    suspend fun init() = withContext(Dispatchers.Main) {
        // If init already in progress, wait for it; if already done, return
        while (true) {
            val pending = readyDeferred ?: break
            try {
                pending.await()
                return@withContext
            } catch (e: TimeoutCancellationException) {
                throw e
            } catch (e: CancellationException) {
                // Se canceló quien inicializaba (p. ej. salió de su pantalla), no
                // nosotros: tomar el relevo en vez de heredar su cancelación
                currentCoroutineContext().ensureActive()
                if (readyDeferred === pending) readyDeferred = null
            }
        }
        val pageReady = CompletableDeferred<Unit>()
        readyDeferred = pageReady
        var wv: WebView? = null
        try {
            val b = EngineBridge()
            val deferred = CompletableDeferred<Boolean>()
            bridge = b

            wv = WebView(activity).apply {
                layoutParams = FrameLayout.LayoutParams(1, 1)
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.cacheMode = android.webkit.WebSettings.LOAD_NO_CACHE
                addJavascriptInterface(b, "Android")
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView, url: String) {
                        if (deferred.isCompleted) return
                        pollReady(view, deferred)
                    }
                }
                loadUrl("https://dialgadex.com/?strongest&t=Any")
            }
            // ponytail: attach to window, Android 16+ requires Window for WebView
            activity.window.decorView.findViewById<FrameLayout>(android.R.id.content)
                ?.addView(wv)
            withTimeout(90_000) { deferred.await() }
            // Only assign webView once the page is actually ready
            webView = wv
            pageReady.complete(Unit)
        } catch (e: Exception) {
            // Cleanup: retirar y destruir el WebView huérfano (evita apilar WebViews en reintentos)
            wv?.let { orphan ->
                try {
                    (orphan.parent as? ViewGroup)?.removeView(orphan)
                    orphan.destroy()
                } catch (_: Exception) {}
            }
            // Despertar a los awaiters concurrentes en vez de colgarlos para siempre
            pageReady.completeExceptionally(e)
            readyDeferred = null
            throw e
        }
    }

    /** Precalienta la WebView sin propagar fallos: quien pida datos ya verá el error. */
    suspend fun warmUp() {
        try {
            init()
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            android.util.Log.w("PvEScrapingEngine", "Precalentamiento fallido: ${e.message}")
        }
    }

    private fun pollReady(view: WebView, deferred: CompletableDeferred<Boolean>) {
        if (deferred.isCompleted) return
        view.evaluateJavascript("""
            (function() {
                if (typeof GetStrongestOfOneType !== 'function' ||
                    typeof jb_pkm === 'undefined' || !jb_pkm || !jb_pkm.length ||
                    !jb_fm || !jb_cm) return false;
                // dialgadex parchea jb_pkm (Pokémon anunciados) cuando ya ha cargado todos
                // sus ficheros: calcular antes da otro ranking. Si ese parche no llega,
                // a los 20 s se sigue con los datos base
                return (typeof jb_unpatch !== 'undefined' && !!jb_unpatch) || performance.now() > 20000;
            })();
        """.trimIndent()) { result ->
            if (deferred.isCompleted) return@evaluateJavascript
            if (result == "true") {
                deferred.complete(true)
            } else {
                view.postDelayed(Runnable { pollReady(view, deferred) }, 300)
            }
        }
    }

    fun getCachedResults(count: Int): List<PvERankingEntry> {
        return if (count == lastCount) lastResults else emptyList()
    }

    fun getCachedByType(type: String): List<PvERankingEntry> = typeCache[type] ?: emptyList()

    suspend fun computeByType(type: String, count: Int = 25, suboptimal: Boolean = false): List<PvERankingEntry> = withContext(Dispatchers.Main) {
        mutex.withLock {
            val cacheKey = "$type:$count:${if (suboptimal) "sub" else "std"}"
            val mode = if (suboptimal) ":sub" else ":std"
            // Reutilizar cualquier cache previo del mismo tipo+modo con suficientes
            // resultados (superset): evita fragmentar la cache por count
            val cached = typeCache.entries
                .firstOrNull { (k, v) -> k.startsWith("$type:") && k.endsWith(mode) && v.size >= count }
                ?.value
            if (cached != null && cached.isNotEmpty()) return@withLock cached.take(count)

            init()
            val view = webView ?: return@withLock emptyList()
            val b = bridge ?: return@withLock emptyList()

            val deferred = CompletableDeferred<String>()
            b.pendingDeferred = deferred

            val n = count.coerceAtMost(200)

            view.evaluateJavascript("""
            (async function() {
                try {
                    settings_type_affinity = true;
                    settings_team_size_normal = 6;
                    settings_team_size_mega = 6;
                    settings_relobbytime = 10;
                    settings_metric = "eDPS";
                    settings_pve_turns = true;
                    settings_newdps = true;
                    settings_supermega_level = 4;

                    // Clear persisted settings so the new supermega level takes effect
                    (async function() {
                        localStorage.removeItem('settings_supermega_level');
                        localStorage.removeItem('settings');
                    })();

                    var params = {
                        type: "$type", elite: true, mixed: true, offtype: false,
                        suboptimal: $suboptimal, level: 40, real_damage: false,
                        shadow: true,
                        mega: true,
                        legendary: true,
                        unreleased: true
                    };
                    var results = await GetStrongestOfOneType(params);
                    var sliced = results.slice(0, $n);
                    Android.onResult('SUCCESS:' + JSON.stringify(sliced));
                } catch(e) {
                    Android.onResult('ERROR:' + (e.message || e));
                }
            })();
        """.trimIndent(), null)

            val raw = try {
                withTimeout(120_000) { deferred.await() }
            } catch (e: TimeoutCancellationException) {
                // WebView muerta o colgada tras un init exitoso: destruir y permitir
                // re-init en la siguiente llamada (antes: timeout de 120s para siempre)
                destroy()
                readyDeferred = null
                ""
            }

            val parsed = when {
                raw == "TIMEOUT" || raw.startsWith("ERROR:") -> emptyList()
                raw.startsWith("SUCCESS:") -> parseResults(raw.removePrefix("SUCCESS:"))
                else -> parseResults(raw)
            }

            val withRanks = parsed.mapIndexed { index, entry ->
                entry.copy(originalRank = index + 1)
            }
            // No cachear vacío: un fallo transitorio de dialgadex no debe petrificarse
            if (withRanks.isNotEmpty()) typeCache[cacheKey] = withRanks
            withRanks
        }
    }

    suspend fun compute(count: Int): List<PvERankingEntry> = withContext(Dispatchers.Main) {
        mutex.withLock {
            if (count == lastCount && lastResults.isNotEmpty()) {
                return@withLock lastResults
            }
            init()
            val view = webView ?: return@withLock emptyList()
            val b = bridge ?: return@withLock emptyList()

            val deferred = CompletableDeferred<String>()
            b.pendingDeferred = deferred

            val n = count.coerceAtMost(300)

        view.evaluateJavascript("""
            (async function() {
                try {
                    settings_type_affinity = true;
                    settings_team_size_normal = 6;
                    settings_team_size_mega = 6;
                    settings_relobbytime = 10;
                    settings_metric = "eDPS";
                    settings_pve_turns = true;
                    settings_newdps = true;
                    settings_supermega_level = 4;

                    // Clear persisted settings so the new supermega level takes effect
                    (async function() {
                        localStorage.removeItem('settings_supermega_level');
                        localStorage.removeItem('settings');
                    })();

                    var params = {
                        type: "Any", elite: true, mixed: true, offtype: true,
                        suboptimal: false, level: 40, real_damage: false,
                        shadow: true,
                        mega: true,
                        legendary: true,
                        unreleased: true
                    };
                    var results = await GetStrongestOfOneType(params);
                    var sliced = results.slice(0, $n);
                    Android.onResult('SUCCESS:' + JSON.stringify(sliced));
                } catch(e) {
                    Android.onResult('ERROR:' + (e.message || e));
                }
            })();
        """.trimIndent(), null)

        val raw = try {
            withTimeout(120_000) { deferred.await() }
        } catch (e: TimeoutCancellationException) {
            // WebView muerta o colgada: destruir y permitir re-init en la siguiente llamada
            destroy()
            readyDeferred = null
            ""
        }

                val parsed = when {
            raw == "TIMEOUT" || raw.startsWith("ERROR:") -> emptyList()
            raw.startsWith("SUCCESS:") -> parseResults(raw.removePrefix("SUCCESS:"))
            else -> parseResults(raw)
        }

        lastCount = count
        lastResults = parsed
        parsed
        }
    }

    fun destroy() {
        webView?.let { (it.parent as? ViewGroup)?.removeView(it) }
        webView?.destroy()
        webView = null
    }

    private fun parseResults(jsonStr: String): List<PvERankingEntry> {
        if (jsonStr.isBlank()) return emptyList()
        val list = json.decodeFromString<List<PvERankingEntryJson>>(jsonStr)
        return list.map { it.toEntry() }
    }

    @Serializable
    private data class PvERankingEntryJson(
        val rat: Double, val dps: Double, val tdo: Double,
        val id: Int, val name: String, val form: String,
        val shadow: Boolean = false, val level: Int = 40,
        val unreleased: Boolean = false,
        @SerialName("class") val pokeClass: String? = null,
        val fm: String? = null,
        @SerialName("fm_is_elite") val fmIsElite: Boolean = false,
        @SerialName("fm_type") val fmType: String? = null,
        val cm: String? = null,
        @SerialName("cm_is_elite") val cmIsElite: Boolean = false,
        @SerialName("cm_type") val cmType: String? = null,
        val tier: String? = null, val pct: Double? = null,
    ) {
        fun toEntry() = PvERankingEntry(
            rat = rat, dps = dps, tdo = tdo,
            id = id, name = name, form = form,
            shadow = shadow, level = level,
            unreleased = unreleased,
            fm = fm, fmIsElite = fmIsElite, fmType = fmType,
            cm = cm, cmIsElite = cmIsElite, cmType = cmType,
            tier = tier, pct = pct,
        )
    }
}
