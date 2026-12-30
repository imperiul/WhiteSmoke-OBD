package si.whitesmoke.obd.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.IntState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import si.whitesmoke.obd.platform.nanoTime

/*
 * Varčno osveževanje zaslona (FS-ELM-10): zaslon se ne riše pogosteje, kot je vidno. Branje, meritve, zgodovina in opozorila
 * tečejo neodvisno od tega – vsaka prebrana vrednost se še vedno upošteva.
 */

/** Številke na zaslonu: največ desetkrat na sekundo. */
const val SHOWN_EVERY_MS = 100L

/** Gibanje na risbah: 30 slik na sekundo namesto 60–120. */
private const val FRAME_EVERY_MS = 33L

/** Vse risbe čakajo na isti takt, zato se narišejo v isti sliki in ne vsaka v svoji. */
private suspend fun nextBeat() = delay(FRAME_EVERY_MS - (nanoTime() / 1_000_000).mod(FRAME_EVERY_MS))

/**
 * Prva vrednost takoj, nato najnovejša na skupni časovni mreži: vsi deli zaslona se osvežijo v isti sliki. Zadnja vrednost se nikoli ne
 * izgubi, ker StateFlow ob naslednjem branju vedno vrne trenutno stanje.
 */
internal fun <T> StateFlow<T>.paced(everyMs: Long, now: () -> Long = { nanoTime().toLong() / 1_000_000 }): Flow<T> = flow {
    collect { emit(it); delay(everyMs - now().mod(everyMs)) }
}

/** Podatki iz avta za prikaz: zmogljiv adapter jih pošilja pogosteje, kot jih oko vidi. */
@Composable
internal fun <T> StateFlow<T>.shown(): State<T> =
    remember(this) { paced(SHOWN_EVERY_MS) }.collectAsStateWithLifecycle(initialValue = value)

/** Sekundni utrip za grafe; miruje, ko aplikacije ni na zaslonu. */
@Composable
internal fun rememberSeconds(key: Any? = Unit): IntState {
    val tick = remember(key) { mutableIntStateOf(0) }
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(tick, owner) {
        owner.repeatOnLifecycle(Lifecycle.State.STARTED) { while (true) { delay(1_000); tick.intValue++ } }
    }
    return tick
}

/**
 * Ura za premikanje na risbah. Dokler se nič ne premika ([speed] = 0), ne zahteva nobene slike. Vrnjeno stanje se bere šele med risanjem,
 * zato se ob vsakem koraku samo na novo nariše, zaslon pa se ne sestavlja znova.
 */
@Composable
internal fun rememberPhase(speed: Float, wrap: Float, still: Float = 0f): FloatState {
    val phase = remember { mutableFloatStateOf(0f) }
    val s = rememberUpdatedState(speed)
    LaunchedEffect(Unit) {
        snapshotFlow { s.value > still }.distinctUntilChanged().collectLatest { moving ->
            var last = 0L
            while (moving) {
                withFrameNanos { now ->
                    val dt = if (last == 0L) 0f else ((now - last) / 1e9f).coerceAtMost(0.1f)
                    last = now
                    phase.floatValue = (phase.floatValue + dt * s.value) % wrap
                }
                nextBeat()
            }
        }
    }
    return phase
}

/** Mehak prehod kazalca ali napolnjenosti na novo vrednost v [ms]; ko prispe, miruje. Bere se šele med risanjem. */
@Composable
internal fun rememberGlide(target: Float, ms: Int): FloatState {
    val shown = remember { mutableFloatStateOf(target) }
    LaunchedEffect(target) {
        val from = shown.floatValue
        if (from == target) return@LaunchedEffect
        var start = 0L
        while (true) {
            val f = withFrameNanos { now ->
                if (start == 0L) start = now - FRAME_EVERY_MS * 1_000_000
                ((now - start) / (ms * 1e6f)).coerceAtMost(1f).also { shown.floatValue = from + (target - from) * FastOutSlowInEasing.transform(it) }
            }
            if (f >= 1f) break
            nextBeat()
        }
    }
    return shown
}
