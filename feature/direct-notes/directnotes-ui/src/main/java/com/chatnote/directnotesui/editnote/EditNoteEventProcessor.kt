package com.chatnote.directnotesui.editnote

import com.chatnote.coredomain.mapper.Mapper
import com.chatnote.coreui.arch.StatefulEventHandler
import com.chatnote.directnotesdomain.usecase.GetNoteByIdUseCase
import com.chatnote.directnotesdomain.usecase.UpdateNoteContentUseCase
import com.chatnote.directnotesdomain.validator.EditNoteContentValidator
import com.chatnote.directnotesui.editnote.EditNoteContract.EditNoteEvent
import com.chatnote.directnotesui.editnote.EditNoteContract.EditNoteOneTimeEvent
import com.chatnote.directnotesui.editnote.EditNoteContract.EditNoteOneTimeEvent.FailedOperation
import com.chatnote.directnotesui.editnote.EditNoteContract.EditNoteOneTimeEvent.NoteUpdated
import com.chatnote.directnotesui.editnote.EditNoteContract.EditNoteState
import javax.inject.Inject


class EditNoteStatefulEventHandler @Inject constructor(
    private val getNoteById: GetNoteByIdUseCase,
    private val updateNoteContent: UpdateNoteContentUseCase,
    private val editNoteContentValidator: EditNoteContentValidator,
    private val mapperResultErrorToErrorId: Mapper<Throwable?, Int>
) : StatefulEventHandler<
        EditNoteEvent,
        EditNoteOneTimeEvent,
        EditNoteState
        >(
    EditNoteState()
) {

    override suspend fun process(event: EditNoteEvent, args: Any?) {
        when (event) {
            is EditNoteEvent.LoadNote -> onLoadNoteEvent(noteId = event.noteId)
            is EditNoteEvent.UpdateNote -> onUpdateNoteEvent(
                noteId = event.noteId,
                content = event.updatedContent
            )

            is EditNoteEvent.GeneralError -> onGeneralError(throwable = event.throwable)
            EditNoteEvent.InputTextChanged -> onInputTextChangedEvent()
        }
    }

    private suspend fun onUpdateNoteEvent(noteId: Long, content: String) {
        editNoteContentValidator(content = content).onSuccess {
            saveEditedNote(noteId = noteId, content = content)
        }.onFailure {
            mutateState { copy(inputError = mapperResultErrorToErrorId.map(it)) }
        }
    }


    private suspend fun saveEditedNote(noteId: Long, content: String) {
        updateNoteContent(noteId = noteId, content = content).onSuccess {
            NoteUpdated.processOneTimeEvent()
        }.onFailure {
            onGeneralErrorEvent(throwable = it)
        }
    }

    private suspend fun onGeneralErrorEvent(throwable: Throwable) {
        FailedOperation(mapperResultErrorToErrorId.map(throwable))
            .processOneTimeEvent()
    }

    private fun onInputTextChangedEvent() {
        mutateState { copy(inputError = null) }
    }

    private suspend fun onLoadNoteEvent(noteId: Long) {
        mutateState { copy(isLoading = true) }
        getNoteById(noteId = noteId).onSuccess {
            mutateState { copy(isLoading = false, note = it) }
        }.onFailure {
            mutateState {
                copy(isLoading = false, inputError = mapperResultErrorToErrorId.map(from = it))
            }
        }
    }


    private suspend fun onGeneralError(throwable: Throwable) {
        FailedOperation(error = mapperResultErrorToErrorId.map(throwable))
            .processOneTimeEvent()
    }

}