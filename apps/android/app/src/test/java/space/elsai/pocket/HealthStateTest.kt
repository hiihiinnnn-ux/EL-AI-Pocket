package space.elsai.pocket
import org.junit.Assert.assertEquals
import org.junit.Test

class HealthStateTest {
    @Test fun readyOnlyOn200() { assertEquals(1, healthState(200)) }
    @Test fun nonReadyStatuses() {
        listOf(301, 401, 429, 503).forEach { assertEquals(2, healthState(it)) }
    }
}
