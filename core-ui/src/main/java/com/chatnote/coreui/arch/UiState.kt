package com.chatnote.coreui.arch

/**
 * Immutable UI state exposed by a screen. Implementations are `data class`es
 * and are updated through `copy(...)` inside [StatefulEventHandler.mutateState].
 */
interface UiState {
    val generalError: Int
    val isLoading: Boolean
}
