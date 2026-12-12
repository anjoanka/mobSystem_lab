package com.example.impactlogger.presentation.analytics

import com.example.impactlogger.fakes.FakeRecordRepository
import com.example.impactlogger.fakes.MainDispatcherRule
import com.example.impactlogger.fakes.record
import com.example.impactlogger.presentation.common.UiErrorMapper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val records = FakeRecordRepository()

    @Test
    fun `chart points are chronological and alarms are filtered`() = runTest {
        val vm = AnalyticsViewModel(records)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        records.insert(record(timestamp = 1))
        records.insert(record(timestamp = 2, action = true))
        records.insert(record(timestamp = 3))

        val s = vm.state.value
        assertEquals(listOf(1L, 2L, 3L), s.points.map { it.timestamp })
        assertEquals(1, s.alarms.size)
        assertEquals(3, s.totalCount)
    }

    @Test
    fun `clear empties database and shows message`() = runTest {
        val vm = AnalyticsViewModel(records)
        val messages = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.events.collect { if (it is AnalyticsEvent.ShowMessage) messages += it.text }
        }
        records.insert(record())
        vm.onAction(AnalyticsAction.Clear)
        assertTrue(records.records.value.isEmpty())
        assertEquals(listOf("Базу даних очищено"), messages)
    }

    @Test
    fun `clear error shows generic message`() = runTest {
        val vm = AnalyticsViewModel(records)
        val messages = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.events.collect { if (it is AnalyticsEvent.ShowMessage) messages += it.text }
        }
        records.clearError = IllegalStateException("db locked")
        vm.onAction(AnalyticsAction.Clear)
        assertEquals(listOf(UiErrorMapper.GENERIC_MESSAGE), messages)
    }
}
