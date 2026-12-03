package com.edurda77.resources.uikit

import com.edurda77.domain.utils.DataError
import com.edurda77.domain.utils.ResultWork
import com.edurda77.resources.R


fun DataError.asUiText(): UiText {
    return when (this) {

        DataError.Network.NO_INTERNET -> UiText.StringResource(
            R.string.no_internet
        )

        DataError.Network.SERVER_ERROR -> UiText.StringResource(
            R.string.server_error
        )

        DataError.Network.UNKNOWN -> UiText.StringResource(
            R.string.unknown_error
        )

        DataError.EmailError.EMAIL_BLANK -> UiText.StringResource(
            R.string.email_empty
        )
        DataError.EmailError.EMAIL_NOT_VALID -> UiText.StringResource(
            R.string.email_unvalid
        )
        DataError.Network.UNAUTHORIZED -> UiText.StringResource(
            R.string.error_autorization
        )
        DataError.Network.EMPTY_BODY -> UiText.StringResource(
            R.string.not_data
        )
        DataError.PasswordError.PASSWORD_BLANK -> UiText.StringResource(
            R.string.password_blank
        )
        DataError.UserError.USER_DISABLED -> UiText.StringResource(
            R.string.user_disabled
        )

        DataError.IniqueIdError.INIQUEID_BLANK -> {
            UiText.StringResource(
                R.string.unique_id_is_blank
            )
        }
        DataError.NameError.NAME_BLANK -> {
            UiText.StringResource(
                R.string.name_is_blank
            )
        }
        DataError.Network.BAD_REQUEST -> {
            UiText.StringResource(
                R.string.not_unique_id
            )
        }
        DataError.DataStore.ERROR_READ_DATA -> {
            UiText.StringResource(
                R.string.read_error_data
            )
        }

        DataError.LoadFileError.ERROR_LOAD_FILE -> {
            UiText.StringResource(
                R.string.load_file_error
            )
        }
    }
}

fun ResultWork.Error<*, DataError>.asErrorUiText(): UiText {
    return error.asUiText()
}