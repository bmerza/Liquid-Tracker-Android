package com.bmerza.liquidtracker.model

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel

class LiquidViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LiquidRepository(application)
    private val appContext = application.applicationContext

    var currentIntake by mutableStateOf(repository.loadCurrentIntake())
        private set

    var dailyGoal by mutableStateOf(repository.loadDailyGoal())
        private set

    var intakeHistory by mutableStateOf(repository.loadHistory())
        private set

    var amountCounts by mutableStateOf(repository.loadAmountCounts())
        private set

    val quickAddAmounts = listOf(125.0, 250.0, 333.0, 500.0)

    fun addIntake(amount: Double) {
        currentIntake += amount
        val record = IntakeRecord(amount = amount)
        intakeHistory = intakeHistory + record
        amountCounts = amountCounts.toMutableMap().apply {
            put(amount, (get(amount) ?: 0) + 1)
        }
        persist()
        scheduleNextReminder(record.timestamp)
    }

    fun undoLastIntake() {
        val last = intakeHistory.lastOrNull() ?: return
        currentIntake = (currentIntake - last.amount).coerceAtLeast(0.0)
        val counts = amountCounts.toMutableMap()
        val currentCount = counts[last.amount] ?: 0
        if (currentCount <= 1) {
            counts.remove(last.amount)
        } else {
            counts[last.amount] = currentCount - 1
        }
        amountCounts = counts
        intakeHistory = intakeHistory.dropLast(1)
        persist()
    }

    fun resetDaily() {
        currentIntake = 0.0
        intakeHistory = emptyList()
        amountCounts = emptyMap()
        persist()
    }

    fun updateDailyGoal(goal: Double) {
        dailyGoal = goal.coerceIn(500.0, 5000.0)
        repository.saveDailyGoal(dailyGoal)
    }

    fun getProgress(): Double {
        if (dailyGoal <= 0.0) return 0.0
        return (currentIntake / dailyGoal).coerceAtMost(1.0)
    }

    fun getTotalCount(): Int = amountCounts.values.sum()

    private fun persist() {
        repository.saveCurrentIntake(currentIntake)
        repository.saveDailyGoal(dailyGoal)
        repository.saveHistory(intakeHistory)
        repository.saveAmountCounts(amountCounts)
    }

    private fun scheduleNextReminder(afterTimestamp: Long) {
        val nextReminder = afterTimestamp + 90 * 60 * 1000L
        ReminderScheduler.scheduleReminder(appContext, nextReminder)
    }
}
