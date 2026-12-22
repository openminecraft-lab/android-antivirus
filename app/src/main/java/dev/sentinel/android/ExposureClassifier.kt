package dev.sentinel.android

internal enum class Exposure {
    LOW,
    REVIEW,
    ELEVATED,
}

internal object ExposureClassifier {
    fun classify(grantedSensitivePermissions: Set<String>): Exposure {
        val categories = grantedSensitivePermissions
            .mapNotNull(::categoryFor)
            .toSet()

        return when {
            categories.size >= 4 -> Exposure.ELEVATED
            categories.size >= 2 -> Exposure.REVIEW
            else -> Exposure.LOW
        }
    }

    private fun categoryFor(permission: String): String? = when (permission) {
        "android.permission.CAMERA" -> "camera"
        "android.permission.RECORD_AUDIO" -> "microphone"
        "android.permission.ACCESS_COARSE_LOCATION",
        "android.permission.ACCESS_FINE_LOCATION",
        "android.permission.ACCESS_BACKGROUND_LOCATION" -> "location"
        "android.permission.READ_CONTACTS",
        "android.permission.WRITE_CONTACTS" -> "contacts"
        "android.permission.READ_CALENDAR",
        "android.permission.WRITE_CALENDAR" -> "calendar"
        "android.permission.READ_CALL_LOG",
        "android.permission.WRITE_CALL_LOG",
        "android.permission.PROCESS_OUTGOING_CALLS" -> "call log"
        "android.permission.READ_PHONE_STATE",
        "android.permission.READ_PHONE_NUMBERS",
        "android.permission.CALL_PHONE",
        "android.permission.ANSWER_PHONE_CALLS" -> "phone"
        "android.permission.READ_SMS",
        "android.permission.RECEIVE_SMS",
        "android.permission.SEND_SMS",
        "android.permission.RECEIVE_MMS",
        "android.permission.RECEIVE_WAP_PUSH" -> "SMS"
        "android.permission.READ_EXTERNAL_STORAGE",
        "android.permission.WRITE_EXTERNAL_STORAGE",
        "android.permission.READ_MEDIA_IMAGES",
        "android.permission.READ_MEDIA_VIDEO",
        "android.permission.READ_MEDIA_AUDIO" -> "media"
        else -> null
    }
}
