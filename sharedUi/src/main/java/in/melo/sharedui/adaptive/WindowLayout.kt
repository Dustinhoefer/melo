/*
 * Copyright (C) 2026 Melo Project
 *
 * Licensed under the GNU General Public License, version 3 or later.
 * You may obtain a copy of the License at
 *
 *      https://www.gnu.org/licenses/gpl-3.0.html
 */
package `in`.melo.sharedui.adaptive

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** How much width the window has: a phone; a narrow tablet or half a screen; a wide tablet or desktop window. */
enum class WidthClass {
    Compact, Medium, Expanded;

    companion object {
        fun of(width: Dp): WidthClass = when {
            width < MediumMinWidth -> Compact
            width < ExpandedMinWidth -> Medium
            else -> Expanded
        }
    }
}

/** How much height the window has: a phone on its side; most windows; a tall tablet. */
enum class HeightClass {
    Compact, Medium, Expanded;

    companion object {
        fun of(height: Dp): HeightClass = when {
            height < MediumMinHeight -> Compact
            height < ExpandedMinHeight -> Medium
            else -> Expanded
        }
    }
}

val MediumMinWidth = 600.dp
val ExpandedMinWidth = 840.dp
val MediumMinHeight = 480.dp
val ExpandedMinHeight = 900.dp

/** A fold that splits the window into a left and a right side, from [start] to [end] across. */
@Immutable
data class HingeSpan(val start: Dp, val end: Dp)

/** How a foldable is held: open flat, half open like a laptop, or half open like a book. */
enum class Posture { Flat, Tabletop, Book }

/**
 * The space Melo is drawn in: the window, not the screen. In split screen or a desktop
 * window the two differ, and a resize changes the window before the screen's configuration
 * catches up, so layout decisions read this instead of `Configuration`.
 */
@Immutable
data class WindowLayout(
    val width: Dp,
    val height: Dp,
    val widthClass: WidthClass,
    val heightClass: HeightClass,
    val hinge: HingeSpan? = null,
    val posture: Posture = Posture.Flat,
) {
    /** Little height to work with: a phone on its side. */
    val isShortAndWide: Boolean get() = heightClass == HeightClass.Compact

    /** The window is wider than it is tall: what the screen's orientation used to answer. */
    val isWide: Boolean get() = width > height
}

/** The [WindowLayout] for a window [width] by [height]. */
fun windowLayoutOf(width: Dp, height: Dp, hinge: HingeSpan? = null, posture: Posture = Posture.Flat): WindowLayout =
    WindowLayout(width, height, WidthClass.of(width), HeightClass.of(height), hinge, posture)

private val LocalWindowLayout = staticCompositionLocalOf<WindowLayout?> { null }

/**
 * The window Melo is drawn in, as measured by [ProvideWindowLayout]. Outside one it falls
 * back to the screen's configuration, so a screen shown without the provider still lays out.
 */
val currentWindowLayout: WindowLayout
    @Composable
    @ReadOnlyComposable
    get() = LocalWindowLayout.current ?: LocalConfiguration.current.let {
        windowLayoutOf(it.screenWidthDp.dp, it.screenHeightDp.dp)
    }

/** Measures the window [content] fills and provides it as [currentWindowLayout]. */
@Composable
fun ProvideWindowLayout(content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val layout = remember(maxWidth, maxHeight) { windowLayoutOf(maxWidth, maxHeight) }
        CompositionLocalProvider(LocalWindowLayout provides layout, content = content)
    }
}
