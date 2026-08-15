package ru.konovaloooov.fra.presentation.ui

import java.util.Locale

internal fun formatNutrient(value: Double): String {
    if (!value.isFinite()) return "0"
    return if (value % 1.0 == 0.0) {
        value.toLong().toString()
    } else {
        String.format(Locale.getDefault(), "%.1f", value)
    }
}
