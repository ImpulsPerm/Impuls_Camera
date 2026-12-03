package com.edurda77.domain.model

sealed interface Message {
    class Status(val monitorStatusMessage: MonitorStatusMessage): Message
    class UpdateMonitor(val monitorUpdateMessage: MonitorUpdateMessage): Message
    class RemoveMonitor(val monitorDeleteMessage: MonitorDeleteMessage): Message
}