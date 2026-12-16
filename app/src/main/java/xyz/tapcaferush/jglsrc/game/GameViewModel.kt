package xyz.tapcaferush.jglsrc.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import xyz.tapcaferush.jglsrc.data.PreferencesRepository
import xyz.tapcaferush.jglsrc.data.Receipt

data class GameUiState(
    val level: CafeLevel,
    val balance: Long? = null,
    val stake: Int = ReelGame.stakes.first(),
    val lastTurn: Turn? = null,
    val pending: Receipt? = null,
    val saving: Boolean = false,
    val autoLeft: Int = 0,
    val error: Boolean = false
) {
    val busy get() = saving || pending != null
    val locked get() = busy || autoLeft > 0
    val needsRefill get() = balance != null && balance < ReelGame.stakes.first()
    val canPlay get() = !locked && balance != null && balance >= stake
}

class GameViewModel(level: CafeLevel, private val repo: PreferencesRepository) : ViewModel() {
    private val current = MutableStateFlow(GameUiState(level))
    val state = current.asStateFlow()
    private var nextTurn: Job? = null

    init {
        reload()
    }

    private fun save(action: suspend () -> Unit) {
        current.value = current.value.copy(saving = true, error = false)
        viewModelScope.launch {
            try {
                action()
            } catch (_: IOException) {
                current.value = current.value.copy(saving = false, autoLeft = 0, error = true)
            }
        }
    }

    fun reload() {
        if (current.value.locked) return
        save {
            val balance = repo.balance.first()
            current.value = current.value.copy(balance = balance, saving = false)
        }
    }

    fun changeStake(step: Int) {
        val s = current.value
        if (s.locked) return
        val stake = ReelGame.stakes.getOrNull(ReelGame.stakes.indexOf(s.stake) + step) ?: return
        if (stake <= (s.balance ?: 0L) || stake < s.stake) current.value = s.copy(stake = stake)
    }

    fun play(automatic: Boolean) {
        val s = current.value
        if (!s.canPlay) return
        if (automatic) current.value = s.copy(autoLeft = ReelGame.SERIES_SIZE)
        beginTurn()
    }

    private fun beginTurn() {
        val s = current.value
        save {
            val receipt = repo.play(s.level, s.stake)
            current.value = if (receipt.turn == null) {
                current.value.copy(balance = receipt.balance, saving = false, autoLeft = 0)
            } else {
                current.value.copy(saving = false, pending = receipt)
            }
        }
    }

    // Only the visual reveal waits for animation. Recomposition cannot charge a turn.
    fun reveal(receipt: Receipt) {
        val s = current.value
        if (s.pending !== receipt) return
        val turn = receipt.turn ?: return
        val left = if (receipt.balance >= s.stake) (s.autoLeft - 1).coerceAtLeast(0) else 0
        current.value = s.copy(
            balance = receipt.balance,
            pending = null,
            lastTurn = turn,
            autoLeft = left
        )
        if (left > 0) {
            nextTurn = viewModelScope.launch {
                delay(if (turn.reward > 0) 1_150L else 600L)
                if (current.value.autoLeft > 0) beginTurn()
            }
        }
    }

    fun stopAuto() {
        nextTurn?.cancel()
        current.value = current.value.copy(autoLeft = 0)
    }

    fun refill() {
        val s = current.value
        if (!s.needsRefill || s.locked) return
        save {
            val balance = repo.refill()
            current.value = GameUiState(s.level, balance = balance)
        }
    }
}
