package com.example.hasiru_usiru.utils

fun calculateOxygen(girth: Float, species: String): Float {
    val factor = when (species.lowercase()) {
        "neem" -> 1.2f
        "peepal" -> 1.5f
        "honge" -> 1.1f
        else -> 1.0f
    }
    return girth * factor
}