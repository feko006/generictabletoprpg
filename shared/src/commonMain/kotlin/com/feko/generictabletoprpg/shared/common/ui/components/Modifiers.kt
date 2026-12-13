package com.feko.generictabletoprpg.shared.common.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import sh.calvin.reorderable.ReorderableCollectionItemScope

fun Modifier.draggableHandle(
    scope: ReorderableCollectionItemScope,
    hapticFeedback: HapticFeedback,
    interactionSource: MutableInteractionSource?
): Modifier = with(scope) {
    draggableHandle(
        onDragStarted = {
            hapticFeedback.performHapticFeedback(
                HapticFeedbackType.GestureThresholdActivate
            )
        },
        onDragStopped = {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureEnd)
        },
        interactionSource = interactionSource
    )
}

fun Modifier.longPressDraggableHandle(
    scope: ReorderableCollectionItemScope,
    hapticFeedback: HapticFeedback,
    interactionSource: MutableInteractionSource?
): Modifier = with(scope) {
    longPressDraggableHandle(
        onDragStarted = {
            hapticFeedback.performHapticFeedback(
                HapticFeedbackType.GestureThresholdActivate
            )
        },
        onDragStopped = {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureEnd)
        },
        interactionSource = interactionSource
    )
}

@Composable
fun Modifier.draggableEffects(
    isDragged: Boolean,
    scope: ReorderableCollectionItemScope,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
): Modifier {
    val targetElevation: Dp
    val targetScale: Float
    if (isDragged) {
        targetElevation = 16.dp
        targetScale = 1.05f
    } else {
        targetElevation = 0.dp
        targetScale = 1f
    }
    val elevation =
        animateDpAsState(targetElevation, label = "Tracked thing dragging elevation")
    val scale =
        animateFloatAsState(targetScale, label = "Tracked thing dragging scale")
    val hapticFeedback = LocalHapticFeedback.current
    return this.scale(scale.value)
        .longPressDraggableHandle(scope, hapticFeedback, interactionSource)
        .shadow(elevation.value)
}
