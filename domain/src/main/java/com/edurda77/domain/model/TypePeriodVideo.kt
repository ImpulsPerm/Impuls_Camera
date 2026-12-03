package com.edurda77.domain.model

sealed interface TypePeriodVideo {
    data object HourAgo : TypePeriodVideo
    data object DayAgo : TypePeriodVideo
    data object ThreeDayAgo : TypePeriodVideo
    data object WeekAgo : TypePeriodVideo
    data object MonthAgo : TypePeriodVideo
    class CustomPeriod(val from: Long, val to: Long) : TypePeriodVideo
}