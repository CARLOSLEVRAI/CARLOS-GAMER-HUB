package com.example

import com.example.data.model.BottleneckKind
import com.example.data.model.CrackStatus
import com.example.data.model.GraphicsPreset
import com.example.data.model.IssueSeverity
import com.example.data.model.Resolution
import com.example.data.model.UpscalingMode
import com.example.data.remote.RssParser
import com.example.data.repository.HardwareCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `fps estimator returns insufficient data when cpu or gpu missing`() {
        val result = HardwareCatalog.estimateFps(
            cpu = null,
            gpu = HardwareCatalog.findById("gpu_rtx_4070s"),
            ramGb = 16,
            resolution = Resolution.P1440,
            preset = GraphicsPreset.HIGH,
            upscaling = UpscalingMode.NONE
        )
        assertNull(result.estimatedAvgFps)
        assertEquals(BottleneckKind.INSUFFICIENT_DATA, result.bottleneck)
        assertFalse(result.hasCompleteSpecs)
    }

    @Test
    fun `fps estimator higher resolution reduces estimated fps`() {
        val cpu = HardwareCatalog.findById("cpu_r7_7800x3d")
        val gpu = HardwareCatalog.findById("gpu_rtx_4070s")
        val est1080 = HardwareCatalog.estimateFps(cpu, gpu, 32, Resolution.P1080, GraphicsPreset.HIGH, UpscalingMode.NONE)
        val est4k = HardwareCatalog.estimateFps(cpu, gpu, 32, Resolution.P4K, GraphicsPreset.HIGH, UpscalingMode.NONE)
        assertNotNull(est1080.estimatedAvgFps)
        assertNotNull(est4k.estimatedAvgFps)
        assertTrue(est1080.estimatedAvgFps!! > est4k.estimatedAvgFps!!)
    }

    @Test
    fun `pc builder detects socket and ram mismatch`() {
        val report = HardwareCatalog.checkCompatibility(
            cpu = HardwareCatalog.findById("cpu_r7_7800x3d"), // AM5 DDR5
            gpu = HardwareCatalog.findById("gpu_rtx_4070s"),
            motherboard = HardwareCatalog.findById("mb_b550_atx"), // AM4 DDR4
            ram = HardwareCatalog.findById("ram_32_d5"), // DDR5
            storage = null,
            psu = HardwareCatalog.findById("psu_550w"),
            pcCase = HardwareCatalog.findById("case_nr200"), // ITX only
            cooler = HardwareCatalog.findById("cool_am4_old") // AM4 only
        )
        assertFalse(report.isCompatible)
        val errorCodes = report.issues.filter { it.severity == IssueSeverity.ERROR }.map { it.code }
        assertTrue("issue_cpu_mb_socket" in errorCodes)
        assertTrue("issue_ram_mb_type" in errorCodes)
        assertTrue("issue_case_mb_ff" in errorCodes)
        assertTrue("issue_cooler_socket" in errorCodes)
    }

    @Test
    fun `pc builder passes compatible am5 build`() {
        val report = HardwareCatalog.checkCompatibility(
            cpu = HardwareCatalog.findById("cpu_r5_7600"),
            gpu = HardwareCatalog.findById("gpu_rtx_4070s"),
            motherboard = HardwareCatalog.findById("mb_b650_atx"),
            ram = HardwareCatalog.findById("ram_32_d5"),
            storage = HardwareCatalog.findById("ssd_2tb_gen4"),
            psu = HardwareCatalog.findById("psu_850w"),
            pcCase = HardwareCatalog.findById("case_4000d"),
            cooler = HardwareCatalog.findById("cool_pa120")
        )
        assertTrue(report.isCompatible)
        assertTrue(report.recommendedPsuWatts >= 450)
    }

    @Test
    fun `crack watch status inference defaults to unknown when unverified`() {
        assertEquals(CrackStatus.DRM_FREE, RssParser.inferCrackStatusFromHeadline("Studio removes Denuvo from RPG", ""))
        assertEquals(CrackStatus.NOT_CRACKED, RssParser.inferCrackStatusFromHeadline("New action game uses Denuvo", ""))
        assertEquals(CrackStatus.CRACKED, RssParser.inferCrackStatusFromHeadline("Report: title has been cracked after two years", ""))
        assertEquals(CrackStatus.UNKNOWN, RssParser.inferCrackStatusFromHeadline("Developer discusses anti-piracy philosophy", ""))
    }

    @Test
    fun `expanded hardware catalog contains broad cpu and gpu lineup`() {
        assertTrue("Expected at least 60 CPUs, got ${HardwareCatalog.cpus.size}", HardwareCatalog.cpus.size >= 60)
        assertTrue("Expected at least 70 GPUs, got ${HardwareCatalog.gpus.size}", HardwareCatalog.gpus.size >= 70)
        assertNotNull(HardwareCatalog.findById("cpu_r9_9950x3d"))
        assertNotNull(HardwareCatalog.findById("gpu_rtx_5070ti"))
        assertNotNull(HardwareCatalog.findById("gpu_rx_9070"))
        assertNotNull(HardwareCatalog.findById("gpu_arc_b570"))
    }

    @Test
    fun `url dedup strips tracking query params and trailing slash`() {
        val clean = RssParser.normalizeUrlForDedup("https://example.org/story/?utm_source=rss&utm_medium=feed&fbclid=abc123&ref=home")
        assertEquals("https://example.org/story", clean)
        val withRealParam = RssParser.normalizeUrlForDedup("https://example.org/article?id=42&utm_campaign=launch")
        assertEquals("https://example.org/article?id=42", withRealParam)
    }

    @Test
    fun `date parser supports amd and intel two digit year formats`() {
        val parsed = RssParser.parseDate("Tue, 08 Dec 26 16:05:00 -0500")
        assertTrue("Expected positive timestamp for 2-digit year RSS date, got $parsed", parsed > 1_700_000_000_000L)
    }

    @Test
    fun `feed sources keep blocked feeds disabled with honest status notes`() {
        val all = com.example.data.remote.FeedSources.allSources
        assertTrue("Expected at least 30 configured sources", all.size >= 30)
        val xboxDirect = all.first { it.id == "xboxwire_direct" }
        val videocardz = all.first { it.id == "videocardz" }
        val guru3d = all.first { it.id == "guru3d" }
        assertFalse(xboxDirect.defaultEnabled)
        assertFalse(videocardz.defaultEnabled)
        assertFalse(guru3d.defaultEnabled)
        assertNotNull(xboxDirect.statusNote)
        assertNotNull(videocardz.statusNote)
        assertNotNull(guru3d.statusNote)
        assertTrue(all.any { it.id == "nvidia_releases" && it.defaultEnabled })
        assertTrue(all.any { it.id == "amd_news" && it.defaultEnabled })
        assertTrue(all.any { it.id == "intel_news" && it.defaultEnabled })
    }
}
