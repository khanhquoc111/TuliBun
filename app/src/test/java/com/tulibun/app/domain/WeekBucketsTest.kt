package com.tulibun.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class WeekBucketsTest {
    @Test fun `weeks use fixed seven day buckets and month end`() {
        assertEquals(listOf(WeekBucket(1, 1, 7), WeekBucket(2, 8, 14), WeekBucket(3, 15, 21), WeekBucket(4, 22, 28)), weekBuckets(28))
        assertEquals(WeekBucket(4, 22, 29), weekBuckets(29).last())
        assertEquals(WeekBucket(4, 22, 30), weekBuckets(30).last())
        assertEquals(WeekBucket(4, 22, 31), weekBuckets(31).last())
    }

    @Test fun `day boundaries map to expected week`() {
        assertEquals(1, weekNumberForDay(7, 31))
        assertEquals(2, weekNumberForDay(8, 31))
        assertEquals(3, weekNumberForDay(21, 31))
        assertEquals(4, weekNumberForDay(22, 31))
        assertEquals(4, weekNumberForDay(29, 29))
    }
}
