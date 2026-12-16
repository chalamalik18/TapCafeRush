package xyz.tapcaferush.jglsrc.data

import android.content.Context
import kotlin.random.Random
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import xyz.tapcaferush.jglsrc.game.CafeLevel
import xyz.tapcaferush.jglsrc.game.ReelGame
import xyz.tapcaferush.jglsrc.game.Turn

private val Context.dataStore by preferencesDataStore(name = "tap_cafe_prefs")

data class Receipt(val balance: Long, val turn: Turn?)

class PreferencesRepository(context: Context, private val random: Random = Random.Default) {
    private val store = context.applicationContext.dataStore
    private val vibration = booleanPreferencesKey("vibration_enabled")
    private val tokens = longPreferencesKey("cafe_tokens")
    private val Preferences.balance get() = this[tokens] ?: ReelGame.INITIAL_TOKENS

    // Distinct keys keep the previous game's records separate.
    private class StatsKeys(id: Int) {
        val turns = longPreferencesKey("reels_${id}_turns")
        val matches = longPreferencesKey("reels_${id}_matches")
        val best = longPreferencesKey("reels_${id}_best")
        val total = longPreferencesKey("reels_${id}_total")
    }
    private val stats = CafeLevel.ALL.associate { it.id to StatsKeys(it.id) }

    val isVibrationEnabled = store.data.map { it[vibration] ?: true }.distinctUntilChanged()
    val balance = store.data.map { it.balance }.distinctUntilChanged()
    val allLevelsStats = store.data.map { prefs ->
        stats.values.map { keys ->
            LevelStatsSnapshot(
                prefs[keys.turns] ?: 0,
                prefs[keys.matches] ?: 0,
                prefs[keys.best] ?: 0,
                prefs[keys.total] ?: 0
            )
        }
    }

    suspend fun setVibrationEnabled(value: Boolean) {
        store.edit { it[vibration] = value }
    }

    // One transaction settles the whole turn before the first reel moves.
    suspend fun play(level: CafeLevel, stake: Int): Receipt {
        require(stake in ReelGame.stakes)
        val keys = stats.getValue(level.id)
        var result: Turn? = null
        val updated = store.edit { prefs ->
            val before = prefs.balance
            if (stake > before) return@edit
            val turn = ReelGame.draw(level, stake, random)
            prefs[tokens] = before - stake + turn.reward
            prefs[keys.turns] = (prefs[keys.turns] ?: 0L) + 1
            prefs[keys.matches] = (prefs[keys.matches] ?: 0L) + turn.matches.size
            prefs[keys.best] = maxOf(prefs[keys.best] ?: 0L, turn.reward)
            prefs[keys.total] = (prefs[keys.total] ?: 0L) + turn.reward
            result = turn
        }
        return Receipt(updated.balance, result)
    }

    suspend fun refill(): Long = store.edit {
        if (it.balance < ReelGame.stakes.first()) it[tokens] = ReelGame.INITIAL_TOKENS
    }.balance

    suspend fun resetProgress() {
        store.edit { prefs ->
            prefs.remove(tokens)
            for (keys in stats.values) {
                prefs.remove(keys.turns)
                prefs.remove(keys.matches)
                prefs.remove(keys.best)
                prefs.remove(keys.total)
            }
        }
    }
}
