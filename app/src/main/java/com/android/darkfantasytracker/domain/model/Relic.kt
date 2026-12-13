package com.android.darkfantasytracker.domain.model

data class Relic(
    val id: String,
    val isPurchased: Boolean,
    val purchaseCount: Int = 0
)
