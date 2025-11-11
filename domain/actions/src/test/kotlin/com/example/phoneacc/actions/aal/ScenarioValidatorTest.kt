package com.example.phoneacc.actions.aal

import org.junit.Assert.assertThrows
import org.junit.Test

class ScenarioValidatorTest {

    @Test
    fun `validate succeeds for valid scenario`() {
        ScenarioValidator.validate(
            Scenario(
                id = "id",
                name = "Sample",
                steps = listOf(Back)
            )
        )
    }

    @Test
    fun `validate fails when steps empty`() {
        assertThrows(IllegalArgumentException::class.java) {
            ScenarioValidator.validate(Scenario(id = "id", name = "Sample", steps = emptyList()))
        }
    }
}
