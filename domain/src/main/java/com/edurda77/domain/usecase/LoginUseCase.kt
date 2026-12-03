package com.edurda77.domain.usecase



import com.edurda77.domain.model.User
import com.edurda77.domain.repository.DataStoreRepository
import com.edurda77.domain.repository.RemoteRepository
import com.edurda77.domain.utils.DataError
import com.edurda77.domain.utils.ResultWork
import com.edurda77.domain.utils.isValidEmail


class LoginUseCase (
    private val remoteRepository: RemoteRepository,
    private val dataStoreRepository: DataStoreRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String
    ): ResultWork<User, DataError> {

        if (email.isBlank()) {
            return ResultWork.Error(DataError.EmailError.EMAIL_BLANK)
        } else if (!isValidEmail(email)) {
            return ResultWork.Error(DataError.EmailError.EMAIL_NOT_VALID)
        }
        if (password.isBlank()) return ResultWork.Error(DataError.PasswordError.PASSWORD_BLANK)




        return when (val result = remoteRepository.onLogin(
            email = email,
            password = password
        )) {
            is ResultWork.Error -> {
                if (result.error == DataError.Network.UNKNOWN)
                    ResultWork.Error(DataError.Network.UNAUTHORIZED)
                    else ResultWork.Error(result.error)

            }

            is ResultWork.Success -> {
                if (!result.data.ok) {
                    ResultWork.Error(DataError.UserError.USER_DISABLED)
                } else {
                    dataStoreRepository.setAuthorization(result.data)
                    ResultWork.Success(result.data)
                }
            }
        }

    }
}