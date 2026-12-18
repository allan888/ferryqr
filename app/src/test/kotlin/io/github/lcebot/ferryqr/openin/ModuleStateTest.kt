package io.github.lcebot.ferryqr.openin

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ModuleStateTest {
    private val wx = OpenInApps.WECHAT
    private val ready = OpenInProtocol.RESULT_READY

    @Test fun onlyLiveWeChatCanUseFallback() {
        for (waiting in listOf(true, false)) {
            val state = moduleState(wx, null, null, ready, waiting)
            assertEquals(ModuleState.ReceiverReady, state)
            assertTrue(state.takesContent)
        }
        assertEquals(ModuleState.Inactive, moduleState("other", null, null, ready, false))
        for (code in listOf(OpenInProtocol.RESULT_ACCEPTED, OpenInProtocol.RESULT_UNANSWERED, OpenInProtocol.RESULT_DECLINED)) {
            assertEquals(ModuleState.Unknown, moduleState(wx, null, null, code, true))
            assertEquals(ModuleState.Inactive, moduleState(wx, null, null, code, false))
        }
    }

    @Test fun frameworkWinsOverProbe() {
        assertEquals(ModuleState.OutOfScope, moduleState(wx, emptySet(), true, ready, false))
        assertEquals(ModuleState.Outdated, moduleState(wx, setOf(wx), false, ready, false))
        assertEquals(ModuleState.Loaded, moduleState(wx, setOf(wx), true, ready, false))
        assertEquals(ModuleState.Enabled, moduleState(wx, setOf(wx), null, ready, false))
    }
}
