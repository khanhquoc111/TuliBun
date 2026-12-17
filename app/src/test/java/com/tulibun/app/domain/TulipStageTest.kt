package com.tulibun.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TulipStageTest {
    @Test fun `stage follows remaining budget thresholds`() {
        assertEquals(TulipStage.NO_BUDGET, tulipStage(0, null))
        assertEquals(TulipStage.OPEN, tulipStage(50, 100))
        assertEquals(TulipStage.HALF, tulipStage(51, 100))
        assertEquals(TulipStage.HALF, tulipStage(80, 100))
        assertEquals(TulipStage.BUD, tulipStage(81, 100))
        assertEquals(TulipStage.BUD, tulipStage(100, 100))
        assertEquals(TulipStage.WILTED, tulipStage(101, 100))
    }
}
