package com.edurda77.list_camers_screen


sealed class MonitorsEvent {
    data object Refresh: MonitorsEvent()
    data object Logoff: MonitorsEvent()
    class OnSearch(val query: String) : MonitorsEvent()
    class SelectGroup(val name: String): MonitorsEvent()
    data object UpdateApp: MonitorsEvent()
    data object SetIsRow: MonitorsEvent()
    data object CloseAllGroups: MonitorsEvent()
}