package com.viainsta.browser

data class BrowserProfile(
    val id: String,
    val label: String,
    val userAgent: String,
    val xRequestedWith: String? = null,
    val xIgAppId: String? = null
)

object UserAgentManager {

    val INSTAGRAM_ANDROID_16 = BrowserProfile(
        id = "ig_official_a16",
        label = "IG 459.0 · Android 16 (Chrome 159)",
        userAgent = "Mozilla/5.0 (Linux; Android 16; Pixel 10 Pro Build/BP2A.250605.031; wv) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/159.0.8154.58 Mobile Safari/537.36 " +
            "Instagram 459.0.0.0.50 Android (36/16; 480dpi; 1080x2400; Google; Pixel 10 Pro; blazer; laguna; en_US; 689412500)",
        xRequestedWith = "com.instagram.android",
        xIgAppId = "936619743392459"
    )

    val INSTAGRAM_ANDROID_15 = BrowserProfile(
        id = "ig_official_a15",
        label = "IG 459.0 · Android 15 (Chrome 158)",
        userAgent = "Mozilla/5.0 (Linux; Android 15; Pixel 9 Pro Build/AP4A.250205.002; wv) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/158.0.8127.92 Mobile Safari/537.36 " +
            "Instagram 459.0.0.0.50 Android (35/15; 480dpi; 1080x2400; Google; Pixel 9 Pro; caiman; zumapro; en_US; 689412500)",
        xRequestedWith = "com.instagram.android",
        xIgAppId = "936619743392459"
    )

    val INSTAGRAM_OFFICIAL_ANDROID = INSTAGRAM_ANDROID_16

    val VIA_MOBILE = BrowserProfile(
        id = "via_mobile",
        label = "Via Browser · Android 16 (Chrome 159)",
        userAgent = "Mozilla/5.0 (Linux; Android 16; K) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/159.0.8154.58 Mobile Safari/537.36"
    )

    val CHROME_ANDROID_15 = BrowserProfile(
        id = "chrome_a15",
        label = "Chrome 158 · Android 15",
        userAgent = "Mozilla/5.0 (Linux; Android 15; SM-S931B) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/158.0.8127.92 Mobile Safari/537.36"
    )

    val DESKTOP_CHROME = BrowserProfile(
        id = "desktop",
        label = "Desktop Chrome 159",
        userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/159.0.8154.58 Safari/537.36"
    )

    val ALL_PROFILES = listOf(
        INSTAGRAM_ANDROID_16,
        INSTAGRAM_ANDROID_15,
        VIA_MOBILE,
        CHROME_ANDROID_15,
        DESKTOP_CHROME
    )

    fun buildExtraHeaders(profile: BrowserProfile, targetUrl: String): Map<String, String> {
        val headers = mutableMapOf<String, String>()
        if (targetUrl.contains("instagram.com", ignoreCase = true)) {
            profile.xRequestedWith?.let { headers["X-Requested-With"] = it }
            profile.xIgAppId?.let { headers["X-IG-App-ID"] = it }
        }
        return headers
    }
}
