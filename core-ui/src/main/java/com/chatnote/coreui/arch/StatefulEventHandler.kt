package com.chatnote.coreui.arch

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

abstract class StatefulEventHandler<E, O, S : UiState>(
    initialState: S
) {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()
    val stateValue: S get() = _state.value

    private val _uiEvent = Channel<O>(Channel.UNLIMITED)
    val uiEvent: Flow<O> = _uiEvent.receiveAsFlow()

    abstract suspend fun process(event: E, args: Any? = null)

    protected fun mutateState(reducer: S.() -> S) {
        _state.update(reducer)
    }

    protected suspend fun O.processOneTimeEvent() {
        _uiEvent.send(this)
    }
}
