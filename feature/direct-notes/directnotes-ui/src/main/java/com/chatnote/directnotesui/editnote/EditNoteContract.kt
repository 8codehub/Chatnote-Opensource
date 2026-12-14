package com.chatnote.directnotesui.editnote

import androidx.annotation.StringRes
import com.chatnote.coreui.arch.UiEvent
import com.chatnote.coreui.arch.UiOneTimeEvent
import com.chatnote.coreui.arch.UiState
import com.chatnote.directnotesdomain.model.Note
import com.chatnote.navigation.NavigationRoute
import chatnote.coreui.R as CR

object EditNoteContract {

    // UI state
    data class EditNoteState(
        val note: Note? = null,
        override val isLoading: Boolean = false,
        @StringRes val inputError: Int? = null,
        @StringRes val title: Int? = null,
        @StringRes override val generalError: Int = CR.string.general_error
    ) : UiState

    // UI Events
    sealed class EditNoteEvent : UiEvent {
        data class LoadNote(val noteId: Long) : EditNoteEvent()
        data class UpdateNote(val noteId: Long, val updatedContent: String) : EditNoteEvent()
        data class GeneralError(val throwable: Throwable) : EditNoteEvent()

        data object InputTextChanged : EditNoteEvent()

    }

    // One-Time Events
    sealed class EditNoteOneTimeEvent : UiOneTimeEvent {
        data class ShowToast(val message: String) : EditNoteOneTimeEvent()
        data object NavigateBack : EditNoteOneTimeEvent()
        data object NoteUpdated : EditNoteOneTimeEvent()
        data class FailedOperation(@StringRes val error: Int) : EditNoteOneTimeEvent()
        data class NavigateTo(val route: NavigationRoute) : EditNoteOneTimeEvent()
    }
}
