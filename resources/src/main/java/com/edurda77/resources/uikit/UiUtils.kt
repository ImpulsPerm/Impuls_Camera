package com.edurda77.resources.uikit

fun calculateCountCellsByOrientationAndSize(
    orientation: Int,
    size: Int
): Int {
    return when (orientation) {
        2 -> {
            when (size) {
                //in 1..2 -> 3
                in 1..4 -> 4
                else -> 5
            }

        }
        else -> {
            when (size) {
                in 1..2 -> 1
                in 3..6 -> 2
                else -> 3
            }
        }
    }
}