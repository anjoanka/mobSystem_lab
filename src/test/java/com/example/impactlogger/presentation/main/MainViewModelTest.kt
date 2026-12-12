package com.example.impactlogger.presentation.main

import com.example.impactlogger.domain.engine.EngineEvent
import com.example.impactlogger.domain.error.BusinessException
import com.example.impactlogger.domain.model.AlarmSource
import com.example.impactlogger.domain.model.RuleAction
import com.example.impactlogger.fakes.FakeLogger
import com.example.impactlogger.fakes.MainDispatcherRule
import com.example.impactlogger.fakes.testEngine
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
class MainViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val logger = FakeLogger()

    @Test
    fun `engine events become toast messages`() = runTest {
        val engine = testEngine(logger = logger)
        val vm = MainViewModel(engine, logger)
        val messages = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.events.collect { if (it is MainEvent.ShowMessage) messages += it.text }
        }
        engine.testAlarm()
        assertTrue(messages.single().startsWith("ТРИВОГА (тест)"))
    }

    @Test
    fun `every event has a readable message`() = runTest {
        val vm = MainViewModel(testEngine(logger = logger), logger)
        assertTrue(vm.toMessage(EngineEvent.AlarmTriggered(1.5f, AlarmSource.AI))!!.contains("AI"))
        assertTrue(vm.toMessage(EngineEvent.RuleTriggered(RuleAction.VIBRATE))!!.contains("Вібрація"))
        assertEquals("Реле увімкнено", vm.toMessage(EngineEvent.RelayChanged(true)))
        assertEquals("Реле вимкнено", vm.toMessage(EngineEvent.RelayChanged(false)))
        assertTrue(vm.toMessage(EngineEvent.CloudCommand(true))!!.endsWith("ON"))
        assertTrue(vm.toMessage(EngineEvent.CloudCommand(false))!!.endsWith("OFF"))
        assertTrue(vm.toMessage(EngineEvent.CloudOffline)!!.contains("БД"))
        assertTrue(vm.toMessage(EngineEvent.SyncRestored(4))!!.endsWith("4"))
    }

    @Test
    fun `technical failure is hidden and logged`() = runTest {
        val vm = MainViewModel(testEngine(logger = logger), logger)
        val message = vm.toMessage(EngineEvent.Failure(com.google.gson.JsonSyntaxException("bad json")))
        assertEquals(UiErrorMapper.GENERIC_MESSAGE, message)
        assertTrue(logger.errors.isNotEmpty())
    }

    @Test
    fun `business failure keeps its text`() = runTest {
        val vm = MainViewModel(testEngine(logger = logger), logger)
        assertEquals("Немає з'єднання", vm.toMessage(EngineEvent.Failure(BusinessException("Немає з'єднання"))))
    }
}
