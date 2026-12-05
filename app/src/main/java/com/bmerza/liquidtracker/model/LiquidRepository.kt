package com.bmerza.liquidtracker.model

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class LiquidRepository(context: Context) {
    private val prefs = context.getSharedPreferences("liquid_tracker_prefs", Context.MODE_PRIVATE)

    fun loadCurrentIntake(): Double =
        prefs.getFloat(KEY_CURRENT_INTAKE, 0f).toDouble()

    fun saveCurrentIntake(value: Double) {
        prefs.edit().putFloat(KEY_CURRENT_INTAKE, value.toFloat()).apply()
    }

    fun loadDailyGoal(): Double {
        val value = prefs.getFloat(KEY_DAILY_GOAL, 2500f).toDouble()
        return if (value == 0.0) 2500.0 else value
    }

    fun saveDailyGoal(value: Double) {
        prefs.edit().putFloat(KEY_DAILY_GOAL, value.toFloat()).apply()
    }

    fun loadHistory(): List<IntakeRecord> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                IntakeRecord(
                    id = obj.optString("id"),
                    amount = obj.optDouble("amount"),
                    timestamp = obj.optLong("timestamp")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveHistory(history: List<IntakeRecord>) {
        val arr = JSONArray()
        history.forEach { record ->
            arr.put(
                JSONObject().apply {
                    put("id", record.id)
                    put("amount", record.amount)
                    put("timestamp", record.timestamp)
                }
            )
        }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    fun loadAmountCounts(): Map<Double, Int> {
        val raw = prefs.getString(KEY_AMOUNT_COUNTS, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val result = mutableMapOf<Double, Int>()
            obj.keys().forEach { key ->
                key.toDoubleOrNull()?.let { amount ->
                    result[amount] = obj.optInt(key, 0)
                }
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveAmountCounts(counts: Map<Double, Int>) {
        val obj = JSONObject()
        counts.forEach { (amount, count) ->
            obj.put(amount.toString(), count)
        }
        prefs.edit().putString(KEY_AMOUNT_COUNTS, obj.toString()).apply()
    }

    companion object {
        private const val KEY_CURRENT_INTAKE = "currentIntake"
        private const val KEY_DAILY_GOAL = "dailyGoal"
        private const val KEY_HISTORY = "intakeHistory"
        private const val KEY_AMOUNT_COUNTS = "amountCounts"
    }
}
