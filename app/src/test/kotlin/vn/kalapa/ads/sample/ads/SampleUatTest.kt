package vn.kalapa.ads.sample.ads

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import vn.kalapa.ads.miniapp.ClickAttribution

class SampleUatTest {
    @get:Rule val folder = TemporaryFolder()

    @Test fun freshInstallIsUnsignedAndQueuesAreSeparate() {
        val config = SampleUat.read(folder.root)
        assertFalse(config.provisioned)
        assertNull(config.attribution)
        assertEquals("kalapa-ads-preview", config.eventQueue(false))
        assertEquals("kalapa-ads-live", config.eventQueue(true))
    }

    @Test fun invalidProvisioningNeverChoosesProduction() {
        val file = folder.newFile("uat-attribution.properties")
        for (body in listOf("", "source=partner", "key=x", "source=bad name\nkey=x", "source=partner\nkey=\\u00ZZ")) {
            file.writeText(body)
            val config = SampleUat.read(folder.root)
            assertTrue(config.provisioned)
            assertNull(config.attribution)
            assertEquals("kalapa-ads-uat", config.eventQueue(true))
        }
    }

    @Test fun credentialsAreReadAsUtf8AndPreviewRemainsIsolated() {
        folder.newFile("uat-attribution.properties").writeText("source=demo-test\nkey=khóa-thử", Charsets.UTF_8)
        val config = SampleUat.read(folder.root)
        assertEquals(ClickAttribution("demo-test", "khóa-thử"), config.attribution)
        assertEquals("kalapa-ads-uat", config.eventQueue(true))
        assertEquals("kalapa-ads-preview", config.eventQueue(false))
    }
}
