package com.chatnote.coreui.arch

import org.junit.Assert.assertEquals
import org.junit.Test

class StatefulEventHandlerTest {
    private data class State(
        override val generalError: Int = 0,
        override val isLoading: Boolean = false
    ) : UiState

    private class Handler : StatefulEventHandler<Unit, Unit, State>(State()) {
        override suspend fun process(event: Unit, args: Any?) = Unit

        fun startLoading() = mutateState { copy(isLoading = true) }
        fun reportError() = mutateState { copy(generalError = 1) }
    }

    @Test
    fun mutateStateUsesLatestStateAndPreservesPreviousSnapshots() {
        val handler = Handler()
        val initial = handler.state.value
        handler.startLoading()
        val loading = handler.state.value
        handler.reportError()

        assertEquals(State(), initial)
        assertEquals(State(isLoading = true), loading)
        assertEquals(State(generalError = 1, isLoading = true), handler.state.value)
    }
}
