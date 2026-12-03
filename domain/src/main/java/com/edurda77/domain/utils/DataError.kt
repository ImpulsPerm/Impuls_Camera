package com.edurda77.domain.utils

sealed interface DataError : RootError {
    enum class Network: DataError {
        NO_INTERNET,
        UNAUTHORIZED,
        SERVER_ERROR,
        EMPTY_BODY,
        BAD_REQUEST,
        UNKNOWN
    }

    enum class EmailError: DataError {
        EMAIL_BLANK,
        EMAIL_NOT_VALID,
    }

    enum class PasswordError: DataError {
        PASSWORD_BLANK,
    }

    enum class NameError: DataError {
        NAME_BLANK,
    }

    enum class IniqueIdError: DataError {
        INIQUEID_BLANK,
    }

    enum class UserError: DataError {
        USER_DISABLED,
    }

    enum class  DataStore: DataError {
        ERROR_READ_DATA,
    }

    enum class  LoadFileError: DataError {
        ERROR_LOAD_FILE,
    }
}