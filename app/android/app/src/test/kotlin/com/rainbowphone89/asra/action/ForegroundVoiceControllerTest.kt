package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test

class ForegroundVoiceControllerTest {
    private fun ready() = ForegroundVoiceController().apply { resumed(); mapReady(false) }
    private fun wake(f: ForegroundVoiceController, text: String) =
        f.recognize(requireNotNull(f.claimListening(true, false)), listOf(text))

    @Test fun uxT01OneBootstrapClaimPerRealForegroundGeneration() {
        val f = ForegroundVoiceController(); f.resumed()
        assertTrue(f.claimBootstrap()); assertFalse(f.claimBootstrap())
        f.suspend(); f.resumed(); assertTrue(f.claimBootstrap())
    }
    @Test fun uxT02PermissionPauseResumeCannotBootstrapBeforeSettlement() {
        val f = ForegroundVoiceController(); f.resumed(); assertTrue(f.claimPermissionRequest())
        f.suspend(); f.resumed()
        assertFalse(f.claimBootstrap()); assertFalse(f.claimPermissionRequest())
        f.permissionSettled(); assertTrue(f.claimBootstrap()); assertFalse(f.claimBootstrap())
    }
    @Test fun uxT03DeniedPermissionDoesNotCreateResumeRequestLoop() {
        val f = ForegroundVoiceController(); f.resumed(); assertTrue(f.claimPermissionRequest())
        f.permissionSettled(); f.suspend(); f.resumed()
        assertFalse(f.claimPermissionRequest())
        f.retryPermissionSetup(); assertTrue(f.claimPermissionRequest())
    }
    @Test fun uxT04WakeOnlyAcknowledgesThenCapturesCommandAfterAudio() {
        val f = ready(); assertSame(ForegroundVoiceController.Utterance.AcknowledgeWake, wake(f, "아스라야"))
        val audio = requireNotNull(f.prompt(ForegroundVoiceController.Mode.COMMAND))
        assertNull(f.claimListening(true, false)); assertTrue(f.finishPrompt(audio))
        val next = requireNotNull(f.claimListening(true, false))
        assertEquals(ForegroundVoiceController.Mode.COMMAND, next.mode)
        assertEquals(ForegroundVoiceController.Utterance.Command("영주역 가줘"), f.recognize(next, listOf("영주역 가줘")))
    }
    @Test fun uxT05WakeAndCommandDoNotRequireDestinationRepetition() {
        val f = ready()
        assertEquals(ForegroundVoiceController.Utterance.Command("영주역 가줘"), wake(f, "아스라야 영주역 가줘"))
        assertEquals(ForegroundVoiceController.State.INTERPRETING, f.state)
        assertNull(f.claimListening(true, false))
    }
    @Test fun uxT06HarmlessWakeSpacingAcceptedWithoutBroadFuzzyWords() {
        assertEquals("영주역 가줘", ForegroundVoiceController.stripWakePrefix("  아스라 야 영주역 가줘  "))
        assertEquals("", ForegroundVoiceController.stripWakePrefix("아스라 야"))
        for (s in listOf("아슬라야 영주역 가줘", "영주역 가줘", "아스라야구장 가줘", "저기 아스라야 영주역"))
            assertNull(ForegroundVoiceController.stripWakePrefix(s))
    }
    @Test fun uxT07RandomSpeechDoesNotCreateExecutionTurn() {
        val f = ready(); assertSame(ForegroundVoiceController.Utterance.Ignore, wake(f, "영주역 가줘"))
        assertNull(f.turn); assertNotNull(f.claimListening(true, false))
    }
    @Test fun uxT08CandidatePromptOnlyArmsConfirmationAfterMatchingTtsCompletion() {
        val f = ready(); wake(f, "아스라야 영주역 가줘")
        val audio = requireNotNull(f.prompt(ForegroundVoiceController.Mode.CONFIRMATION))
        assertEquals(ForegroundVoiceController.State.WAITING_CONFIRMATION, f.state)
        assertNull(f.claimListening(true, false)); assertTrue(f.finishPrompt(audio))
        val session = requireNotNull(f.claimListening(true, false))
        assertEquals(ForegroundVoiceController.Mode.CONFIRMATION, session.mode)
        assertEquals(ForegroundVoiceController.Utterance.Confirmation(listOf("네")), f.recognize(session, listOf("네")))
    }
    @Test fun uxT09OldPromptCannotFinishSuccessorPrompt() {
        val f = ready(); wake(f, "아스라야")
        val old = requireNotNull(f.prompt(ForegroundVoiceController.Mode.COMMAND))
        val next = requireNotNull(f.prompt(ForegroundVoiceController.Mode.CONFIRMATION))
        assertFalse(f.finishPrompt(old)); assertNull(f.claimListening(true, false))
        assertTrue(f.finishPrompt(next))
    }
    @Test fun uxT10NavigationSpeechSuspendsRecognizerAndPromptThenRearmsWake() {
        val f = ready(); val old = requireNotNull(f.claimListening(true, false))
        f.navigationStarted()
        assertFalse(f.owns(old)); assertNull(f.claimListening(true, true))
        assertEquals(ForegroundVoiceController.State.SUSPENDED_FOR_NAV_VOICE, f.state)
        f.navigationFinished(true)
        assertEquals(ForegroundVoiceController.Mode.WAKE, requireNotNull(f.claimListening(true, false)).mode)
        f.recognize(requireNotNull(f.session), listOf("아스라야"))
        val prompt = requireNotNull(f.prompt(ForegroundVoiceController.Mode.COMMAND))
        f.navigationStarted()
        assertFalse(f.finishPrompt(prompt)); assertNull(f.audio)
        assertNull(f.claimListening(true, true))
    }
    @Test fun uxT11PauseInvalidatesListeningTurnAndAudioAcrossResume() {
        val f = ready(); wake(f, "아스라야 영주역 가줘")
        val turn = requireNotNull(f.turn); val audio = requireNotNull(f.prompt(ForegroundVoiceController.Mode.CONFIRMATION))
        f.suspend(); f.resumed(); f.mapReady(false)
        assertFalse(f.current(turn)); assertFalse(f.finishPrompt(audio))
        assertEquals(ForegroundVoiceController.Mode.WAKE, requireNotNull(f.claimListening(true, false)).mode)
    }
    @Test fun uxT12CanonicalReadinessStillRequiredForListening() {
        val f = ready(); assertNull(f.claimListening(false, false)); assertNotNull(f.claimListening(true, false))
    }
    @Test fun uxT13NoTwoSimultaneousRecognizerSessions() {
        val f = ready(); val first = requireNotNull(f.claimListening(true, false))
        assertNull(f.claimListening(true, false)); assertTrue(f.owns(first))
        f.recognize(first, listOf("random")); val next = requireNotNull(f.claimListening(true, false))
        assertFalse(f.owns(first)); assertTrue(f.owns(next))
        assertSame(ForegroundVoiceController.Utterance.Ignore, f.recognize(first, listOf("아스라야 영주역 가줘")))
        assertTrue(f.owns(next))
    }
    @Test fun uxT14TransientWakeErrorRearmsAndRepeatedServiceErrorsDisableWithoutTightLoop() {
        val f = ready(); assertTrue(f.recognitionError(requireNotNull(f.claimListening(true, false)), true))
        assertTrue(f.recognitionError(requireNotNull(f.claimListening(true, false)), false))
        assertFalse(f.recognitionError(requireNotNull(f.claimListening(true, false)), false))
        assertEquals(ForegroundVoiceController.State.DISABLED, f.state); assertNull(f.claimListening(true, false))
    }
    @Test fun uxT15ManualFallbackDoesNotPermitConcurrentInterpretation() {
        val f = ready(); assertTrue(f.manual(ForegroundVoiceController.Mode.COMMAND))
        val session = requireNotNull(f.claimListening(true, false)); f.recognize(session, listOf("영주역 가줘"))
        assertFalse(f.manual(ForegroundVoiceController.Mode.COMMAND)); assertNull(f.claimListening(true, false))
    }
}
