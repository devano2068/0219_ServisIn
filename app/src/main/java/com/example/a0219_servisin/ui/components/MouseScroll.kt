package com.example.a0219_servisin.ui.components

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.launch

/**
 * Modifier bantuan untuk mendukung scroll menggunakan Mouse Wheel dan Touchpad pada Compose Android.
 */
fun Modifier.supportMouseScroll(state: ScrollableState): Modifier = composed {
    val coroutineScope = rememberCoroutineScope()
    this.pointerInput(state) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                if (event.type == PointerEventType.Scroll) {
                    val scrollDelta = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                    if (scrollDelta != 0f) {
                        coroutineScope.launch {
                            state.scrollBy(scrollDelta * 80f)
                        }
                    }
                }
            }
        }
    }
}
