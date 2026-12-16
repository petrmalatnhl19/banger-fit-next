package cz.banger.fit.domain

import org.junit.Assert.assertFalse
import org.junit.Test

class BuildStageTest {
    @Test fun foundationRejectsPersonalData() {
        assertFalse(BuildStage.FOUNDATION.allowsPersonalData)
    }

    @Test fun technicalValidationRejectsPersonalData() {
        assertFalse(BuildStage.TECHNICAL_VALIDATION.allowsPersonalData)
    }
}
