package com.edurda77.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.edurda77.domain.model.Authorization
import com.edurda77.domain.model.SizeScreen
import com.edurda77.domain.model.User
import com.edurda77.domain.repository.DataStoreRepository
import com.edurda77.domain.utils.DATE_LAST_AUTHORIZATION
import com.edurda77.domain.utils.DataError
import com.edurda77.domain.utils.EMAIL_LABEL
import com.edurda77.domain.utils.IS_ADMIN_LABEL
import com.edurda77.domain.utils.IS_ROW_LABEL
import com.edurda77.domain.utils.KE_LABEL
import com.edurda77.domain.utils.LAST_EMAIL
import com.edurda77.domain.utils.LAST_OPENED_GROUP
import com.edurda77.domain.utils.LAST_PASSWORD
import com.edurda77.domain.utils.PASSWORD_LABEL
import com.edurda77.domain.utils.ResultWork
import com.edurda77.domain.utils.SIZE_SCREEN
import com.edurda77.domain.utils.TOKEN_LABEL
import com.edurda77.domain.utils.UID_LABEL
import com.edurda77.domain.utils.USER_OK_LABEL
import com.edurda77.domain.utils.toSizeScreen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.util.Calendar

class DataStoreRepositoryImpl(
    private val dataStore: DataStore<Preferences>
) : DataStoreRepository {
    private val defaultDate = Calendar.getInstance()

    override suspend fun setAuthorization(
        user: User
    ) {
        dataStore.edit { settings ->
            settings[FIELD_EMAIL_LABEL] = user.mail
            settings[FIELD_KE_LABEL] = user.ke
            settings[FIELD_TOKEN_LABEL] = user.authToken
            settings[FIELD_USER_OK_LABEL] = user.ok
            settings[FIELD_UID_LABEL] = user.uid
            settings[FIELD_DATE_LAST_AUTHORIZATION] = user.lastAuthorization
            settings[FIELD_PASSWORD_LABEL] = user.password
            settings[FIELD_IS_ADMIN_LABEL] = user.isAdmin
        }
    }

    override fun readAuthorization(): Flow<ResultWork<User, DataError.DataStore>> {
        defaultDate.add(Calendar.DAY_OF_MONTH, -2)
        return flow<ResultWork<User, DataError.DataStore>> {
            dataStore.data.map {
                User(
                    mail = it[FIELD_EMAIL_LABEL] ?: "",
                    ke = it[FIELD_KE_LABEL] ?: "",
                    authToken = it[FIELD_TOKEN_LABEL] ?: "",
                    ok = it[FIELD_USER_OK_LABEL] ?: false,
                    uid = it[FIELD_UID_LABEL] ?: "",
                    lastAuthorization = it[FIELD_DATE_LAST_AUTHORIZATION]
                        ?: defaultDate.timeInMillis,
                    password = it[FIELD_PASSWORD_LABEL] ?: "",
                    isAdmin = it[FIELD_IS_ADMIN_LABEL] ?: false,
                )
            }.collect { collector ->
                emit(
                    ResultWork.Success(collector)
                )
            }
        }.catch {
            emit(
                ResultWork.Error(DataError.DataStore.ERROR_READ_DATA)
            )
        }
    }

    override suspend fun readStateAuthorization(): User {
        defaultDate.add(Calendar.DAY_OF_MONTH, -2)
        val firstData = dataStore.data.first()
        return User(
            mail = firstData[FIELD_EMAIL_LABEL] ?: "",
            ke = firstData[FIELD_KE_LABEL] ?: "",
            authToken = firstData[FIELD_TOKEN_LABEL] ?: "",
            ok = firstData[FIELD_USER_OK_LABEL] ?: false,
            uid = firstData[FIELD_UID_LABEL] ?: "",
            lastAuthorization = firstData[FIELD_DATE_LAST_AUTHORIZATION]
                ?: defaultDate.timeInMillis,
            password = firstData[FIELD_PASSWORD_LABEL] ?: "",
            isAdmin = firstData[FIELD_IS_ADMIN_LABEL] ?: false,
        )
    }

    override suspend fun deleteAuthorization(): ResultWork<Unit, DataError.DataStore> {
        return try {
            dataStore.edit { settings ->
                settings.remove(FIELD_EMAIL_LABEL)
                settings.remove(FIELD_KE_LABEL)
                settings.remove(FIELD_TOKEN_LABEL)
                settings.remove(FIELD_UID_LABEL)
                settings.remove(FIELD_USER_OK_LABEL)
                settings.remove(FIELD_DATE_LAST_AUTHORIZATION)
                settings.remove(FIELD_PASSWORD_LABEL)
                settings.remove(FIELD_IS_ADMIN_LABEL)
            }
            ResultWork.Success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            ResultWork.Error(DataError.DataStore.ERROR_READ_DATA)
        }
    }

    override suspend fun setLocalAuthorization(authorization: Authorization) {
        dataStore.edit { settings ->
            settings[FIELD_LAST_EMAIL] = authorization.email
            settings[FIELD_LAST_PASSWORD] = authorization.password
        }
    }

    override fun getLocalAuthorization(): Flow<Authorization> {
        return dataStore.data.map {
            Authorization(
                email = it[FIELD_LAST_EMAIL] ?: "",
                password = it[FIELD_LAST_PASSWORD] ?: "",
            )
        }
    }

    override suspend fun setSizeScreen(sizeScreen: SizeScreen) {
        dataStore.edit { settings ->
            settings[FIELD_SIZE_SCREEN] = sizeScreen.number
        }
    }

    override fun getSizeScreen(): Flow<SizeScreen> {
        return dataStore.data.map {
            it[FIELD_SIZE_SCREEN].toSizeScreen()
        }
    }

    override suspend fun setIsRow(isRow: Boolean) {
        dataStore.edit { settings ->
            settings[FIELD_IS_ROW_LABEL] = isRow
        }
    }

    override fun getIsRow(): Flow<Boolean> {
        return dataStore.data.map {
            it[FIELD_IS_ROW_LABEL] ?: true
        }
    }

    override suspend fun setLastGroup(groupName: String) {
        dataStore.edit { settings ->
            settings[FIELD_LAST_OPENED_GROUP] = groupName
        }
    }

    override fun getLastGroup(): Flow<String> {
        return dataStore.data.map {
            it[FIELD_LAST_OPENED_GROUP] ?: ""
        }
    }

    override suspend fun removeLastGroup() {
        dataStore.edit { settings ->
            settings.remove(FIELD_LAST_OPENED_GROUP)

        }
    }


    companion object {
        val FIELD_EMAIL_LABEL = stringPreferencesKey(EMAIL_LABEL)
        val FIELD_KE_LABEL = stringPreferencesKey(KE_LABEL)
        val FIELD_TOKEN_LABEL = stringPreferencesKey(TOKEN_LABEL)
        val FIELD_UID_LABEL = stringPreferencesKey(UID_LABEL)
        val FIELD_USER_OK_LABEL = booleanPreferencesKey(USER_OK_LABEL)
        val FIELD_DATE_LAST_AUTHORIZATION = longPreferencesKey(DATE_LAST_AUTHORIZATION)
        val FIELD_PASSWORD_LABEL = stringPreferencesKey(PASSWORD_LABEL)
        val FIELD_IS_ADMIN_LABEL = booleanPreferencesKey(IS_ADMIN_LABEL)
        val FIELD_LAST_EMAIL = stringPreferencesKey(LAST_EMAIL)
        val FIELD_LAST_PASSWORD = stringPreferencesKey(LAST_PASSWORD)
        val FIELD_SIZE_SCREEN = intPreferencesKey(SIZE_SCREEN)
        val FIELD_IS_ROW_LABEL = booleanPreferencesKey(IS_ROW_LABEL)
        val FIELD_LAST_OPENED_GROUP = stringPreferencesKey(LAST_OPENED_GROUP)

    }
}