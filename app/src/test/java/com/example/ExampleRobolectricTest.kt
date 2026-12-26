package com.example

import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.FeedSection
import com.example.data.remote.RssFeedSource
import com.example.data.remote.RssParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `english and arabic localized strings load properly`() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Carlos Gamer Hub", base.getString(R.string.app_name))
        assertEquals("Home", base.getString(R.string.nav_home))

        val arConfig = Configuration(base.resources.configuration).apply {
            val ar = Locale.forLanguageTag("ar")
            setLocale(ar)
            setLayoutDirection(ar)
        }
        val arCtx = base.createConfigurationContext(arConfig)
        assertEquals("الرئيسية", arCtx.getString(R.string.nav_home))
        assertEquals("مختبر FPS", arCtx.getString(R.string.nav_fps_lab))
        assertEquals("مُجمّع PC", arCtx.getString(R.string.nav_pc_builder))
    }

    @Test
    fun `rss parser extracts clean headline, source, link, and image`() {
        val sampleXml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0">
              <channel>
                <title>Sample Gaming Feed</title>
                <item>
                  <title>Next-Gen &amp; PC Update Announced</title>
                  <link>https://example.org/news/pc-update</link>
                  <description>&lt;p&gt;Major &lt;b&gt;performance&lt;/b&gt; patch lands on Steam.&lt;/p&gt;</description>
                  <pubDate>Mon, 20 Oct 2025 14:30:00 +0000</pubDate>
                  <enclosure url="https://example.org/cover.jpg" type="image/jpeg" />
                </item>
              </channel>
            </rss>
        """.trimIndent()
        val src = RssFeedSource("sample", "SamplePress", "https://example.org/rss", FeedSection.GAMING, "pc")
        val parsed = RssParser.parse(sampleXml, src)
        assertEquals(1, parsed.size)
        val item = parsed.first()
        assertEquals("Next-Gen & PC Update Announced", item.title)
        assertEquals("https://example.org/news/pc-update", item.url)
        assertEquals("SamplePress", item.sourceName)
        assertEquals("https://example.org/cover.jpg", item.imageUrl)
        assertEquals("steam", item.category)
        assertTrue(item.summary.contains("Major performance patch"))
    }

    @Test
    fun `google news prefiltered crack watch feed preserves publisher attribution`() {
        val xml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0">
              <channel>
                <item>
                  <title>New RPG removes Denuvo protection - PC Gamer</title>
                  <link>https://news.google.com/rss/articles/abc123</link>
                  <source url="https://www.pcgamer.com">PC Gamer</source>
                  <pubDate>Tue, 21 Oct 2025 10:00:00 +0000</pubDate>
                </item>
              </channel>
            </rss>
        """.trimIndent()
        val src = RssFeedSource("gnews_denuvo", "Google News", "https://news.google.com/rss", FeedSection.CRACK_WATCH, "denuvo", prefiltered = true)
        val parsed = RssParser.parse(xml, src)
        assertEquals(1, parsed.size)
        assertEquals("New RPG removes Denuvo protection", parsed.first().title)
        assertEquals("PC Gamer", parsed.first().sourceName)
    }

    @Test
    fun `atom feed parser extracts entry metadata and detects atom format`() {
        val atomXml = """
            <?xml version="1.0" encoding="utf-8"?>
            <feed xmlns="http://www.w3.org/2005/Atom">
              <title>The Verge Gaming</title>
              <entry>
                <title>New RTX Driver Boosts Frame Pacing</title>
                <link rel="alternate" type="text/html" href="https://www.theverge.com/2026/12/driver-update?utm_source=atom" />
                <summary type="html">&lt;p&gt;NVIDIA ships a major Game Ready update for PC gamers.&lt;/p&gt;</summary>
                <updated>2026-12-20T12:00:00Z</updated>
              </entry>
            </feed>
        """.trimIndent()
        val src = RssFeedSource("verge", "The Verge", "https://www.theverge.com/rss/games/index.xml", FeedSection.HARDWARE, "drivers")
        val result = RssParser.parseWithMeta(atomXml, src)
        assertEquals("atom", result.format)
        assertEquals(1, result.articles.size)
        assertEquals("New RTX Driver Boosts Frame Pacing", result.articles.first().title)
        assertEquals("nvidia", result.articles.first().category)
    }

    @Test
    fun `rss 1_0 rdf parser handles hardware ram and peripherals inference`() {
        val rdfXml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rdf:RDF xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#" xmlns="http://purl.org/rss/1.0/">
              <item>
                <title>Fast DDR5 Memory Kit Review</title>
                <link>https://example.org/ram-review</link>
                <description>Testing 64GB DDR5-6400 RAM timings on AM5.</description>
              </item>
              <item>
                <title>Wireless Hall-Effect Gaming Keyboard Announced</title>
                <link>https://example.org/kb-news</link>
                <description>New compact mechanical keyboard peripheral.</description>
              </item>
            </rdf:RDF>
        """.trimIndent()
        val src = RssFeedSource("hw_test", "TechTest", "https://example.org/rdf", FeedSection.HARDWARE, "gpu")
        val result = RssParser.parseWithMeta(rdfXml, src)
        assertEquals("rss1", result.format)
        assertEquals(2, result.articles.size)
        assertEquals("ram", result.articles[0].category)
        assertEquals("peripherals", result.articles[1].category)
    }

    @Test
    fun `malformed xml recovers already parsed valid items safely`() {
        val broken = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0"><channel>
              <item>
                <title>Valid Scene Report on Anti-Piracy Case</title>
                <link>https://example.org/valid-item</link>
                <description>Industry report covering scene group legal news.</description>
              </item>
              <item><title>Unclosed item
        """.trimIndent()
        val src = RssFeedSource("cw", "Press", "https://example.org/cw", FeedSection.CRACK_WATCH, "drm", prefiltered = true)
        val result = RssParser.parseWithMeta(broken, src)
        assertEquals(1, result.articles.size)
        assertEquals("scene", result.articles.first().category)
    }

    @Test
    fun `new redesign en and ar strings resolve cleanly`() {
        val base = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("News Sources", base.getString(R.string.sources_title))
        assertEquals("Load 10 More", base.getString(R.string.action_load_more, 10))
        assertEquals("1.3.0", base.getString(R.string.app_version_value))

        val arConfig = Configuration(base.resources.configuration).apply {
            val ar = Locale.forLanguageTag("ar")
            setLocale(ar)
            setLayoutDirection(ar)
        }
        val arCtx = base.createConfigurationContext(arConfig)
        assertEquals("مصادر الأخبار", arCtx.getString(R.string.sources_title))
        assertEquals("تحميل ١٠ إضافية", arCtx.getString(R.string.action_load_more, 10))
    }
}
