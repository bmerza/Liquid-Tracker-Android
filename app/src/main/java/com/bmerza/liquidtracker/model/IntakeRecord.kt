package com.bmerza.liquidtracker.model

import java.util.UUID

data class IntakeRecord(
    val id: String = UUID.randomUUID().toString(),
    val amount: Double,
    val timestamp: Long = System.currentTimeMillis()
)
