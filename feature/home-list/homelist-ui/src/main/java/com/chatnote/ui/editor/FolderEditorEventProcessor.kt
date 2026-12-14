package com.chatnote.ui.editor

import androidx.annotation.StringRes
import chatnote.homelistui.R
import com.chatnote.coredomain.mapper.Mapper
import com.chatnote.coreui.arch.StatefulEventHandler
import com.chatnote.domain.usecase.AddOrUpdateFolderUseCase
import com.chatnote.domain.usecase.GetFolderByIdUseCase
import com.chatnote.domain.validator.NewFolderNameValidator
import com.chatnote.navigation.NavigationRoute
import com.chatnote.ui.editor.FolderEditorContract.FolderEditorEvent
import com.chatnote.ui.editor.FolderEditorContract.FolderEditorOneTimeEvent
import com.chatnote.ui.editor.FolderEditorContract.FolderEditorState
import com.chatnote.ui.provider.ImageUrlProvider
import javax.inject.Inject


class FolderEditorStatefulEventHandler @Inject constructor(
    private val imageUrlProvider: ImageUrlProvider,
    private val getFolderById: GetFolderByIdUseCase,
    private val addOrUpdateFolder: AddOrUpdateFolderUseCase,
    private val newFolderNameValidator: NewFolderNameValidator,
    private val mapperResultErrorToErrorId: Mapper<Throwable?, Int>
) : StatefulEventHandler<
        FolderEditorEvent,
        FolderEditorOneTimeEvent,
        FolderEditorState
        >(
    FolderEditorState()
) {

    override suspend fun process(event: FolderEditorEvent, args: Any?) {
        when (event) {
            is FolderEditorEvent.GeneralError -> onGeneralErrorEvent(throwable = event.throwable)
            is FolderEditorEvent.EditOrAddFolder -> onEditOrAddFolderEvent(
                name = event.name,
                iconUri = event.iconUri
            )

            is FolderEditorEvent.LoadFolderInitialState -> onLoadFolderInitialStateEvent(isEditMode = event.isEditMode)
            is FolderEditorEvent.LoadFolder -> onLoadFolderEvent(folderId = event.folderId)
            FolderEditorEvent.InputTextChanged -> onInputTextChangedEvent()

        }
    }

    private suspend fun onGeneralErrorEvent(throwable: Throwable) {
        FolderEditorOneTimeEvent.FailedOperation(mapperResultErrorToErrorId.map(throwable))
            .processOneTimeEvent()
    }

    private fun onInputTextChangedEvent() {
        mutateState { copy(inputError = null) }
    }

    private suspend fun onLoadFolderEvent(folderId: Long) {
        mutateState { copy(isLoading = true) }
        getFolderById(folderId = folderId)
            .onSuccess { folder ->
                mutateState {
                    copy(
                        isLoading = false,
                        folderId = folder.id,
                        folderName = folder.name,
                        folderIconUri = folder.iconUri
                    )
                }
            }
            .onFailure {
                mutateState {
                    copy(isLoading = false, inputError = mapperResultErrorToErrorId.map(from = it))
                }
            }
    }

    private suspend fun onEditOrAddFolderEvent(
        name: String,
        iconUri: String
    ) {

        mutateState { copy(inputError = null) }

        newFolderNameValidator(folderName = name)
            .onSuccess {
                handleValidFolderData(name = name, iconUri = iconUri)
            }
            .onFailure {
                handleInvalidResult(errorStringId = mapperResultErrorToErrorId.map(it))
            }

    }

    private fun onLoadFolderInitialStateEvent(isEditMode: Boolean) {
        mutateState {
            copy(
                title = if (isEditMode) R.string.edit_details else R.string.new_folder,
                isLoading = true
            )
        }
        val icons = imageUrlProvider.getAllIcons().map { "file:///android_asset/icons/$it" }
        mutateState { copy(isLoading = false, icons = icons) }
    }


    private fun handleInvalidResult(@StringRes errorStringId: Int) {
        mutateState { copy(inputError = errorStringId, isLoading = false) }
    }

    private suspend fun handleValidFolderData(name: String, iconUri: String) {

        val addOrUpdateFolderResult =
            addOrUpdateFolder(folderId = stateValue.folderId, name = name, iconUri = iconUri)
        addOrUpdateFolderResult
            .onSuccess {
                onAddOrUpdateFolderResultSuccess(id = it)
            }.onFailure {
                onAddOrUpdateFolderResultFailure(error = mapperResultErrorToErrorId.map(it))
            }

        mutateState { copy(isLoading = false) }

    }

    private suspend fun onAddOrUpdateFolderResultFailure(error: Int) {
        FolderEditorOneTimeEvent.FailedOperation(error = error).processOneTimeEvent()
    }

    private suspend fun onAddOrUpdateFolderResultSuccess(id: Long) {
        stateValue.folderId?.let {
            FolderEditorOneTimeEvent.NavigateBack.processOneTimeEvent()
        } ?: FolderEditorOneTimeEvent.NavigateTo(
            NavigationRoute.DirectNotes(
                folderId = id
            )
        ).processOneTimeEvent()

    }

}