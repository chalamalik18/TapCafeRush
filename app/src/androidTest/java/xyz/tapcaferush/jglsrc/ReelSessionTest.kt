package xyz.tapcaferush.jglsrc

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlin.random.Random
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import xyz.tapcaferush.jglsrc.data.PreferencesRepository
import xyz.tapcaferush.jglsrc.game.CafeLevel
import xyz.tapcaferush.jglsrc.game.GameViewModel
import xyz.tapcaferush.jglsrc.game.ReelGame

@RunWith(AndroidJUnit4::class)
class ReelSessionTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val first = CafeLevel.fromId(1)
    // On a four-symbol board the alternating columns never form a line.
    private val losses = PreferencesRepository(context, object : Random() {
        private var index = 0
        override fun nextBits(bitCount: Int) = if (bitCount == 0) 0 else index++ and 1
    })
    private val wins = PreferencesRepository(context, object : Random() {
        override fun nextBits(bitCount: Int) = 0
    })
    private val vibration = runBlocking { losses.isVibrationEnabled.first() }

    @Before fun prepare() = runBlocking { losses.resetProgress() }
    @After fun reset() = runBlocking {
        losses.resetProgress()
        losses.setVibrationEnabled(vibration)
    }

    @Test fun sharedBalanceAndPerLevelStatsSurviveReopening() = runBlocking {
        assertEquals(1_000L, losses.balance.first())
        assertEquals(800L, losses.play(first, 200).balance)
        val receipt = wins.play(CafeLevel.fromId(2), 10)
        assertEquals(600L, receipt.turn!!.reward)
        assertEquals(1_390L, receipt.balance)
        val reopened = PreferencesRepository(context)
        assertEquals(1_390L, reopened.balance.first())
        val records = reopened.allLevelsStats.first()
        assertEquals(listOf(1L, 1L), records.map { it.turns })
        assertEquals(listOf(0L, 5L), records.map { it.matches })
        assertEquals(600L, records.last().bestReward)
        assertEquals(600L, records.last().totalReward)
        reopened.setVibrationEnabled(false)
        reopened.resetProgress()
        assertFalse(reopened.isVibrationEnabled.first())
        assertEquals(1_000L, reopened.balance.first())
        assertTrue(reopened.allLevelsStats.first().all { it.turns == 0L && it.totalReward == 0L })
    }

    @Test fun parallelRequestsCannotOverdrawAndFreeRefillKeepsRecords() = runBlocking {
        val receipts = List(8) { async { losses.play(first, 200) } }.awaitAll()
        assertEquals(5, receipts.count { it.turn != null })
        assertEquals(0L, losses.balance.first())
        assertEquals(1_000L, losses.refill())
        assertEquals(5L, losses.allLevelsStats.first().first().turns)
        assertEquals(900L, losses.play(first, 100).balance)
        assertEquals(900L, losses.refill())
    }

    @Test fun duplicateInputsAndRepeatedRevealsDoNotChargeTwice() = runBlocking {
        val vm = GameViewModel(first, losses)
        withTimeout(3_000) { vm.state.first { it.canPlay } }
        instrumentation.runOnMainSync {
            vm.play(true)
            vm.play(false)
            vm.changeStake(1)
            vm.stopAuto()
        }
        val receipt = withTimeout(3_000) { vm.state.first { it.pending != null }.pending!! }
        instrumentation.runOnMainSync {
            vm.reveal(receipt)
            vm.reveal(receipt)
        }
        assertEquals(10, vm.state.value.stake)
        assertEquals(0, vm.state.value.autoLeft)
        assertEquals(990L, losses.balance.first())
        assertEquals(1L, losses.allLevelsStats.first().first().turns)
    }

    @Test fun automaticSeriesEndsAtTenOrWhenStakeIsUnaffordable() = runBlocking {
        suspend fun playSeries(expected: Int) {
            val vm = GameViewModel(first, losses)
            withTimeout(3_000) { vm.state.first { it.canPlay } }
            instrumentation.runOnMainSync { vm.play(true) }
            repeat(expected) {
                val receipt = withTimeout(3_000) { vm.state.first { it.pending != null }.pending!! }
                instrumentation.runOnMainSync { vm.reveal(receipt) }
            }
            assertEquals(0, vm.state.value.autoLeft)
        }
        playSeries(ReelGame.SERIES_SIZE)
        assertEquals(900L, losses.balance.first())
        repeat(4) { losses.play(first, 200) }
        losses.play(first, 50)
        playSeries(5)
        assertEquals(0L, losses.balance.first())
    }
}
