package dev.sentinel.android

import org.junit.Assert.assertEquals
import org.junit.Test

class ExposureClassifierTest {
    @Test
    fun duplicatePermissionsInOneCategoryCountOnce() {
        val exposure = ExposureClassifier.classify(
            setOf(
                "android.permission.ACCESS_COARSE_LOCATION",
                "android.permission.ACCESS_FINE_LOCATION",
            ),
        )

        assertEquals(Exposure.LOW, exposure)
    }

    @Test
    fun twoDistinctSensitiveCategoriesNeedReview() {
        val exposure = ExposureClassifier.classify(
            setOf(
                "android.permission.CAMERA",
                "android.permission.RECORD_AUDIO",
            ),
        )

        assertEquals(Exposure.REVIEW, exposure)
    }

    @Test
    fun fourDistinctSensitiveCategoriesAreElevated() {
        val exposure = ExposureClassifier.classify(
            setOf(
                "android.permission.CAMERA",
                "android.permission.RECORD_AUDIO",
                "android.permission.READ_CONTACTS",
                "android.permission.READ_SMS",
            ),
        )

        assertEquals(Exposure.ELEVATED, exposure)
    }

    @Test
    fun unknownPermissionsDoNotIncreaseExposure() {
        val exposure = ExposureClassifier.classify(
            setOf("android.permission.SOME_FUTURE_PERMISSION"),
        )

        assertEquals(Exposure.LOW, exposure)
    }
}
