package com.chatnote.directnotesui.directnoteslist

import androidx.annotation.StringRes
import com.chatnote.coreui.arch.UiEvent
import com.chatnote.coreui.arch.UiOneTimeEvent
import com.chatnote.coreui.arch.UiState
import com.chatnote.directnotesui.model.UiNote
import com.chatnote.directnotesui.model.UiNoteActionableContent
import com.chatnote.directnotesui.model.UiNoteInteraction
import com.chatnote.navigation.NavigationRoute
import chatnote.coreui.R as CR

object DirectNotesContract {

    // UI state
    data class DirectNotesState(
        val folderId: Long? = null,
        val folderName: String = "",
        val folderIconUri: String? = null,
        val notes: List<UiNote> = emptyList(),
        val emptyNotes: Boolean? = null,
        override val isLoading: Boolean = false,
        @StringRes override val generalError: Int = CR.string.general_error
    ) : UiState

    // UI Events
    sealed class DirectNotesEvent : UiEvent {
        data class LoadFolderBasicInfo(val folderId: Long) : DirectNotesEvent()
        data class LoadAllNotes(val folderId: Long) : DirectNotesEvent()
        data class AddNote(val note: String) : DirectNotesEvent()
        data class NoteLongClick(val note: UiNote) : DirectNotesEvent()
        data class NoteActionClick(val interaction: UiNoteInteraction) : DirectNotesEvent()
        data class DeleteSelectedNote(val noteId: Long) : DirectNotesEvent()
        data class GeneralError(val throwable: Throwable) : DirectNotesEvent()
    }

    // One-Time Events
    sealed class DirectNotesOneTimeEvent : UiOneTimeEvent {
        data class FailedOperation(@StringRes val error: Int) : DirectNotesOneTimeEvent()
        data object NavigateBack : DirectNotesOneTimeEvent()
        data class NavigateTo(val route: NavigationRoute) : DirectNotesOneTimeEvent()
        data class ShowActionableContentSheet(
            val noteId: Long,
            val uiNoteActionableContent: UiNoteActionableContent
        ) : DirectNotesOneTimeEvent()

        data class DeleteNote(val noteId: Long) : DirectNotesOneTimeEvent()

        data class EditNote(val noteId: Long) : DirectNotesOneTimeEvent()

    }
}
