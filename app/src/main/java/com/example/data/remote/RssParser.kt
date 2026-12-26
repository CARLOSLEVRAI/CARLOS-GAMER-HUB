package com.example.data.remote

import android.util.Xml
import com.example.data.local.ArticleEntity
import com.example.data.model.CrackStatus
import com.example.data.model.FeedSection
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object RssParser {

    fun parse(
        xml: String,
        source: RssFeedSource,
        existingBookmarkedIds: Set<String> = emptySet()
    ): List<ArticleEntity> {
        val articles = mutableListOf<ArticleEntity>()
        try {
            val parser = Xml.newPullParser().apply {
                setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                setInput(StringReader(xml))
            }

            var insideItem = false
            var isAtomEntry = false
            var title = ""
            var link = ""
            var description = ""
            var pubDate = ""
            var publisherOverride: String? = null
            var imageUrl: String? = null

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                val name = parser.name?.lowercase(Locale.US) ?: ""
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        when (name) {
                            "item" -> {
                                insideItem = true
                                isAtomEntry = false
                                title = ""; link = ""; description = ""; pubDate = ""
                                publisherOverride = null; imageUrl = null
                            }
                            "entry" -> {
                                insideItem = true
                                isAtomEntry = true
                                title = ""; link = ""; description = ""; pubDate = ""
                                publisherOverride = null; imageUrl = null
                            }
                            "title" -> if (insideItem) title = safeNextText(parser)
                            "source" -> if (insideItem) {
                                val srcText = stripHtml(safeNextText(parser)).trim()
                                if (srcText.isNotBlank()) publisherOverride = srcText
                            }
                            "link" -> if (insideItem) {
                                val href = parser.getAttributeValue(null, "href")
                                val rel = parser.getAttributeValue(null, "rel")
                                if (!href.isNullOrBlank() && (rel == null || rel == "alternate")) {
                                    link = href.trim()
                                } else {
                                    val text = safeNextText(parser)
                                    if (text.isNotBlank() && link.isBlank()) link = text.trim()
                                }
                            }
                            "description", "summary", "content:encoded", "content" -> {
                                if (insideItem) {
                                    val raw = safeNextText(parser)
                                    if (imageUrl == null) imageUrl = extractFirstImage(raw)
                                    if (description.isBlank() || name == "description" || name == "summary") {
                                        val cleaned = stripHtml(raw)
                                        if (cleaned.isNotBlank()) description = cleaned.take(480)
                                    }
                                }
                            }
                            "pubdate", "published", "updated", "dc:date" -> {
                                if (insideItem && pubDate.isBlank()) pubDate = safeNextText(parser)
                            }
                            "media:content", "media:thumbnail", "enclosure" -> {
                                if (insideItem && imageUrl == null) {
                                    val url = parser.getAttributeValue(null, "url")
                                    val type = parser.getAttributeValue(null, "type")
                                    if (!url.isNullOrBlank() && (type == null || type.startsWith("image"))) {
                                        imageUrl = sanitizeImageUrl(url)
                                    }
                                }
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (insideItem && ((name == "item" && !isAtomEntry) || (name == "entry" && isAtomEntry))) {
                            insideItem = false
                            var cleanTitle = stripHtml(title).trim()
                            val cleanLink = link.trim()
                            if (cleanTitle.isNotBlank() && cleanLink.startsWith("http")) {
                                // Google News titles often end with " - Publisher Name"; extract clean title & publisher.
                                var resolvedSource = publisherOverride?.takeIf { it.isNotBlank() } ?: source.name
                                if (source.id.startsWith("gnews_") && cleanTitle.contains(" - ")) {
                                    val lastDash = cleanTitle.lastIndexOf(" - ")
                                    if (lastDash > 12) {
                                        val maybePub = cleanTitle.substring(lastDash + 3).trim()
                                        if (maybePub.length in 2..40) {
                                            resolvedSource = publisherOverride ?: maybePub
                                            cleanTitle = cleanTitle.substring(0, lastDash).trim()
                                        }
                                    }
                                }

                                val category = inferCategory(cleanTitle, description, source)
                                val keep = when {
                                    source.section != FeedSection.CRACK_WATCH -> true
                                    source.prefiltered -> true
                                    else -> {
                                        val haystack = "$cleanTitle $description".lowercase(Locale.US)
                                        FeedSources.crackWatchKeywords.any { haystack.contains(it) }
                                    }
                                }

                                if (keep) {
                                    val id = sha1("${source.section.value}|$cleanLink").take(18)
                                    val ts = parseDate(pubDate)
                                    val label = if (pubDate.isNotBlank()) formatRawDateLabel(pubDate, ts) else ""
                                    val safeSummary = description.ifBlank { cleanTitle }
                                    articles.add(
                                        ArticleEntity(
                                            id = id,
                                            title = cleanTitle,
                                            summary = safeSummary,
                                            url = cleanLink,
                                            sourceName = resolvedSource,
                                            section = source.section.value,
                                            category = category,
                                            imageUrl = imageUrl,
                                            publishedAt = ts,
                                            publishedLabel = label,
                                            isBookmarked = id in existingBookmarkedIds,
                                            isTrending = articles.size < 4 && source.section == FeedSection.GAMING
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (_: Exception) {
            // Return whatever valid items were parsed before malformed XML ended.
        }
        return articles.take(45)
    }

    fun inferCrackStatusFromHeadline(title: String, summary: String): CrackStatus {
        val text = "$title $summary".lowercase(Locale.US)
        return when {
            text.contains("drm-free") || text.contains("without drm") || text.contains("no drm") ||
                text.contains("removes denuvo") || text.contains("removed denuvo") || text.contains("drops denuvo") ||
                text.contains("ditches denuvo") || text.contains("denuvo-free") || text.contains("on gog") ->
                CrackStatus.DRM_FREE
            text.contains("unconfirmed") || text.contains("rumor") || text.contains("rumour") ||
                text.contains("alleged") || text.contains("claims to") || text.contains("reportedly") ->
                CrackStatus.UNCONFIRMED
            text.contains("has been cracked") || text.contains("is cracked") || text.contains("denuvo cracked") ||
                text.contains("cracked after") || text.contains("cracked by") || text.contains("got cracked") ||
                text.contains("was cracked") || text.contains("cracks denuvo") ->
                CrackStatus.CRACKED
            text.contains("remains uncracked") || text.contains("not cracked") || text.contains("uncracked") ||
                text.contains("includes denuvo") || text.contains("uses denuvo") || text.contains("will have denuvo") ||
                text.contains("features denuvo") || text.contains("denuvo protection") || text.contains("launches with denuvo") ->
                CrackStatus.NOT_CRACKED
            else -> CrackStatus.UNKNOWN
        }
    }

    private fun inferCategory(title: String, summary: String, source: RssFeedSource): String {
        val text = "$title $summary".lowercase(Locale.US)
        return when (source.section) {
            FeedSection.HARDWARE -> when {
                text.contains("nvidia") || text.contains("geforce") || text.contains("rtx") || text.contains("dlss") -> "nvidia"
                text.contains("amd") || text.contains("radeon") || text.contains("ryzen") || text.contains("fsr") -> "amd"
                text.contains("intel") || text.contains("arc ") || text.contains("core ultra") -> "intel"
                text.contains("driver") -> "drivers"
                text.contains("monitor") || text.contains("oled") -> "monitors"
                text.contains("ssd") || text.contains("nvme") || text.contains("ram") || text.contains("ddr5") -> "storage"
                text.contains("cpu") || text.contains("processor") -> "cpu"
                text.contains("motherboard") || text.contains("chipset") -> "motherboard"
                text.contains("laptop") -> "laptops"
                else -> source.defaultCategory
            }
            FeedSection.CRACK_WATCH -> when {
                text.contains("denuvo") -> "denuvo"
                text.contains("preservation") || text.contains("gog") || text.contains("stop killing games") || text.contains("emulat") -> "preservation"
                text.contains("anti-piracy") || text.contains("piracy") || text.contains("lawsuit") || text.contains("dmca") || text.contains("takedown") -> "anti_piracy"
                else -> source.defaultCategory
            }
            FeedSection.GAMING -> when {
                text.contains("playstation") || text.contains("ps5") || text.contains("ps4") || text.contains("sony") -> "playstation"
                text.contains("xbox") || text.contains("game pass") -> "xbox"
                text.contains("nintendo") || text.contains("switch") -> "nintendo"
                text.contains("epic games") -> "epic"
                text.contains("steam") || text.contains("valve") -> "steam"
                text.contains("pc ") || text.contains("pc gaming") -> "pc"
                else -> source.defaultCategory
            }
        }
    }

    private fun safeNextText(parser: XmlPullParser): String {
        return try {
            parser.nextText().orEmpty()
        } catch (_: Exception) {
            ""
        }
    }

    private fun stripHtml(raw: String): String {
        return raw
            .replace(Regex("<script[^>]*>[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("<style[^>]*>[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("<[^>]+>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace(Regex("&#(\\d+);")) { m ->
                m.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: ""
            }
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun extractFirstImage(html: String): String? {
        val match = Regex("""<img[^>]+src\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE).find(html)
        return match?.groupValues?.getOrNull(1)?.let { sanitizeImageUrl(it) }
    }

    private fun sanitizeImageUrl(raw: String): String? {
        val trimmed = raw.trim().replace("&amp;", "&")
        return when {
            trimmed.startsWith("https://") -> trimmed
            trimmed.startsWith("http://") -> trimmed.replaceFirst("http://", "https://")
            else -> null
        }
    }

    private val datePatterns = listOf(
        "EEE, dd MMM yyyy HH:mm:ss Z",
        "EEE, dd MMM yyyy HH:mm:ss z",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd HH:mm:ss"
    )

    private fun parseDate(raw: String): Long {
        if (raw.isBlank()) return 0L
        val clean = raw.trim()
        for (pattern in datePatterns) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = sdf.parse(clean)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
            }
        }
        return 0L
    }

    private fun formatRawDateLabel(raw: String, ts: Long): String {
        if (ts > 0L) {
            val out = SimpleDateFormat("MMM dd, yyyy", Locale.US)
            return out.format(java.util.Date(ts))
        }
        return raw.take(16).trim()
    }

    private fun sha1(input: String): String {
        val md = MessageDigest.getInstance("SHA-1")
        val bytes = md.digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
