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
}
