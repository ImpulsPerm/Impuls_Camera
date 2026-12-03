package com.edurda77.resources.uikit

import com.edurda77.resources.R


fun com.edurda77.domain.model.TypePeriodVideo.asUiTextTp(): UiText {
    return when (this) {
        is com.edurda77.domain.model.TypePeriodVideo.CustomPeriod -> UiText.StringResource(R.string.custom_period)
        com.edurda77.domain.model.TypePeriodVideo.DayAgo -> UiText.StringResource(R.string.last_day)
        com.edurda77.domain.model.TypePeriodVideo.HourAgo -> UiText.StringResource(R.string.last_hour)
        com.edurda77.domain.model.TypePeriodVideo.MonthAgo -> UiText.StringResource(R.string.last_month)
        com.edurda77.domain.model.TypePeriodVideo.ThreeDayAgo -> UiText.StringResource(R.string.last_three_days)
        com.edurda77.domain.model.TypePeriodVideo.WeekAgo -> UiText.StringResource(R.string.last_week)
    }
}