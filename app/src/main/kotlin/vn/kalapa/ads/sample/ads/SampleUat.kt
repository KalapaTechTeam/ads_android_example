package vn.kalapa.ads.sample.ads

import java.io.File
import java.io.IOException
import java.util.Properties
import vn.kalapa.ads.miniapp.ClickAttribution

internal const val MINI_APP_UAT_URL = "https://uat.moneyiq.vn/mini-app?creative_id=P1-B&persona_id=P1"
internal const val ADS_UAT_BASE_URL = "https://uat-ads.kalapa.vn"

/** Read once at startup. An incomplete provisioning file keeps Live on UAT with unsigned clicks. */
internal class SampleUat private constructor(
    val provisioned: Boolean,
    val attribution: ClickAttribution?,
) {
    fun eventQueue(live: Boolean): String = when {
        !live -> "kalapa-ads-preview"
        provisioned -> "kalapa-ads-uat"
        else -> "kalapa-ads-live"
    }

    companion object {
        fun read(noBackupDir: File): SampleUat {
            val file = noBackupDir.resolve("uat-attribution.properties")
            if (!file.exists()) return SampleUat(false, null)
            val props = Properties()
            try {
                file.bufferedReader(Charsets.UTF_8).use(props::load)
            } catch (_: IOException) {
                return SampleUat(true, null)
            } catch (_: IllegalArgumentException) {
                return SampleUat(true, null) // Malformed escape in the properties file.
            }
            val source = props.getProperty("source").orEmpty()
            val key = props.getProperty("key").orEmpty()
            val attribution = if (source.matches(Regex("[a-z0-9_-]{1,64}")) && key.isNotEmpty()) {
                ClickAttribution(source, key)
            } else null
            return SampleUat(true, attribution)
        }
    }
}
