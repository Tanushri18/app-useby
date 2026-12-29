package io.github.tanushri18.useby.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class Urgency { NOW, SOON, LATER }

fun PantryItem.daysLeft(today: LocalDate): Int = ChronoUnit.DAYS.between(today, useBy).toInt()

fun urgencyOf(daysLeft: Int): Urgency = when {
    daysLeft <= 1 -> Urgency.NOW
    daysLeft <= 7 -> Urgency.SOON
    else -> Urgency.LATER
}

/** Splits items into the shelf (expired or within a week) and everything else, keeping their order. */
fun List<PantryItem>.splitByShelf(today: LocalDate): Pair<List<PantryItem>, List<PantryItem>> =
    partition { urgencyOf(it.daysLeft(today)) != Urgency.LATER }

fun List<PantryItem>.matching(query: String, location: StorageLocation?): List<PantryItem> =
    filter { (location == null || it.location == location) && it.name.contains(query.trim(), ignoreCase = true) }
