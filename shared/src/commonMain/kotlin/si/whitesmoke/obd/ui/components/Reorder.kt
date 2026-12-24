package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlin.math.abs
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource

/**
 * Premikanje s pridržanim prstom (FS-DSH-17, zahteva lastnika 24. 12. 2026) za kartice in ploščice prve strani. Gib
 * spremlja vsebnik, ne kartica: kartica se med premikanjem lahko zgradi na novo, gib pa se ne prekine.
 */
class ReorderState {
    /** ključ kartice, ki jo uporabnik drži */
    var dragging by mutableStateOf<Any?>(null)
        internal set
    internal var pointer by mutableStateOf(Offset.Zero)
    internal var grab = Offset.Zero
    internal var container: LayoutCoordinates? = null
    internal val items = mutableMapOf<Any, LayoutCoordinates>()
    /** postavitev se je spremenila: odmik držane kartice se izračuna znova */
    internal var layoutTick by mutableIntStateOf(0)

    internal fun bounds(key: Any): Rect? {
        val c = container?.takeIf { it.isAttached } ?: return null
        val i = items[key]?.takeIf { it.isAttached } ?: return null
        return c.localBoundingBoxOf(i, clipBounds = false)
    }

    private var lastTop: Offset? = null

    /** le ob dejanski spremembi lege, sicer bi se izris in razporeditev klicala v krogu */
    internal fun moved(key: Any) {
        val t = bounds(key)?.topLeft
        if (t != lastTop) { lastTop = t; layoutTick++ }
    }

    internal fun keyAt(p: Offset): Any? = items.keys.firstOrNull { bounds(it)?.contains(p) == true }

    internal fun offset(key: Any): Offset {
        layoutTick
        val b = bounds(key) ?: return Offset.Zero
        return pointer - grab - b.topLeft
    }

    /** kartica, na katere mesto gre držana; null = ostane, kjer je */
    internal fun target(): Any? {
        val me = dragging ?: return null
        val b = bounds(me) ?: return null
        val t = keyAt(pointer)?.takeIf { it != me } ?: return null
        return t.takeIf { shouldSwap(b, bounds(t) ?: return null, pointer.y) }
    }

    companion object {
        /**
         * Zamenjava šele, ko bi bila držana kartica po njej res pod prstom – sicer bi nizka kartica ob visoki
         * skakala sem in tja.
         */
        fun shouldSwap(me: Rect, target: Rect, y: Float): Boolean = when {
            abs(target.top - me.top) < 4f -> true
            target.top > me.top -> y > target.bottom - me.height
            else -> y < target.top + me.height
        }
    }
}

/** [onMove] = držana kartica gre na mesto druge (med gibom), [onDrop] = prst je dvignjen, vrstni red se shrani. */
@Composable
fun rememberReorder(scroll: ScrollableState, onMove: (Any, Any) -> Unit, onDrop: () -> Unit): ReorderState {
    val state = remember { ReorderState() }
    val move by rememberUpdatedState(onMove)
    val drop by rememberUpdatedState(onDrop)
    val haptic = LocalHapticFeedback.current
    val edge = with(LocalDensity.current) { 72.dp.toPx() }
    val maxStep = with(LocalDensity.current) { 12.dp.toPx() }
    LaunchedEffect(state.dragging != null) {
        if (state.dragging == null) return@LaunchedEffect
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        try {
            var wait = 0
            while (true) {
                withFrameNanos { }
                // ob robu zaslona se seznam pomika sam
                val h = state.container?.takeIf { it.isAttached }?.size?.height?.toFloat() ?: continue
                val y = state.pointer.y
                val step = when {
                    y < edge -> -maxStep * ((edge - y) / edge).coerceIn(0f, 1f)
                    y > h - edge -> maxStep * ((y - h + edge) / edge).coerceIn(0f, 1f)
                    else -> 0f
                }
                if (step != 0f) scroll.scrollBy(step)
                // po zamenjavi počaka nekaj sličic, da so nove lege znane
                if (wait > 0) wait-- else state.target()?.let { t -> state.dragging?.let { move(it, t) }; wait = 5 }
            }
        } finally { drop() }
    }
    return state
}

/** Na vsebnik, pred pomikanjem vsebine. */
fun Modifier.reorderContainer(state: ReorderState): Modifier = this
    .onGloballyPositioned { state.container = it }
    .pointerInput(state) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val press = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
            val key = state.keyAt(press.position) ?: return@awaitEachGesture
            state.pointer = press.position
            state.grab = press.position - (state.bounds(key)?.topLeft ?: Offset.Zero)
            state.dragging = key
            try {
                while (true) {
                    // prvi prehod: gib dobi vsebnik, zato se ne sproži ne klik kartice ne pomikanje
                    val e = awaitPointerEvent(PointerEventPass.Initial)
                    val c = e.changes.firstOrNull { it.id == press.id }
                    e.changes.forEach { it.consume() }
                    if (c == null || !c.pressed) break
                    state.pointer = c.position
                }
            } finally { state.dragging = null }
        }
    }

/** Na kartico ali ploščico. [onStep] (−1 / +1) je ista možnost za bralnik zaslona, brez vlečenja. */
@Composable
fun Modifier.reorderItem(state: ReorderState, key: Any, onStep: (Int) -> Unit): Modifier {
    val held = state.dragging == key
    val back = MaterialTheme.colorScheme.surface
    val up = stringResource(R.string.move_up)
    val down = stringResource(R.string.move_down)
    val step by rememberUpdatedState(onStep)
    return this
        .semantics { customActions = listOf(CustomAccessibilityAction(up) { step(-1); true }, CustomAccessibilityAction(down) { step(1); true }) }
        .onGloballyPositioned { state.items[key] = it; if (state.dragging == key) state.moved(key) }
        .zIndex(if (held) 1f else 0f)
        .then(if (!held) Modifier else Modifier.graphicsLayer {
            val o = state.offset(key)
            translationX = o.x; translationY = o.y
            scaleX = 1.02f; scaleY = 1.02f
            shadowElevation = 10.dp.toPx()
            alpha = 0.96f
        }.drawBehind { drawRect(back) })
}

/** Prestavi [from] na mesto [to]; ostali ohranijo vrstni red. */
fun <T> List<T>.moved(from: T, to: T): List<T> {
    val i = indexOf(from); val j = indexOf(to)
    if (i < 0 || j < 0 || i == j) return this
    return toMutableList().apply { add(j, removeAt(i)) }
}

/** Prestavi [item] za eno mesto gor (−1) ali dol (+1). */
fun <T> List<T>.stepped(item: T, dir: Int): List<T> = getOrNull(indexOf(item) + dir)?.takeIf { item in this }?.let { moved(item, it) } ?: this
