package com.edurda77.list_camers_screen

import com.edurda77.domain.model.Monitor
import com.edurda77.domain.model.User
import com.edurda77.domain.utils.filterGroupedMonitors
import com.edurda77.download_install.model.LastVersionApp
import com.edurda77.resources.uikit.UiText


data class MonitorsState(
    val message : UiText? = null,
    val isLoading: Boolean = false,
    val baseMonitors: Map<String, List<Monitor>> = emptyMap(),
    val user: User? = null,
    val query: String = "",
    val enableUpdate: Boolean = false,
    val currentVersion: String? = null,
    val isUpdating: Boolean = false,
    val percentUpdate: Int = 0,
    val release: LastVersionApp? = null,
    val isRow: Boolean = true,
    val lastGroupName: String = "",
) {
    val monitors = filterGroupedMonitors(
        monitors = baseMonitors,
        query = query
    )
}
