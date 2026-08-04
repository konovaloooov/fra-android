package ru.konovaloooov.fra.domain.model

data class DailySummary(
    val target: Nutrients,
    val consumed: Nutrients,
    val remaining: Nutrients,
)
