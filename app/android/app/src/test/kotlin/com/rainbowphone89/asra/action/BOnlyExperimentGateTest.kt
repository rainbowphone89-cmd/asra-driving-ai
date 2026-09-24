package com.rainbowphone89.asra.action

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicInteger

class BOnlyExperimentGateTest {
    private fun setup(): Pair<BOnlyExperimentBinding, BOnlyExperimentGate> {
        val f = BOnlyRealBridgeFixture().Fixture()
        val a = f.profile()
        val controller = BOnlySdkReadiness.TestController.isolated()
        val attempt = controller.beginInitialization(f.state)
        assertTrue(controller.completed(attempt, true))
        val readiness = controller.attach(f.state)!!
        val binding = BOnlyExperimentBinding.isolatedTest(
            f.state, a.profile.record!!, readiness, Any(), Any(),
        )
        return binding to BOnlyExperimentGate.isolatedTest(binding)
    }
    @Test fun concurrentExactConsumersAndNoRefund() {
        val (binding, gate) = setup()
        val wins = AtomicInteger()
        val threads = (1..24).map { Thread { if (gate.consume(binding)) wins.incrementAndGet() } }
        threads.forEach { it.start() }; threads.forEach { it.join() }
        assertEquals(1, wins.get())
        gate.close() // throw, timeout, error, lifecycle cannot refund
        assertEquals("CONSUMED", gate.stateName())
        assertFalse(gate.consume(binding))
        assertFalse(BOnlyExperimentGate.unavailableTestProcess().consume(binding))
    }
    @Test fun bindingIdentityAndActivityStyleRecreation() {
        val (binding, gate) = setup()
        val other = BOnlyExperimentBinding.isolatedTest(
            binding.owner, binding.profile, binding.readiness, binding.process, binding.policy,
        )
        assertFalse(gate.consume(other))
        val twoBridgesShared = gate
        assertTrue(twoBridgesShared.consume(binding))
        assertFalse(gate.consume(binding))
        assertEquals("UNAVAILABLE", BOnlyExperimentGate.unavailableTestProcess().stateName())
    }
    @Test fun productionUnavailableAndNoOrdinaryArmMethod() {
        val production = BOnlyExperimentGate.dormantProduction()
        assertEquals("UNAVAILABLE", production.stateName())
        assertFalse(production.isTestRealm())
        assertFalse(BOnlyExperimentGate.unavailableTestProcess().stateName() == "ARMED")
        val names = BOnlyExperimentGate::class.java.declaredMethods.map { it.name }
        assertTrue(names.none { it == "arm" || it == "reset" || it == "issuePermit" })
    }
}
